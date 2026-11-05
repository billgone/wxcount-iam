/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "iam_role")

@SuppressWarnings("PMD.BooleanGetMethodName")
public class IamRole extends IamBaseEntity {

  @Column(name = "tenant_id", nullable = false, length = 64)
  private String tenantId;

  @Column(name = "code", nullable = false, length = 64)
  private String code;

  @Column(name = "name", nullable = false, length = 255)
  private String name;

  @Column(name = "owner_team_id", nullable = false, length = 21)
  private String ownerTeamId;

  @Column(name = "is_super", nullable = false)
  private Boolean isSuper = Boolean.FALSE;

  @Column(name = "is_builtin", nullable = false)
  private Boolean isBuiltin = Boolean.FALSE;

  @Column(name = "description", columnDefinition = "text")
  private String description;

  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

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

  public String getOwnerTeamId() {
    return ownerTeamId;
  }

  public void setOwnerTeamId(String ownerTeamId) {
    this.ownerTeamId = ownerTeamId;
  }

  public Boolean getIsSuper() {
    return isSuper;
  }

  public void setIsSuper(Boolean isSuper) {
    this.isSuper = isSuper;
  }

  public Boolean getIsBuiltin() {
    return isBuiltin;
  }

  public void setIsBuiltin(Boolean isBuiltin) {
    this.isBuiltin = isBuiltin;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }
}
