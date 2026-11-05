/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import com.wxcount.iam.core.framework.data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

@Entity
@Table(name = "plt_config")
public class PltConfig extends BaseEntity {

  @Column(name = "config_key", nullable = false, length = 255, unique = true)
  private String configKey;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "config_value", nullable = false, columnDefinition = "jsonb")
  private JsonNode configValue;

  @Column(name = "description", columnDefinition = "text")
  private String description;

  @Column(name = "updated_by")
  private Long updatedBy;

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

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Long getUpdatedBy() {
    return updatedBy;
  }

  public void setUpdatedBy(Long updatedBy) {
    this.updatedBy = updatedBy;
  }
}
