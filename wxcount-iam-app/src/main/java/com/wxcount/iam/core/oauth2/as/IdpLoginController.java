/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.sdk.error.IamErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class IdpLoginController {

  public record IdpLoginRequest(String tenantCode, String identifier, String password) {}

  private static final char TENANT_SEPARATOR = ':';

  private static final MediaType TEXT_HTML_UTF8 =
      MediaType.parseMediaType("text/html;charset=UTF-8");

  private final AuthenticationManager authenticationManager;

  private final IdpLoginThrottle loginThrottle;

  private final ObjectProvider<PlatformLoginFlowService> platformLoginFlows;

  private final IdpLoginSessionManager sessionManager = new IdpLoginSessionManager();

  private final String loginPageHtml;

  public IdpLoginController(
      IamUserDetailsService userDetailsService,
      ObjectProvider<PasswordEncoder> passwordEncoders,
      ObjectProvider<PlatformLoginFlowService> platformLoginFlows,
      IdpLoginThrottle loginThrottle) {
    PasswordEncoder encoder = passwordEncoders.getIfUnique();
    if (encoder == null) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "PasswordEncoder getIfUnique() returned empty (multiple candidates without @Primary) — IdP login chain password-check semantics cannot be wired, refuse to start");
    }
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
    provider.setPasswordEncoder(encoder);
    this.authenticationManager = new ProviderManager(provider);
    this.platformLoginFlows = platformLoginFlows;
    this.loginThrottle = loginThrottle;
    this.loginPageHtml = loadLoginPageHtml();
  }

  @GetMapping("/idp/login")
  public ResponseEntity<String> loginPage(CsrfToken csrfToken) {
    int csrfLength = csrfToken.getToken().length();
    if (log.isDebugEnabled()) {
      log.debug("[idp-login] login page rendered, CSRF token issued ({} chars)", csrfLength);
    }
    return ResponseEntity.ok().contentType(TEXT_HTML_UTF8).body(loginPageHtml);
  }

  @PostMapping("/idp/api/login")
  public ResponseEntity<?> login(
      @RequestBody IdpLoginRequest request,
      HttpServletRequest servletRequest,
      HttpServletResponse servletResponse) {
    String throttleKey = compositeUsername(request);
    if (loginThrottle.isLocked(throttleKey)) {

      log.info(
          "[idp-login] account locked, rejected (unified 401 response) tenant={} identifier={}",
          request.tenantCode(),
          request.identifier());
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    Authentication authentication;
    try {
      authentication =
          authenticationManager.authenticate(
              UsernamePasswordAuthenticationToken.unauthenticated(
                  throttleKey, passwordOrEmpty(request)));
    } catch (AuthenticationException ex) {
      loginThrottle.onFailure(throttleKey);

      log.info(
          "[idp-login] login failed (unified 401 anti-enumeration) tenant={} identifier={} reason={}",
          request.tenantCode(),
          request.identifier(),
          ex.getClass().getSimpleName());
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS, ex);
    }
    loginThrottle.onSuccess(throttleKey);

    if (IdpLoginDomains.isPlatformPrincipal(authentication.getName())) {
      return platformLogin(authentication, servletRequest, servletResponse);
    }
    sessionManager.establish(authentication, servletRequest, servletResponse);
    return ResponseEntity.noContent().build();
  }

  private ResponseEntity<?> platformLogin(
      Authentication authentication,
      HttpServletRequest servletRequest,
      HttpServletResponse servletResponse) {
    String adminUsername = IdpLoginDomains.platformAdminUsername(authentication.getName());
    PlatformLoginFlowService loginFlow = platformLoginFlows.getIfAvailable();
    if (loginFlow == null) {
      log.warn(
          "[idp-login] platform domain authentication succeeded but platform login flow SPI absent (incomplete wiring) - fail-closed rejected username={}",
          adminUsername);
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    boolean totpRequired = loginFlow.isSecondFactorRequired(adminUsername);
    boolean passwordExpired = loginFlow.isPasswordExpired(adminUsername);
    if (totpRequired) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[idp-login] platform domain MFA enabled, entering TOTP second factor pending state username={}",
            adminUsername);
      }
      sessionManager.saveTotpPending(toPending(authentication), servletRequest, servletResponse);
    } else {
      if (log.isDebugEnabled()) {
        log.debug(
            "[idp-login] platform domain MFA not enabled, password step completes authentication username={}",
            adminUsername);
      }
      sessionManager.establish(authentication, servletRequest, servletResponse);
      loginFlow.markLoginSuccess(adminUsername);
    }
    return ResponseEntity.ok(
        java.util.Map.of("totpRequired", totpRequired, "passwordExpired", passwordExpired));
  }

  private static TotpSecondFactorPending toPending(Authentication authentication) {
    if (!(authentication instanceof UsernamePasswordAuthenticationToken token)) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "platform domain authentication result is not UsernamePasswordAuthenticationToken — login chain wiring drift, refuse to process");
    }
    return new TotpSecondFactorPending(token, java.time.Instant.now());
  }

  private static String compositeUsername(IdpLoginRequest request) {
    return orEmpty(request.tenantCode()) + TENANT_SEPARATOR + orEmpty(request.identifier());
  }

  private static String passwordOrEmpty(IdpLoginRequest request) {
    return orEmpty(request.password());
  }

  private static String orEmpty(String value) {
    return value == null ? "" : value;
  }

  private static String loadLoginPageHtml() {
    try (InputStream in = new ClassPathResource("static/idp/login.html").getInputStream()) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException ex) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "login page resource classpath:static/idp/login.html missing (should be packaged in the jar), refuse to start",
          ex);
    }
  }
}
