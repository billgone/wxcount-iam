/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PltTenantAdditionalTest {

  @Test
  @DisplayName("getStatus: 默认 active")
  void testGetStatusDefault() {
    PltTenant tenant = new PltTenant();
    assertEquals("active", tenant.getStatus());
  }

  @Test
  @DisplayName("所有字段 null 检查")
  void testAllFieldsNullByDefault() {
    PltTenant tenant = new PltTenant();
    assertNull(tenant.getCode());
    assertNull(tenant.getName());
    assertNull(tenant.getBrandConfig());
    assertNull(tenant.getBillingPlan());
  }

  @Test
  @DisplayName("所有字段设置后正确返回")
  void testAllFieldsSetAndGet() {
    PltTenant tenant = new PltTenant();
    tenant.setCode("test_code");
    tenant.setName("Test Tenant");
    tenant.setBillingPlan("enterprise");

    assertEquals("test_code", tenant.getCode());
    assertEquals("Test Tenant", tenant.getName());
    assertEquals("enterprise", tenant.getBillingPlan());
  }

  @Test
  @DisplayName("brandConfig 设置复杂 JSON 值")
  void testBrandConfigComplexJson() {
    PltTenant tenant = new PltTenant();
    var mapper = new tools.jackson.databind.ObjectMapper();
    var config = mapper.createObjectNode();
    config.put("theme", "dark");
    config.put("language", "zh-CN");
    config.putArray("features").add("feature1").add("feature2");
    tenant.setBrandConfig(config);

    assertEquals("dark", tenant.getBrandConfig().get("theme").asText());
    assertEquals("zh-CN", tenant.getBrandConfig().get("language").asText());
    assertEquals("feature1", tenant.getBrandConfig().get("features").get(0).asText());
    assertEquals("feature2", tenant.getBrandConfig().get("features").get(1).asText());
  }
}
