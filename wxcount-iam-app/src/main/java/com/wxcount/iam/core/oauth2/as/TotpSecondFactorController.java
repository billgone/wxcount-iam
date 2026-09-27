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
      log.info("[idp-totp] 二步提交无待验标记（未过密码步/已清除），拒绝");
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    if (pending.isExpired(Instant.now())) {
      sessionManager.clearTotpPending(servletRequest);
      log.info(
          "[idp-totp] 中间态已过期（TTL={}），清除标记要求重走密码步 username={}",
          TotpSecondFactorPending.TTL,
          pending.platformAdminUsername());
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    PlatformLoginFlowService loginFlow = platformLoginFlows.getIfAvailable();
    if (loginFlow == null) {
      sessionManager.clearTotpPending(servletRequest);
      log.warn(
          "[idp-totp] 平台登录面 SPI 缺席（装配不完整）——fail-closed 拒绝 username={}",
          pending.platformAdminUsername());
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    if (!loginFlow.verifySecondFactor(pending.platformAdminUsername(), orEmpty(request.code()))) {

      TotpSecondFactorPending updated = pending.incrementAttempts();
      if (updated.attempts() >= idpProperties.getLoginThrottle().getTotpMaxAttempts()) {
        sessionManager.clearTotpPending(servletRequest);
        log.info(
            "[idp-totp] 二步错误尝试达上限（{} 次），中间态作废（须重走密码步）username={}",
            updated.attempts(),
            pending.platformAdminUsername());
      } else {
        sessionManager.replaceTotpPending(updated, servletRequest);
        log.info(
            "[idp-totp] 二步校验未通过（第 {} 次），停在二步（标记保留可重试，TTL 封顶）username={}",
            updated.attempts(),
            pending.platformAdminUsername());
      }
      throw new UnauthorizedException(IamErrorCode.INVALID_CREDENTIALS);
    }
    sessionManager.establish(pending.authentication(), servletRequest, servletResponse);
    loginFlow.markLoginSuccess(pending.platformAdminUsername());
    sessionManager.clearTotpPending(servletRequest);
    if (log.isDebugEnabled()) {
      log.debug("[idp-totp] 二步通过，会话建立 username={}", pending.platformAdminUsername());
    }
    return ResponseEntity.noContent().build();
  }

  private static String orEmpty(String value) {
    return value == null ? "" : value;
  }
}
