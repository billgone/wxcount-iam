/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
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

      log.warn(
          "[platform-2fa] plt_admin missing at second factor decision (concurrent deletion window?) username={}",
          adminUsername);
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
        log.debug(
            "[platform-2fa] admin missing or disabled, second factor rejected username={}",
            adminUsername);
      }
      return false;
    }
    if (authService.validateTotpCode(admin, code)) {
      if (log.isDebugEnabled()) {
        log.debug("[platform-2fa] TOTP verification passed username={}", adminUsername);
      }
      return true;
    }
    try {
      authService.validateRecoveryCode(admin, code);
    } catch (UnauthorizedException ex) {

      if (log.isDebugEnabled()) {
        log.debug(
            "[platform-2fa] not a TOTP code and recovery code invalid username={}", adminUsername);
      }
      return false;
    }
    authService.removeRecoveryCode(admin, code);
    pltAdminRepository.save(admin);
    if (log.isDebugEnabled()) {
      log.debug("[platform-2fa] recovery code verified and consumed username={}", adminUsername);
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
            admin -> authService.updateLastLoginAt(admin.getId()),
            () -> {

              log.warn(
                  "[platform-2fa] plt_admin missing at markLoginSuccess (concurrent deletion window?) username={}",
                  adminUsername);
            });
  }
}
