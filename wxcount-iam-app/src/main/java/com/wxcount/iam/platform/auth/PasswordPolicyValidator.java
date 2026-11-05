/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.json.Jackson;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;

@SuppressWarnings({"PMD.TooManyMethods", "PMD.GodClass"})
@Component
public class PasswordPolicyValidator {

  private static final int MIN_PASSWORD_LENGTH = 14;
  private static final int PASSWORD_ROTATION_DAYS = 90;
  private static final int MAX_HISTORY_SIZE = 5;

  private final BCryptPasswordEncoder passwordEncoder;
  private final Jackson jackson;

  public PasswordPolicyValidator(Jackson jackson, BCryptPasswordEncoder passwordEncoder) {
    this.jackson = jackson;
    this.passwordEncoder = passwordEncoder;
  }

  public void validate(String newPassword, JsonNode passwordHistory) {
    validateLength(newPassword);
    validateUppercase(newPassword);
    validateLowercase(newPassword);
    validateDigit(newPassword);
    validateSpecialChar(newPassword);
    if (isPasswordInHistory(newPassword, passwordHistory)) {
      throw new BadRequestException(
          PlatformErrorCode.PASSWORD_WEAK, "password must not match any historical password");
    }
  }

  private void validateLength(String newPassword) {
    if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
      throw new BadRequestException(
          PlatformErrorCode.PASSWORD_WEAK,
          "password length must be >= " + MIN_PASSWORD_LENGTH + " characters");
    }
  }

  private void validateUppercase(String newPassword) {
    if (!hasUppercase(newPassword)) {
      throw new BadRequestException(
          PlatformErrorCode.PASSWORD_WEAK, "password must contain an uppercase letter");
    }
  }

  private void validateLowercase(String newPassword) {
    if (!hasLowercase(newPassword)) {
      throw new BadRequestException(
          PlatformErrorCode.PASSWORD_WEAK, "password must contain a lowercase letter");
    }
  }

  private void validateDigit(String newPassword) {
    if (!hasDigit(newPassword)) {
      throw new BadRequestException(
          PlatformErrorCode.PASSWORD_WEAK, "password must contain a digit");
    }
  }

  private void validateSpecialChar(String newPassword) {
    if (!hasSpecialChar(newPassword)) {
      throw new BadRequestException(
          PlatformErrorCode.PASSWORD_WEAK, "password must contain a special character");
    }
  }

  public boolean isPasswordExpired(OffsetDateTime passwordChangedAt) {
    if (passwordChangedAt == null) {
      return true;
    }
    long daysSinceChange = ChronoUnit.DAYS.between(passwordChangedAt, OffsetDateTime.now());
    return daysSinceChange >= PASSWORD_ROTATION_DAYS;
  }

  public boolean isPasswordInHistory(String newPassword, JsonNode passwordHistory) {
    if (passwordHistory == null || !passwordHistory.isArray() || passwordHistory.isEmpty()) {
      return false;
    }

    for (JsonNode hashNode : passwordHistory) {
      String hash = hashNode.asText();
      if (passwordEncoder.matches(newPassword, hash)) {
        return true;
      }
    }
    return false;
  }

  public JsonNode appendToHistory(String oldPasswordHash, JsonNode passwordHistory) {
    ArrayNode array = jackson.objectMapper().createArrayNode();
    array.add(oldPasswordHash);
    if (passwordHistory != null && passwordHistory.isArray()) {

      int limit = Math.min(passwordHistory.size(), MAX_HISTORY_SIZE - 1);
      for (int i = 0; i < limit; i++) {
        array.add(passwordHistory.get(i).asText());
      }
    }
    return array;
  }

  private boolean hasUppercase(String s) {
    for (char c : s.toCharArray()) {
      if (Character.isUpperCase(c)) {
        return true;
      }
    }
    return false;
  }

  private boolean hasLowercase(String s) {
    for (char c : s.toCharArray()) {
      if (Character.isLowerCase(c)) {
        return true;
      }
    }
    return false;
  }

  private boolean hasDigit(String s) {
    for (char c : s.toCharArray()) {
      if (Character.isDigit(c)) {
        return true;
      }
    }
    return false;
  }

  private boolean hasSpecialChar(String s) {

    for (char c : s.toCharArray()) {
      if (!Character.isLetterOrDigit(c)) {
        return true;
      }
    }
    return false;
  }
}
