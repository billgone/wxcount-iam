/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import jakarta.persistence.Column;
import java.io.Serializable;
import java.util.Objects;

public class IamRolePermissionId implements Serializable {

  private static final long serialVersionUID = 1L;

  @Column(name = "role_id", length = 21)
  private String roleId;

  @Column(name = "permission_code", length = 64)
  private String permissionCode;

  public IamRolePermissionId() {

  }

  public IamRolePermissionId(String roleId, String permissionCode) {
    this.roleId = roleId;
    this.permissionCode = permissionCode;
  }

  public String getRoleId() {
    return roleId;
  }

  public void setRoleId(String roleId) {
    this.roleId = roleId;
  }

  public String getPermissionCode() {
    return permissionCode;
  }

  public void setPermissionCode(String permissionCode) {
    this.permissionCode = permissionCode;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof IamRolePermissionId that)) {
      return false;
    }
    return Objects.equals(roleId, that.roleId)
        && Objects.equals(permissionCode, that.permissionCode);
  }

  @Override
  public int hashCode() {
    return Objects.hash(roleId, permissionCode);
  }
}
