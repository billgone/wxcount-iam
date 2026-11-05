/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.common.json.Jackson;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import com.wxcount.iam.platform.util.TotpUtil;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;

@SuppressWarnings("PMD.TooManyMethods")

@Service
public class PlatformAdminAuthService {

  private final PltAdminRepository pltAdminRepository;
  private final PasswordPolicyValidator passwordPolicyValidator;
  private final BCryptPasswordEncoder passwordEncoder;
  private final Jackson jackson;

  public PlatformAdminAuthService(
      PltAdminRepository pltAdminRepository,
      PasswordPolicyValidator passwordPolicyValidator,
      BCryptPasswordEncoder passwordEncoder,
      Jackson jackson) {
    this.pltAdminRepository = pltAdminRepository;
    this.passwordPolicyValidator = passwordPolicyValidator;
    this.passwordEncoder = passwordEncoder;
    this.jackson = jackson;
  }

  public boolean validateRecoveryCode(PltAdmin admin, String recoveryCode) {
    if (!Boolean.TRUE.equals(admin.getMfaEnabled())) {
      throw new UnauthorizedException(PlatformErrorCode.MFA_REQUIRED);
    }

    List<String> recoveryCodes = parseRecoveryCodes(admin.getTotpRecoveryCodes());
    if (!recoveryCodes.contains(recoveryCode)) {
      throw new UnauthorizedException(PlatformErrorCode.RECOVERY_CODE_INVALID);
    }
    return true;
  }

  public void removeRecoveryCode(PltAdmin admin, String recoveryCode) {
    List<String> recoveryCodes = parseRecoveryCodes(admin.getTotpRecoveryCodes());
    recoveryCodes.remove(recoveryCode);
    admin.setTotpRecoveryCodes(serializeRecoveryCodes(recoveryCodes));
  }

  public boolean isPasswordExpired(PltAdmin admin) {
    return passwordPolicyValidator.isPasswordExpired(admin.getPasswordChangedAt());
  }

  public void updateLastLoginAt(PltAdmin admin) {
    admin.setLastLoginAt(OffsetDateTime.now());
    pltAdminRepository.save(admin);
  }

  public void changePassword(PltAdmin admin, String currentPassword, String newPassword) {

    if (!passwordEncoder.matches(currentPassword, admin.getPasswordHash())) {
      throw new UnauthorizedException(PlatformErrorCode.INVALID_PASSWORD);
    }

    passwordPolicyValidator.validate(newPassword, admin.getPasswordHistory());

    String oldHash = admin.getPasswordHash();
    admin.setPasswordHash(passwordEncoder.encode(newPassword));
    admin.setPasswordChangedAt(OffsetDateTime.now());
    admin.setPasswordHistory(
        passwordPolicyValidator.appendToHistory(oldHash, admin.getPasswordHistory()));
    pltAdminRepository.save(admin);
  }

  public String generateTotpSecret() {
    return TotpUtil.generateSecret();
  }

  public String buildOtpAuthUri(String account, String secret, String issuer) {
    return TotpUtil.buildOtpAuthUri(account, secret, issuer);
  }

  public boolean validateTotpCode(PltAdmin admin, String totpCode) {
    return admin.getTotpSecret() != null && TotpUtil.verifyCode(admin.getTotpSecret(), totpCode);
  }

  public List<String> confirmTotpBinding(PltAdmin admin, String secret, String totpCode) {
    if (Boolean.TRUE.equals(admin.getMfaEnabled())) {
      throw new ConflictException(PlatformErrorCode.TOTP_ALREADY_BOUND);
    }

    if (!TotpUtil.verifyCode(secret, totpCode)) {
      throw new UnauthorizedException(PlatformErrorCode.INVALID_TOTP_CODE);
    }

    admin.setTotpSecret(secret);
    admin.setMfaEnabled(true);

    List<String> recoveryCodes = TotpUtil.generateRecoveryCodes(8);
    admin.setTotpRecoveryCodes(serializeRecoveryCodes(recoveryCodes));

    pltAdminRepository.save(admin);

    return recoveryCodes;
  }

  private List<String> parseRecoveryCodes(JsonNode json) {
    List<String> codes = new ArrayList<>();
    if (json == null || !json.isArray() || json.isEmpty()) {
      return codes;
    }
    for (JsonNode codeNode : json) {
      String code = codeNode.asText();
      if (!code.isBlank()) {
        codes.add(code);
      }
    }
    return codes;
  }

  private JsonNode serializeRecoveryCodes(List<String> codes) {
    ArrayNode array = jackson.objectMapper().createArrayNode();
    for (String code : codes) {
      array.add(code);
    }
    return array;
  }
}
