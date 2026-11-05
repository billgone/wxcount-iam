/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.json.JacksonHelper;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordPolicyValidatorTest {

  private PasswordPolicyValidator validator;
  private BCryptPasswordEncoder passwordEncoder;

  @BeforeEach
  void setUp() {
    passwordEncoder = new BCryptPasswordEncoder();
    validator = new PasswordPolicyValidator(JacksonHelper.DEFAULT, passwordEncoder);
  }

  @Test
  @DisplayName("testValidPassword：'Abcdefgh123!@#' 通过")
  void testValidPassword() {

    assertDoesNotThrow(() -> validator.validate("Abcdefgh123!@#", null));
  }

  @Test
  @DisplayName("testTooShort：'Abc123!@#'（9 字符）失败")
  void testTooShort() {
    BadRequestException ex =
        assertThrows(BadRequestException.class, () -> validator.validate("Abc123!@#", null));
    assertTrue(ex.getMessage().contains("length"));
  }

  @Test
  @DisplayName("testMissingUppercase：'abcdefgh123!@#' 失败")
  void testMissingUppercase() {
    BadRequestException ex =
        assertThrows(BadRequestException.class, () -> validator.validate("abcdefgh123!@#", null));
    assertTrue(ex.getMessage().contains("uppercase"));
  }

  @Test
  @DisplayName("testMissingLowercase：'ABCDEFGH123!@#' 失败")
  void testMissingLowercase() {
    BadRequestException ex =
        assertThrows(BadRequestException.class, () -> validator.validate("ABCDEFGH123!@#", null));
    assertTrue(ex.getMessage().contains("lowercase"));
  }

  @Test
  @DisplayName("testMissingDigit：'Abcdefgh!@#$%^' 失败")
  void testMissingDigit() {
    BadRequestException ex =
        assertThrows(BadRequestException.class, () -> validator.validate("Abcdefgh!@#$%^", null));
    assertTrue(ex.getMessage().contains("digit"));
  }

  @Test
  @DisplayName("testMissingSpecialChar：'Abcdefgh123456' 失败")
  void testMissingSpecialChar() {
    BadRequestException ex =
        assertThrows(BadRequestException.class, () -> validator.validate("Abcdefgh123456", null));
    assertTrue(ex.getMessage().contains("special character"));
  }

  @Test
  @DisplayName("testPasswordInHistory：新密码与历史匹配时失败")
  void testPasswordInHistory() throws Exception {
    String oldHash = passwordEncoder.encode("OldPassword123!");
    JsonNode historyJson = JacksonHelper.readTree("[\"" + oldHash + "\"]");
    BadRequestException ex =
        assertThrows(
            BadRequestException.class, () -> validator.validate("OldPassword123!", historyJson));
    assertTrue(ex.getMessage().contains("historical password"));
  }

  @Test
  @DisplayName("testPasswordNotInHistory：新密码不在历史中时通过")
  void testPasswordNotInHistory() throws Exception {
    String oldHash = passwordEncoder.encode("OldPassword123!");
    JsonNode historyJson = JacksonHelper.readTree("[\"" + oldHash + "\"]");
    assertDoesNotThrow(() -> validator.validate("NewPassword456!", historyJson));
  }

  @Test
  @DisplayName("testPasswordExpired90Days：超过 90 天返回 true")
  void testPasswordExpired90Days() {
    OffsetDateTime changedAt = OffsetDateTime.now().minusDays(91);
    assertTrue(validator.isPasswordExpired(changedAt));
  }

  @Test
  @DisplayName("testPasswordNotExpired：未超过 90 天返回 false")
  void testPasswordNotExpired() {
    OffsetDateTime changedAt = OffsetDateTime.now().minusDays(89);
    assertFalse(validator.isPasswordExpired(changedAt));
  }

  @Test
  @DisplayName("testPasswordNeverChanged：passwordChangedAt=null 返回 true（首次登录强制改密）")
  void testPasswordNeverChanged() {
    assertTrue(validator.isPasswordExpired(null));
  }

  @Test
  @DisplayName("appendToHistory：正确追加并截断到 5 个")
  void testAppendToHistory() throws Exception {
    String hash1 = passwordEncoder.encode("Password1!");
    String hash2 = passwordEncoder.encode("Password2!");
    String hash3 = passwordEncoder.encode("Password3!");
    String hash4 = passwordEncoder.encode("Password4!");
    String hash5 = passwordEncoder.encode("Password5!");
    JsonNode historyJson =
        JacksonHelper.readTree(
            "[\"" + hash1 + "\",\"" + hash2 + "\",\"" + hash3 + "\",\"" + hash4 + "\",\"" + hash5
                + "\"]");

    String newHash = passwordEncoder.encode("Password6!");
    JsonNode updated = validator.appendToHistory(newHash, historyJson);

    assertTrue(updated.isArray());
    assertEquals(5, updated.size());
    assertEquals(newHash, updated.get(0).asText());
  }
}
