/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IamRolePermissionTest {

  @Test
  void constructor_setsFields() {
    IamRolePermissionId id = new IamRolePermissionId("100", "READ");
    OffsetDateTime now = OffsetDateTime.now();

    IamRolePermission entity = new IamRolePermission();
    entity.setId(id);
    entity.setCreatedAt(now);

    assertThat(entity.getId()).isEqualTo(id);
    assertThat(entity.getCreatedAt()).isEqualTo(now);
  }

  @Test
  void id_getterSetter_works() {
    IamRolePermission entity = new IamRolePermission();
    IamRolePermissionId id = new IamRolePermissionId("100", "READ");

    entity.setId(id);

    assertThat(entity.getId()).isEqualTo(id);
    assertThat(entity.getId().getRoleId()).isEqualTo("100");
    assertThat(entity.getId().getPermissionCode()).isEqualTo("READ");
  }

  @Test
  void tenantId_getterSetter_works() {
    IamRolePermission entity = new IamRolePermission();
    entity.setTenantId("guolian");

    assertThat(entity.getTenantId()).isEqualTo("guolian");
  }

  @Test
  void createdAt_getterSetter_works() {
    IamRolePermission entity = new IamRolePermission();
    OffsetDateTime now = OffsetDateTime.now();

    entity.setCreatedAt(now);

    assertThat(entity.getCreatedAt()).isEqualTo(now);
  }
}
