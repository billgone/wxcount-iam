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
          "PasswordEncoder getIfUnique() 落空（多候选且无 @Primary）——IdP 登录链密码校验语义无法装配，拒启动");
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
      log.debug("[idp-login] 登录页渲染，CSRF 已发放（{} 字符）", csrfLength);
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
          "[idp-login] 账号锁定中，拒绝（统一 401 话术）tenant={} identifier={}",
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
          "[idp-login] 登录失败（统一 401 防枚举）tenant={} identifier={} reason={}",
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
          "[idp-login] 平台域认证成功但平台登录面 SPI 缺席（装配不完整）——fail-closed 拒绝 username={}", adminUsername);
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    boolean totpRequired = loginFlow.isSecondFactorRequired(adminUsername);
    boolean passwordExpired = loginFlow.isPasswordExpired(adminUsername);
    if (totpRequired) {
      if (log.isDebugEnabled()) {
        log.debug("[idp-login] 平台域 MFA 开启，进入 TOTP 二步中间态 username={}", adminUsername);
      }
      sessionManager.saveTotpPending(toPending(authentication), servletRequest, servletResponse);
    } else {
      if (log.isDebugEnabled()) {
        log.debug("[idp-login] 平台域 MFA 未开启，密码步即完整认证 username={}", adminUsername);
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
          "平台域认证产物非 UsernamePasswordAuthenticationToken——登录链装配漂移，拒处理");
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
          "登录页资源 classpath:static/idp/login.html 缺失（应随 jar 打包），拒启动",
          ex);
    }
  }
}
