/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.system.entity;

import com.wxcount.iam.core.framework.data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

@Entity
@Table(name = "sys_config")
public class SysConfig extends BaseEntity {

  @Column(name = "config_key", nullable = false, length = 255)
  private String configKey;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "config_value", nullable = false, columnDefinition = "jsonb")
  private JsonNode configValue;

  @Column(name = "source", nullable = false, length = 32)
  private String source = "PLATFORM_DEFAULT";

  @Column(name = "description", columnDefinition = "text")
  private String description;

  public String getConfigKey() {
    return configKey;
  }

  public void setConfigKey(String configKey) {
    this.configKey = configKey;
  }

  public JsonNode getConfigValue() {
    return configValue;
  }

  public void setConfigValue(JsonNode configValue) {
    this.configValue = configValue;
  }

  public String getSource() {
    return source;
  }

  public void setSource(String source) {
    this.source = source;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }
}
