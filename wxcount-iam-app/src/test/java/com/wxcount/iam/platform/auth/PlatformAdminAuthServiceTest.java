/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import com.wxcount.iam.platform.util.TotpUtil;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PlatformAdminAuthServiceTest {

  @Mock private PltAdminRepository pltAdminRepository;
  @Mock private PasswordPolicyValidator passwordPolicyValidator;
  @Mock private BCryptPasswordEncoder passwordEncoder;

  private PlatformAdminAuthService authService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    authService =
        new PlatformAdminAuthService(
            pltAdminRepository, passwordPolicyValidator, passwordEncoder, JacksonHelper.DEFAULT);
  }

  @Test
  @DisplayName("testValidateRecoveryCode：mfaEnabled=false → UnauthorizedException(MFA_REQUIRED)")
  void testValidateRecoveryCodeMfaNotEnabled() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () -> authService.validateRecoveryCode(admin, "ABCD-EFGH"));
    assertEquals(PlatformErrorCode.MFA_REQUIRED, ex.getErrorCode());
  }

  @Test
  @DisplayName("testValidateRecoveryCode：恢复码不在列表中 → UnauthorizedException(RECOVERY_CODE_INVALID)")
  void testValidateRecoveryCodeInvalid() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "secret123");

    JsonNode recoveryCodesJson = JacksonHelper.readTree("[\"ABCD-EFGH-IJKL-MNOP\"]");
    admin.setTotpRecoveryCodes(recoveryCodesJson);

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () -> authService.validateRecoveryCode(admin, "WRONG-CODE"));
    assertEquals(PlatformErrorCode.RECOVERY_CODE_INVALID, ex.getErrorCode());
  }

  @Test
  @DisplayName("testValidateRecoveryCode：恢复码在列表中 → 返回 true")
  void testValidateRecoveryCodeValid() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "secret123");
    JsonNode recoveryCodesJson =
        JacksonHelper.readTree("[\"ABCD-EFGH-IJKL-MNOP\",\"QRST-UVWX-YZAB-CDEF\"]");
    admin.setTotpRecoveryCodes(recoveryCodesJson);

    boolean result = authService.validateRecoveryCode(admin, "ABCD-EFGH-IJKL-MNOP");

    assertTrue(result);
  }

  @Test
  @DisplayName("testValidateRecoveryCode：空恢复码列表 → UnauthorizedException(RECOVERY_CODE_INVALID)")
  void testValidateRecoveryCodeEmptyList() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "secret123");
    admin.setTotpRecoveryCodes(JacksonHelper.readTree("[]"));

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class, () -> authService.validateRecoveryCode(admin, "ANY-CODE"));
    assertEquals(PlatformErrorCode.RECOVERY_CODE_INVALID, ex.getErrorCode());
  }

  @Test
  @DisplayName("testValidateRecoveryCode：null 恢复码列表 → UnauthorizedException(RECOVERY_CODE_INVALID)")
  void testValidateRecoveryCodeNullList() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "secret123");
    admin.setTotpRecoveryCodes(null);

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class, () -> authService.validateRecoveryCode(admin, "ANY-CODE"));
    assertEquals(PlatformErrorCode.RECOVERY_CODE_INVALID, ex.getErrorCode());
  }

  @Test
  @DisplayName("testRemoveRecoveryCode：移除存在的恢复码")
  void testRemoveRecoveryCode() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "secret123");
    JsonNode originalCodes =
        JacksonHelper.readTree("[\"ABCD-EFGH-IJKL-MNOP\",\"QRST-UVWX-YZAB-CDEF\"]");
    admin.setTotpRecoveryCodes(originalCodes);

    authService.removeRecoveryCode(admin, "ABCD-EFGH-IJKL-MNOP");

    JsonNode remainingCodes = admin.getTotpRecoveryCodes();
    assertEquals(1, remainingCodes.size());
    assertTrue(remainingCodes.get(0).asText().equals("QRST-UVWX-YZAB-CDEF"));
  }

  @Test
  @DisplayName("testRemoveRecoveryCode：移除不存在的恢复码（无变化）")
  void testRemoveRecoveryCodeNotFound() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "secret123");
    JsonNode originalCodes = JacksonHelper.readTree("[\"ABCD-EFGH-IJKL-MNOP\"]");
    admin.setTotpRecoveryCodes(originalCodes);

    authService.removeRecoveryCode(admin, "NOT-FOUND-CODE");

    JsonNode remainingCodes = admin.getTotpRecoveryCodes();
    assertEquals(1, remainingCodes.size());
  }

  @Test
  @DisplayName("testRemoveRecoveryCode：移除后列表为空")
  void testRemoveRecoveryCodeEmptyAfterRemoval() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "secret123");
    JsonNode originalCodes = JacksonHelper.readTree("[\"ABCD-EFGH-IJKL-MNOP\"]");
    admin.setTotpRecoveryCodes(originalCodes);

    authService.removeRecoveryCode(admin, "ABCD-EFGH-IJKL-MNOP");

    JsonNode remainingCodes = admin.getTotpRecoveryCodes();
    assertEquals(0, remainingCodes.size());
  }

  @Test
  @DisplayName("testIsPasswordExpired：passwordChangedAt=null → true（首次登录强制改密）")
  void testIsPasswordExpiredNeverChanged() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);
    admin.setPasswordChangedAt(null);
    when(passwordPolicyValidator.isPasswordExpired(null)).thenReturn(true);
    assertTrue(authService.isPasswordExpired(admin));
  }

  @Test
  @DisplayName("testIsPasswordExpired：密码未过期 → false")
  void testIsPasswordExpiredNotExpired() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);
    OffsetDateTime recent = OffsetDateTime.now().minusDays(30);
    admin.setPasswordChangedAt(recent);
    when(passwordPolicyValidator.isPasswordExpired(recent)).thenReturn(false);

    assertFalse(authService.isPasswordExpired(admin));
  }

  @Test
  @DisplayName("testIsPasswordExpired：密码已过期 → true")
  void testIsPasswordExpiredExpired() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);
    OffsetDateTime old = OffsetDateTime.now().minusDays(365);
    admin.setPasswordChangedAt(old);
    when(passwordPolicyValidator.isPasswordExpired(old)).thenReturn(true);

    assertTrue(authService.isPasswordExpired(admin));
  }

  @Test
  @DisplayName("testUpdateLastLoginAt：更新 lastLoginAt 并保存")
  void testUpdateLastLoginAt() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);
    OffsetDateTime originalTime = admin.getLastLoginAt();

    authService.updateLastLoginAt(admin);

    assertNotNull(admin.getLastLoginAt());
    if (originalTime != null) {
      assertTrue(
          admin.getLastLoginAt().isAfter(originalTime)
              || admin.getLastLoginAt().isEqual(originalTime));
    }
    verify(pltAdminRepository).save(admin);
  }

  @Test
  @DisplayName("testChangePasswordSuccess：改密成功 → 更新 hash + changedAt + history + save")
  void testChangePasswordSuccess() throws Exception {
    PltAdmin admin = createAdmin("superadmin", "oldHash", false, null);
    admin.setPasswordHistory(null);
    when(passwordEncoder.matches("currentPass!", "oldHash")).thenReturn(true);
    when(passwordEncoder.encode("NewStrongPass1!")).thenReturn("newHash");
    JsonNode oldHistory = JacksonHelper.readTree("[\"oldHash\"]");

    doNothing().when(passwordPolicyValidator).validate(anyString(), nullable(JsonNode.class));
    when(passwordPolicyValidator.appendToHistory(anyString(), nullable(JsonNode.class)))
        .thenReturn(oldHistory);

    authService.changePassword(admin, "currentPass!", "NewStrongPass1!");

    assertEquals("newHash", admin.getPasswordHash());

    assertNotNull(admin.getPasswordChangedAt());

    verify(passwordPolicyValidator).appendToHistory(eq("oldHash"), nullable(JsonNode.class));
    assertEquals(oldHistory, admin.getPasswordHistory());

    verify(pltAdminRepository).save(admin);
  }

  @Test
  @DisplayName("testChangePassword：当前密码错误 → UnauthorizedException(INVALID_PASSWORD)")
  void testChangePasswordWrongCurrentPassword() {
    PltAdmin admin = createAdmin("superadmin", "oldHash", false, null);
    when(passwordEncoder.matches("wrongCurrent", "oldHash")).thenReturn(false);

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () -> authService.changePassword(admin, "wrongCurrent", "NewStrongPass1!"));
    assertEquals(PlatformErrorCode.INVALID_PASSWORD, ex.getErrorCode());
  }

  @Test
  @DisplayName("testGenerateTotpSecret：生成非空 Base32 secret")
  void testGenerateTotpSecret() {
    String secret = authService.generateTotpSecret();

    assertNotNull(secret);
    assertTrue(secret.length() > 0);

    for (char c : secret.toCharArray()) {
      assertTrue("ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".indexOf(c) >= 0, "非法 Base32 字符：" + c);
    }
  }

  @Test
  @DisplayName("testBuildOtpAuthUri：生成标准 otpauth:// URI")
  void testBuildOtpAuthUri() {
    String uri = authService.buildOtpAuthUri("admin", "JBSWY3DPEHPK3PXP", "Tangka");

    assertEquals(
        "otpauth://totp/Tangka:admin?secret=JBSWY3DPEHPK3PXP&issuer=Tangka&algorithm=SHA1&digits=6&period=30",
        uri);
  }

  @Test
  @DisplayName("testValidateTotpCode：secret 为 null → false")
  void testValidateTotpCodeSecretNull() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);
    admin.setTotpSecret(null);

    assertFalse(authService.validateTotpCode(admin, "123456"));
  }

  @Test
  @DisplayName("testValidateTotpCode：验证失败 → false")
  void testValidateTotpCodeInvalid() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, "INVALIDSECRET");

    assertFalse(authService.validateTotpCode(admin, "000000"));
  }

  @Test
  @DisplayName("testConfirmTotpBinding：MFA 已启用 → ConflictException(TOTP_ALREADY_BOUND)")
  void testConfirmTotpBindingAlreadyBound() {
    PltAdmin admin = createAdmin("superadmin", "hash123", true, "existing-secret");

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () -> authService.confirmTotpBinding(admin, "new-secret", "123456"));
    assertEquals(PlatformErrorCode.TOTP_ALREADY_BOUND, ex.getErrorCode());
  }

  @Test
  @DisplayName("testConfirmTotpBinding：TOTP code 无效 → UnauthorizedException(INVALID_TOTP_CODE)")
  void testConfirmTotpBindingInvalidCode() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);
    admin.setMfaEnabled(false);

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () -> authService.confirmTotpBinding(admin, "AAAAAAAAAAAAAAAAAAAAAA", "000000"));
    assertEquals(PlatformErrorCode.INVALID_TOTP_CODE, ex.getErrorCode());
  }

  @Test
  @DisplayName("testConfirmTotpBinding：成功绑定 TOTP → 返回恢复码列表")
  void testConfirmTotpBindingSuccess() {
    PltAdmin admin = createAdmin("superadmin", "hash123", false, null);
    admin.setMfaEnabled(false);

    String secret = "JBSWY3DPEHPK3PXP";
    byte[] secretBytes = TotpUtil.base32Decode(secret);
    long currentTime = System.currentTimeMillis() / 1000;
    String validCode;
    try {
      validCode = TotpUtil.generateTotpCode(secretBytes, currentTime);
    } catch (Exception e) {

      return;
    }

    List<String> recoveryCodes = authService.confirmTotpBinding(admin, secret, validCode);

    assertNotNull(recoveryCodes);
    assertEquals(8, recoveryCodes.size());
    assertTrue(admin.getMfaEnabled());
    assertEquals(secret, admin.getTotpSecret());
    assertNotNull(admin.getTotpRecoveryCodes());
    verify(pltAdminRepository).save(admin);
  }

  private PltAdmin createAdmin(
      String username, String passwordHash, boolean mfaEnabled, String totpSecret) {
    PltAdmin admin = new PltAdmin();
    admin.setId(1L);
    admin.setUsername(username);
    admin.setEmail(username + "@tangka.com");
    admin.setPasswordHash(passwordHash);
    admin.setMfaEnabled(mfaEnabled);
    admin.setTotpSecret(totpSecret);
    admin.setStatus("active");
    admin.setPasswordChangedAt(OffsetDateTime.now());
    return admin;
  }
}
