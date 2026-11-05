/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.sdk.error.IamErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class TotpSecondFactorController {

  public record TotpSecondFactorRequest(String code) {}

  private final IdpLoginSessionManager sessionManager = new IdpLoginSessionManager();

  private final ObjectProvider<PlatformLoginFlowService> platformLoginFlows;

  private final IdpProperties idpProperties;

  public TotpSecondFactorController(
      ObjectProvider<PlatformLoginFlowService> platformLoginFlows, IdpProperties idpProperties) {
    this.platformLoginFlows = platformLoginFlows;
    this.idpProperties = idpProperties;
  }

  @PostMapping("/idp/api/login/totp")
  public ResponseEntity<Void> verify(
      @RequestBody TotpSecondFactorRequest request,
      HttpServletRequest servletRequest,
      HttpServletResponse servletResponse) {
    TotpSecondFactorPending pending = sessionManager.readTotpPending(servletRequest);
    if (pending == null) {
      log.info(
          "[idp-totp] second factor submitted without pending marker (password step not passed or already cleared), rejected");
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    if (pending.isExpired(Instant.now())) {
      sessionManager.clearTotpPending(servletRequest);
      log.info(
          "[idp-totp] pending state expired (TTL={}), marker cleared, password step required again username={}",
          TotpSecondFactorPending.TTL,
          pending.platformAdminUsername());
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    PlatformLoginFlowService loginFlow = platformLoginFlows.getIfAvailable();
    if (loginFlow == null) {
      sessionManager.clearTotpPending(servletRequest);
      log.warn(
          "[idp-totp] platform login flow SPI absent (incomplete wiring) - fail-closed rejected username={}",
          pending.platformAdminUsername());
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    if (!loginFlow.verifySecondFactor(pending.platformAdminUsername(), orEmpty(request.code()))) {

      TotpSecondFactorPending updated = pending.incrementAttempts();
      if (updated.attempts() >= idpProperties.getLoginThrottle().getTotpMaxAttempts()) {
        sessionManager.clearTotpPending(servletRequest);
        log.info(
            "[idp-totp] second factor attempts reached the limit ({}), pending state invalidated (password step required) username={}",
            updated.attempts(),
            pending.platformAdminUsername());
      } else {
        sessionManager.replaceTotpPending(updated, servletRequest);
        log.info(
            "[idp-totp] second factor verification failed (attempt {}), staying at second step (marker kept for retry, TTL capped) username={}",
            updated.attempts(),
            pending.platformAdminUsername());
      }
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    sessionManager.establish(pending.authentication(), servletRequest, servletResponse);
    loginFlow.markLoginSuccess(pending.platformAdminUsername());
    sessionManager.clearTotpPending(servletRequest);
    if (log.isDebugEnabled()) {
      log.debug(
          "[idp-totp] second factor passed, session established username={}",
          pending.platformAdminUsername());
    }
    return ResponseEntity.noContent().build();
  }

  private static String orEmpty(String value) {
    return value == null ? "" : value;
  }
}
