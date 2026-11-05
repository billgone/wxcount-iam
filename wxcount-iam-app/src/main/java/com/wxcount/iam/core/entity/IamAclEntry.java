/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import com.wxcount.iam.core.acl.ResourceType;
import com.wxcount.iam.core.acl.SubjectType;
import com.wxcount.iam.core.converter.ResourceTypeConverter;
import com.wxcount.iam.core.converter.SubjectTypeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "iam_acl_entry")

@SuppressWarnings("PMD.BooleanGetMethodName")
public class IamAclEntry extends IamBaseEntity {

  @Column(name = "tenant_id", nullable = false, length = 64)
  private String tenantId;

  @Column(name = "scope_resource_type", nullable = false, length = 32)
  private String scopeResourceType = "NONE";

  @Column(name = "scope_resource_id", nullable = false, length = 21)
  private String scopeResourceId = "0";

  @Convert(converter = ResourceTypeConverter.class)
  @Column(name = "resource_type", nullable = false, length = 32)
  private ResourceType resourceType;

  @Column(name = "resource_id", nullable = false, length = 21)
  private String resourceId;

  @Convert(converter = SubjectTypeConverter.class)
  @Column(name = "subject_type", nullable = false, length = 16)
  private SubjectType subjectType;

  @Column(name = "subject_id", nullable = false, length = 21)
  private String subjectId;

  @Column(name = "role_id", length = 21)
  private String roleId;

  @Column(name = "is_denied", nullable = false)
  private Boolean isDenied = Boolean.FALSE;

  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public String getScopeResourceType() {
    return scopeResourceType;
  }

  public void setScopeResourceType(String scopeResourceType) {
    this.scopeResourceType = scopeResourceType;
  }

  public String getScopeResourceId() {
    return scopeResourceId;
  }

  public void setScopeResourceId(String scopeResourceId) {
    this.scopeResourceId = scopeResourceId;
  }

  public ResourceType getResourceType() {
    return resourceType;
  }

  public void setResourceType(ResourceType resourceType) {
    this.resourceType = resourceType;
  }

  public String getResourceId() {
    return resourceId;
  }

  public void setResourceId(String resourceId) {
    this.resourceId = resourceId;
  }

  public SubjectType getSubjectType() {
    return subjectType;
  }

  public void setSubjectType(SubjectType subjectType) {
    this.subjectType = subjectType;
  }

  public String getSubjectId() {
    return subjectId;
  }

  public void setSubjectId(String subjectId) {
    this.subjectId = subjectId;
  }

  public String getRoleId() {
    return roleId;
  }

  public void setRoleId(String roleId) {
    this.roleId = roleId;
  }

  public Boolean getIsDenied() {
    return isDenied;
  }

  public void setIsDenied(Boolean isDenied) {
    this.isDenied = isDenied;
  }
}
