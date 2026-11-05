/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PlatformAdminAuthFacadeTest {

  @Mock private PlatformAdminAuthService authService;
  @Mock private PltAdminRepository pltAdminRepository;

  private PlatformAdminAuthFacade facade;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    facade = new PlatformAdminAuthFacade(authService, pltAdminRepository);
  }

  @Test
  @DisplayName("changePassword: 成功 → 委托 service 落库（不再签发 token）")
  void changePassword_success() {
    PltAdmin admin = createAdmin(1L, "superadmin", "hash", false, null);
    when(pltAdminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));
    doNothing().when(authService).changePassword(admin, "current", "new");

    facade.changePassword("superadmin", "current", "new");

    verify(authService).changePassword(admin, "current", "new");
  }

  @Test
  @DisplayName("changePassword: admin 不存在 → UnauthorizedException(ADMIN_NOT_FOUND)")
  void changePassword_adminNotFound() {
    when(pltAdminRepository.findByUsername("unknown")).thenReturn(Optional.empty());

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class, () -> facade.changePassword("unknown", "current", "new"));
    assertEquals(PlatformErrorCode.ADMIN_NOT_FOUND, ex.getErrorCode());
    verify(authService, never()).changePassword(any(), anyString(), anyString());
  }

  @Test
  @DisplayName("changePassword: 当前密码错误 → UnauthorizedException(INVALID_PASSWORD)")
  void changePassword_invalidCurrentPassword() {
    PltAdmin admin = createAdmin(1L, "superadmin", "hash", false, null);
    when(pltAdminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));
    doThrow(new UnauthorizedException(PlatformErrorCode.INVALID_PASSWORD))
        .when(authService)
        .changePassword(admin, "wrong", "new");

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class, () -> facade.changePassword("superadmin", "wrong", "new"));
    assertEquals(PlatformErrorCode.INVALID_PASSWORD, ex.getErrorCode());
  }

  @Test
  @DisplayName("setupTotp: 成功 → 返回 secret + otpAuthUri")
  void setupTotp_success() {
    PltAdmin admin = createAdmin(1L, "superadmin", "hash", false, null);
    when(pltAdminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));
    when(authService.generateTotpSecret()).thenReturn("JBSWY3DPEHPK3PXP");
    when(authService.buildOtpAuthUri("superadmin", "JBSWY3DPEHPK3PXP", "TangkaPlatform"))
        .thenReturn("otpauth://totp/TangkaPlatform:superadmin?secret=JBSWY3DPEHPK3PXP");

    PlatformAdminAuthFacade.TotpSetupResult result = facade.setupTotp("superadmin");

    assertEquals("JBSWY3DPEHPK3PXP", result.secret());
    assertTrue(result.otpAuthUri().contains("superadmin"));
    verify(authService).generateTotpSecret();
    verify(authService).buildOtpAuthUri("superadmin", "JBSWY3DPEHPK3PXP", "TangkaPlatform");
  }

  @Test
  @DisplayName("setupTotp: admin 不存在 → UnauthorizedException(ADMIN_NOT_FOUND)")
  void setupTotp_adminNotFound() {
    when(pltAdminRepository.findByUsername("unknown")).thenReturn(Optional.empty());

    UnauthorizedException ex =
        assertThrows(UnauthorizedException.class, () -> facade.setupTotp("unknown"));
    assertEquals(PlatformErrorCode.ADMIN_NOT_FOUND, ex.getErrorCode());
    verify(authService, never()).generateTotpSecret();
  }

  @Test
  @DisplayName("setupTotp: 已绑定 → ConflictException(TOTP_ALREADY_BOUND)")
  void setupTotp_alreadyBound() {
    PltAdmin admin = createAdmin(1L, "superadmin", "hash", true, "existing-secret");
    when(pltAdminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));

    ConflictException ex =
        assertThrows(ConflictException.class, () -> facade.setupTotp("superadmin"));
    assertEquals(PlatformErrorCode.TOTP_ALREADY_BOUND, ex.getErrorCode());
    verify(authService, never()).generateTotpSecret();
  }

  @Test
  @DisplayName("confirmTotp: 成功 → 返回恢复码列表")
  void confirmTotp_success() {
    PltAdmin admin = createAdmin(1L, "superadmin", "hash", false, null);
    when(pltAdminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));
    when(authService.confirmTotpBinding(admin, "secret", "123456"))
        .thenReturn(List.of("rc1", "rc2", "rc3"));

    List<String> codes = facade.confirmTotp("superadmin", "secret", "123456");

    assertEquals(3, codes.size());
    assertEquals("rc1", codes.get(0));
    verify(authService).confirmTotpBinding(admin, "secret", "123456");
  }

  @Test
  @DisplayName("confirmTotp: admin 不存在 → UnauthorizedException(ADMIN_NOT_FOUND)")
  void confirmTotp_adminNotFound() {
    when(pltAdminRepository.findByUsername("unknown")).thenReturn(Optional.empty());

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class, () -> facade.confirmTotp("unknown", "secret", "123456"));
    assertEquals(PlatformErrorCode.ADMIN_NOT_FOUND, ex.getErrorCode());
    verify(authService, never()).confirmTotpBinding(any(), anyString(), anyString());
  }

  @Test
  @DisplayName("confirmTotp: 已绑定 → ConflictException(TOTP_ALREADY_BOUND)")
  void confirmTotp_alreadyBound() {
    PltAdmin admin = createAdmin(1L, "superadmin", "hash", true, "existing-secret");
    when(pltAdminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));
    doThrow(new ConflictException(PlatformErrorCode.TOTP_ALREADY_BOUND))
        .when(authService)
        .confirmTotpBinding(admin, "secret", "123456");

    ConflictException ex =
        assertThrows(
            ConflictException.class, () -> facade.confirmTotp("superadmin", "secret", "123456"));
    assertEquals(PlatformErrorCode.TOTP_ALREADY_BOUND, ex.getErrorCode());
  }

  @Test
  @DisplayName("confirmTotp: TOTP code 错误 → UnauthorizedException(INVALID_TOTP_CODE)")
  void confirmTotp_invalidTotpCode() {
    PltAdmin admin = createAdmin(1L, "superadmin", "hash", false, null);
    when(pltAdminRepository.findByUsername("superadmin")).thenReturn(Optional.of(admin));
    doThrow(new UnauthorizedException(PlatformErrorCode.INVALID_TOTP_CODE))
        .when(authService)
        .confirmTotpBinding(admin, "secret", "wrong");

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class, () -> facade.confirmTotp("superadmin", "secret", "wrong"));
    assertEquals(PlatformErrorCode.INVALID_TOTP_CODE, ex.getErrorCode());
  }

  private PltAdmin createAdmin(
      Long id, String username, String passwordHash, boolean mfaEnabled, String totpSecret) {
    PltAdmin admin = new PltAdmin();
    admin.setId(id);
    admin.setUsername(username);
    admin.setEmail(username + "@tangka.com");
    admin.setPasswordHash(passwordHash);
    admin.setMfaEnabled(mfaEnabled);
    admin.setTotpSecret(totpSecret);
    admin.setStatus("active");
    return admin;
  }
}
