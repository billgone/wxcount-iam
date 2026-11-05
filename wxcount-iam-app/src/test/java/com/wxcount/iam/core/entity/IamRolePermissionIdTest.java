/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IamRolePermissionIdTest {

  @Test
  void constructor_setsFields() {
    IamRolePermissionId id = new IamRolePermissionId("100", "READ");

    assertThat(id.getRoleId()).isEqualTo("100");
    assertThat(id.getPermissionCode()).isEqualTo("READ");
  }

  @Test
  void noArgConstructor_createsEmptyInstance() {
    IamRolePermissionId id = new IamRolePermissionId();

    assertThat(id.getRoleId()).isNull();
    assertThat(id.getPermissionCode()).isNull();
  }

  @Test
  void setter_updatesFields() {
    IamRolePermissionId id = new IamRolePermissionId();
    id.setRoleId("200");
    id.setPermissionCode("WRITE");

    assertThat(id.getRoleId()).isEqualTo("200");
    assertThat(id.getPermissionCode()).isEqualTo("WRITE");
  }

  @Test
  void equals_sameObject_returnsTrue() {
    IamRolePermissionId id = new IamRolePermissionId("100", "READ");

    assertThat(id.equals(id)).isTrue();
  }

  @Test
  void equals_sameValues_returnsTrue() {
    IamRolePermissionId id1 = new IamRolePermissionId("100", "READ");
    IamRolePermissionId id2 = new IamRolePermissionId("100", "READ");

    assertThat(id1.equals(id2)).isTrue();
  }

  @Test
  void equals_differentRoleId_returnsFalse() {
    IamRolePermissionId id1 = new IamRolePermissionId("100", "READ");
    IamRolePermissionId id2 = new IamRolePermissionId("200", "READ");

    assertThat(id1.equals(id2)).isFalse();
  }

  @Test
  void equals_differentPermissionCode_returnsFalse() {
    IamRolePermissionId id1 = new IamRolePermissionId("100", "READ");
    IamRolePermissionId id2 = new IamRolePermissionId("100", "WRITE");

    assertThat(id1.equals(id2)).isFalse();
  }

  @Test
  void equals_null_returnsFalse() {
    IamRolePermissionId id = new IamRolePermissionId("100", "READ");

    assertThat(id.equals(null)).isFalse();
  }

  @Test
  void equals_differentType_returnsFalse() {
    IamRolePermissionId id = new IamRolePermissionId("100", "READ");

    assertThat(id.equals("string")).isFalse();
  }

  @Test
  void hashCode_sameValues_returnsSame() {
    IamRolePermissionId id1 = new IamRolePermissionId("100", "READ");
    IamRolePermissionId id2 = new IamRolePermissionId("100", "READ");

    assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
  }
}
