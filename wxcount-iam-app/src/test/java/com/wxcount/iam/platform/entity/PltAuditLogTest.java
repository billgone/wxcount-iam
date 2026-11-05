/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PltAuditLogTest {

  @Test
  @DisplayName("getId/setId: 正确设置和获取 id")
  void testGetSetId() {
    PltAuditLog log = new PltAuditLog();
    log.setId(1L);
    assertEquals(1L, log.getId());
  }

  @Test
  @DisplayName("getActorAdminId/setActorAdminId: 正确设置和获取 actorAdminId")
  void testGetSetActorAdminId() {
    PltAuditLog log = new PltAuditLog();
    log.setActorAdminId(100L);
    assertEquals(100L, log.getActorAdminId());
  }

  @Test
  @DisplayName("getAction/setAction: 正确设置和获取 action")
  void testGetSetAction() {
    PltAuditLog log = new PltAuditLog();
    log.setAction("CREATE_TENANT");
    assertEquals("CREATE_TENANT", log.getAction());
  }

  @Test
  @DisplayName("getTargetType/setTargetType: 正确设置和获取 targetType")
  void testGetSetTargetType() {
    PltAuditLog log = new PltAuditLog();
    log.setTargetType("tenant");
    assertEquals("tenant", log.getTargetType());
  }

  @Test
  @DisplayName("getTargetId/setTargetId: 正确设置和获取 targetId")
  void testGetSetTargetId() {
    PltAuditLog log = new PltAuditLog();
    log.setTargetId("tenant-001");
    assertEquals("tenant-001", log.getTargetId());
  }

  @Test
  @DisplayName("getTenantCode/setTenantCode: 正确设置和获取 tenantCode")
  void testGetSetTenantCode() {
    PltAuditLog log = new PltAuditLog();
    log.setTenantCode("test-tenant");
    assertEquals("test-tenant", log.getTenantCode());
  }

  @Test
  @DisplayName("getMetadata/setMetadata: 正确设置和获取 metadata")
  void testGetSetMetadata() {
    PltAuditLog log = new PltAuditLog();
    var mapper = new tools.jackson.databind.ObjectMapper();
    var node = mapper.createObjectNode().put("key", "value");
    log.setMetadata(node);
    assertEquals("value", log.getMetadata().get("key").asText());
  }

  @Test
  @DisplayName("getCreatedAt/setCreatedAt: 正确设置和获取 createdAt")
  void testGetSetCreatedAt() {
    PltAuditLog log = new PltAuditLog();
    OffsetDateTime now = OffsetDateTime.now();
    log.setCreatedAt(now);
    assertEquals(now, log.getCreatedAt());
  }
}
