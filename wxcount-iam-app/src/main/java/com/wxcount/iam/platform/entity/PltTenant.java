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
@Table(name = "plt_tenant")
public class PltTenant extends BaseEntity {

  @Column(name = "code", nullable = false, length = 64, unique = true)
  private String code;

  @Column(name = "name", nullable = false, length = 255)
  private String name;

  @Column(name = "status", nullable = false, length = 32)
  private String status = "active";

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "brand_config", columnDefinition = "jsonb")
  private JsonNode brandConfig;

  @Column(name = "billing_plan", length = 64)
  private String billingPlan;

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public JsonNode getBrandConfig() {
    return brandConfig;
  }

  public void setBrandConfig(JsonNode brandConfig) {
    this.brandConfig = brandConfig;
  }

  public String getBillingPlan() {
    return billingPlan;
  }

  public void setBillingPlan(String billingPlan) {
    this.billingPlan = billingPlan;
  }
}
