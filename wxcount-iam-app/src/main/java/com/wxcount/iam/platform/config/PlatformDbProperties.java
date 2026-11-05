/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "tangka.db")
public class PlatformDbProperties {

  public static final String TENANT_SCHEMA_PREFIX = "tenant_";

  private String tenantSchemaSuffix = "";

  public String resolveTenantSchema(String tenantCode) {
    if (tenantSchemaSuffix == null || tenantSchemaSuffix.isEmpty()) {
      return TENANT_SCHEMA_PREFIX + tenantCode;
    }
    return TENANT_SCHEMA_PREFIX + tenantCode + "_" + tenantSchemaSuffix;
  }
}
