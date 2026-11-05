/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PltTenantTest {

  @Test
  @DisplayName("getCode/setCode: 正确设置和获取 code")
  void testGetSetCode() {
    PltTenant tenant = new PltTenant();
    tenant.setCode("test-tenant");
    assertEquals("test-tenant", tenant.getCode());
  }

  @Test
  @DisplayName("getName/setName: 正确设置和获取 name")
  void testGetSetName() {
    PltTenant tenant = new PltTenant();
    tenant.setName("Test Tenant");
    assertEquals("Test Tenant", tenant.getName());
  }

  @Test
  @DisplayName("getStatus/setStatus: 默认 active，可修改")
  void testGetSetStatus() {
    PltTenant tenant = new PltTenant();
    assertEquals("active", tenant.getStatus());
    tenant.setStatus("inactive");
    assertEquals("inactive", tenant.getStatus());
  }

  @Test
  @DisplayName("getBrandConfig/setBrandConfig: 正确设置和获取")
  void testGetSetBrandConfig() {
    PltTenant tenant = new PltTenant();
    var mapper = new tools.jackson.databind.ObjectMapper();
    var config = mapper.createObjectNode().put("theme", "dark");
    tenant.setBrandConfig(config);
    assertEquals("dark", tenant.getBrandConfig().get("theme").asText());
  }

  @Test
  @DisplayName("getBillingPlan/setBillingPlan: 正确设置和获取")
  void testGetSetBillingPlan() {
    PltTenant tenant = new PltTenant();
    tenant.setBillingPlan("enterprise");
    assertEquals("enterprise", tenant.getBillingPlan());
  }
}
