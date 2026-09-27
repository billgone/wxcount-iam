package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.core.oauth2.as.PlatformLoginFlowService;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PlatformAdminLoginFlowService implements PlatformLoginFlowService {

  private static final String ACTIVE_STATUS = "active";

  private final PltAdminRepository pltAdminRepository;

  private final PlatformAdminAuthService authService;

  public PlatformAdminLoginFlowService(
      PltAdminRepository pltAdminRepository, PlatformAdminAuthService authService) {
    this.pltAdminRepository = pltAdminRepository;
    this.authService = authService;
  }

  @Override
  public boolean isSecondFactorRequired(String adminUsername) {
    PltAdmin admin = pltAdminRepository.findByUsername(adminUsername).orElse(null);
    if (admin == null) {

      log.warn("[platform-2fa] plt_admin 缺席却进入二步判定（并发删除窗口？）username={}", adminUsername);
      return true;
    }
    return Boolean.TRUE.equals(admin.getMfaEnabled());
  }

  @Override
  public boolean verifySecondFactor(String adminUsername, String code) {
    if (code == null || code.isBlank()) {
      return false;
    }
    PltAdmin admin = pltAdminRepository.findByUsername(adminUsername).orElse(null);
    if (admin == null || !ACTIVE_STATUS.equals(admin.getStatus())) {
      if (log.isDebugEnabled()) {
        log.debug("[platform-2fa] admin 缺席或停用，二步拒绝 username={}", adminUsername);
      }
      return false;
    }
    if (authService.validateTotpCode(admin, code)) {
      if (log.isDebugEnabled()) {
        log.debug("[platform-2fa] TOTP 校验通过 username={}", adminUsername);
      }
      return true;
    }
    try {
      authService.validateRecoveryCode(admin, code);
    } catch (UnauthorizedException ex) {

      if (log.isDebugEnabled()) {
        log.debug("[platform-2fa] 非 TOTP 且恢复码无效 username={}", adminUsername);
      }
      return false;
    }
    authService.removeRecoveryCode(admin, code);
    pltAdminRepository.save(admin);
    if (log.isDebugEnabled()) {
      log.debug("[platform-2fa] 恢复码校验通过并消费 username={}", adminUsername);
    }
    return true;
  }

  @Override
  public boolean isPasswordExpired(String adminUsername) {
    return pltAdminRepository
        .findByUsername(adminUsername)
        .map(authService::isPasswordExpired)
        .orElse(false);
  }

  @Override
  public void markLoginSuccess(String adminUsername) {
    pltAdminRepository
        .findByUsername(adminUsername)
        .ifPresentOrElse(
            authService::updateLastLoginAt,
            () -> {

              log.warn(
                  "[platform-2fa] markLoginSuccess 时 plt_admin 缺席（并发删除窗口？）username={}",
                  adminUsername);
            });
  }
}
