/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import com.wxcount.iam.core.repository.IamInvitationRepository;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IamInvitationEntityTest {

  @Test
  @DisplayName("IamInvitation 标注 @Entity + @Table(iam_invitation) + 继承 BaseEntity")
  void isJpaEntity() {
    assertTrue(IamInvitation.class.isAnnotationPresent(Entity.class), "缺少 @Entity");
    Table table = IamInvitation.class.getAnnotation(Table.class);
    assertNotNull(table, "缺少 @Table");
    assertEquals("iam_invitation", table.name(), "@Table name 应为 iam_invitation");
    assertTrue(
        IamBaseEntity.class.isAssignableFrom(IamInvitation.class),
        "应继承 IamBaseEntity（nanoID 版通用列基座，语义对齐 BaseEntity）");
  }

  @Test
  @DisplayName("无参构造器（JPA 要求）")
  void hasNoArgConstructor() throws NoSuchMethodException {
    assertNotNull(IamInvitation.class.getDeclaredConstructor(), "JPA 要求无参构造器（缺失即实例化失败）");
  }

  @Test
  @DisplayName("tenantId getter/setter（shared schema 租户隔离列）")
  void tenantId() {
    IamInvitation inv = new IamInvitation();
    inv.setTenantId("guolian");
    org.junit.jupiter.api.Assertions.assertEquals("guolian", inv.getTenantId());
  }

  @Test
  @DisplayName("IamInvitationRepository 接口存在（可被 @EnableJpaRepositories 扫描注入）")
  void repositoryInterfaceExists() {
    assertNotNull(IamInvitationRepository.class, "IamInvitationRepository 接口缺失");
    assertTrue(IamInvitationRepository.class.isInterface(), "IamInvitationRepository 应为接口");
  }
}
