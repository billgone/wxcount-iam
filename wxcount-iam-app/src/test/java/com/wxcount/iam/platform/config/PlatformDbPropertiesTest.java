/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlatformDbPropertiesTest {

  @Test
  @DisplayName("缺省空后缀：resolveTenantSchema(\"guolian\") == \"tenant_guolian\"（生产零行为变化）")
  void testResolveWithDefaultEmptySuffix() {
    PlatformDbProperties props = new PlatformDbProperties();
    assertEquals(
        "tenant_guolian",
        props.resolveTenantSchema("guolian"),
        "缺省空后缀时 schema 名 = tenant_<code>，与既有硬编码逐字符一致");
  }

  @Test
  @DisplayName("非空后缀：resolveTenantSchema(\"guolian\") == \"tenant_guolian_kg67f2b4eb\"（slot 环境注入）")
  void testResolveWithNonEmptySuffix() {
    PlatformDbProperties props = new PlatformDbProperties();
    props.setTenantSchemaSuffix("kg67f2b4eb");
    assertEquals(
        "tenant_guolian_kg67f2b4eb",
        props.resolveTenantSchema("guolian"),
        "非空后缀时 schema 名 = tenant_<code>_<suffix>");
  }

  @Test
  @DisplayName("null 后缀（防御分支）：resolveTenantSchema(\"guolian\") == \"tenant_guolian\"")
  void testResolveWithNullSuffix() {
    PlatformDbProperties props = new PlatformDbProperties();
    props.setTenantSchemaSuffix(null);
    assertEquals(
        "tenant_guolian",
        props.resolveTenantSchema("guolian"),
        "null 后缀走防御分支，等同空后缀（tenant_<code>）");
  }
}
