/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class PltAdminTest {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Test
  @DisplayName("getUsername/setUsername: 正确设置和获取")
  void testGetSetUsername() {
    PltAdmin admin = new PltAdmin();
    admin.setUsername("superadmin");
    assertEquals("superadmin", admin.getUsername());
  }

  @Test
  @DisplayName("getEmail/setEmail: 正确设置和获取")
  void testGetSetEmail() {
    PltAdmin admin = new PltAdmin();
    admin.setEmail("admin@example.com");
    assertEquals("admin@example.com", admin.getEmail());
  }

  @Test
  @DisplayName("getPasswordHash/setPasswordHash: 正确设置和获取")
  void testGetSetPasswordHash() {
    PltAdmin admin = new PltAdmin();
    admin.setPasswordHash("$2a$10$xyz");
    assertEquals("$2a$10$xyz", admin.getPasswordHash());
  }

  @Test
  @DisplayName("getPasswordChangedAt/setPasswordChangedAt: 正确设置和获取")
  void testGetSetPasswordChangedAt() {
    PltAdmin admin = new PltAdmin();
    OffsetDateTime now = OffsetDateTime.now();
    admin.setPasswordChangedAt(now);
    assertEquals(now, admin.getPasswordChangedAt());
  }

  @Test
  @DisplayName("getPasswordHistory/setPasswordHistory: 正确设置和获取")
  void testGetSetPasswordHistory() throws Exception {
    PltAdmin admin = new PltAdmin();
    JsonNode history = objectMapper.createArrayNode().add("oldHash1").add("oldHash2");
    admin.setPasswordHistory(history);
    assertEquals(2, admin.getPasswordHistory().size());
    assertEquals("oldHash1", admin.getPasswordHistory().get(0).asText());
  }

  @Test
  @DisplayName("getMfaEnabled: 默认 false")
  void testGetMfaEnabledDefault() {
    PltAdmin admin = new PltAdmin();
    assertFalse(admin.getMfaEnabled());
  }

  @Test
  @DisplayName("setMfaEnabled/getMfaEnabled: 正确设置和获取")
  void testSetGetMfaEnabled() {
    PltAdmin admin = new PltAdmin();
    admin.setMfaEnabled(true);
    assertTrue(admin.getMfaEnabled());
  }

  @Test
  @DisplayName("getTotpSecret/setTotpSecret: 正确设置和获取")
  void testGetSetTotpSecret() {
    PltAdmin admin = new PltAdmin();
    admin.setTotpSecret("JBSWY3DPEHPK3PXP");
    assertEquals("JBSWY3DPEHPK3PXP", admin.getTotpSecret());
  }

  @Test
  @DisplayName("getTotpRecoveryCodes/setTotpRecoveryCodes: 正确设置和获取")
  void testGetSetTotpRecoveryCodes() throws Exception {
    PltAdmin admin = new PltAdmin();
    JsonNode codes = objectMapper.createArrayNode().add("code1").add("code2").add("code3");
    admin.setTotpRecoveryCodes(codes);
    assertEquals(3, admin.getTotpRecoveryCodes().size());
    assertEquals("code1", admin.getTotpRecoveryCodes().get(0).asText());
  }

  @Test
  @DisplayName("getStatus: 默认 active")
  void testGetStatusDefault() {
    PltAdmin admin = new PltAdmin();
    assertEquals("active", admin.getStatus());
  }

  @Test
  @DisplayName("setStatus/getStatus: 正确设置和获取")
  void testSetGetStatus() {
    PltAdmin admin = new PltAdmin();
    admin.setStatus("disabled");
    assertEquals("disabled", admin.getStatus());
  }

  @Test
  @DisplayName("getPltAdminRole: 默认 SUPER_ADMIN")
  void testGetPltAdminRoleDefault() {
    PltAdmin admin = new PltAdmin();
    assertEquals(PltAdminRole.SUPER_ADMIN, admin.getPltAdminRole());
  }

  @Test
  @DisplayName("setPltAdminRole/getPltAdminRole: 正确设置和获取")
  void testSetGetPltAdminRole() {
    PltAdmin admin = new PltAdmin();
    admin.setPltAdminRole(PltAdminRole.OPERATOR);
    assertEquals(PltAdminRole.OPERATOR, admin.getPltAdminRole());
  }

  @Test
  @DisplayName("setPltAdminRole(null): 回落 ADMIN")
  void testSetPltAdminRoleNull() {
    PltAdmin admin = new PltAdmin();
    admin.setPltAdminRole(null);
    assertEquals(PltAdminRole.ADMIN, admin.getPltAdminRole());
  }

  @Test
  @DisplayName("getLastLoginAt/setLastLoginAt: 正确设置和获取")
  void testGetSetLastLoginAt() {
    PltAdmin admin = new PltAdmin();
    OffsetDateTime now = OffsetDateTime.now();
    admin.setLastLoginAt(now);
    assertEquals(now, admin.getLastLoginAt());
  }

  @Test
  @DisplayName("null passwordChangedAt → 返回 null")
  void testNullPasswordChangedAt() {
    PltAdmin admin = new PltAdmin();
    assertNull(admin.getPasswordChangedAt());
  }

  @Test
  @DisplayName("null passwordHistory → 返回 null")
  void testNullPasswordHistory() {
    PltAdmin admin = new PltAdmin();
    assertNull(admin.getPasswordHistory());
  }

  @Test
  @DisplayName("null totpSecret → 返回 null")
  void testNullTotpSecret() {
    PltAdmin admin = new PltAdmin();
    assertNull(admin.getTotpSecret());
  }

  @Test
  @DisplayName("null totpRecoveryCodes → 返回 null")
  void testNullTotpRecoveryCodes() {
    PltAdmin admin = new PltAdmin();
    assertNull(admin.getTotpRecoveryCodes());
  }

  @Test
  @DisplayName("null lastLoginAt → 返回 null")
  void testNullLastLoginAt() {
    PltAdmin admin = new PltAdmin();
    assertNull(admin.getLastLoginAt());
  }
}
