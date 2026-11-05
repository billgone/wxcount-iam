/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import io.hypersistence.utils.hibernate.type.basic.PostgreSQLLTreeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "iam_team")
@SuppressWarnings("PMD.BooleanGetMethodName")
public class IamTeam extends IamBaseEntity {

  @Column(name = "tenant_id", nullable = false, length = 64)
  private String tenantId;

  @Column(name = "code", nullable = false, length = 64)
  private String code;

  @Column(name = "name", nullable = false, length = 255)
  private String name;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_id")
  private IamTeam parent;

  @Type(PostgreSQLLTreeType.class)
  @Column(name = "path", columnDefinition = "ltree")
  private String path;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "manager_id")
  private IamUser manager;

  @Column(name = "is_builtin", nullable = false)
  private Boolean isBuiltin = Boolean.FALSE;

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

  public IamTeam getParent() {
    return parent;
  }

  public void setParent(IamTeam parent) {
    this.parent = parent;
  }

  public String getPath() {
    return path;
  }

  public void setPath(String path) {
    this.path = path;
  }

  public IamUser getManager() {
    return manager;
  }

  public void setManager(IamUser manager) {
    this.manager = manager;
  }

  public Boolean getIsBuiltin() {
    return isBuiltin;
  }

  public void setIsBuiltin(Boolean isBuiltin) {
    this.isBuiltin = isBuiltin;
  }
}
