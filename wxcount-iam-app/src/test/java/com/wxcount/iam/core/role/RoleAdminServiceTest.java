/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.role;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamRole;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleAdminServiceTest {

  @Mock IamRoleRepository roleRepo;
  @Mock IamAclEntryRepository aclEntryRepo;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private RoleAdminService roleAdminService;

  @BeforeEach
  void setUp() {

    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    roleAdminService = new RoleAdminService(roleRepo, aclEntryRepo, tenantContext);
  }

  @Test
  @DisplayName("deleteRole：正常 → 软删 + 保存")
  void deleteRole_success() {
    IamRole role = new IamRole();
    role.setId("500");
    role.setCode("admin");
    role.setTenantId("t");
    when(roleRepo.findById("500")).thenReturn(Optional.of(role));
    when(aclEntryRepo.countActiveByRoleId("t", "500")).thenReturn(0L);

    roleAdminService.deleteRole("500");

    assertThat(role.getDeletedAt()).isNotNull();
    verify(roleRepo).save(role);
  }

  @Test
  @DisplayName("deleteRole：角色不存在 → NotFoundException(ROLE_NOT_FOUND)")
  void deleteRole_notFound() {
    when(roleRepo.findById("500")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> roleAdminService.deleteRole("500"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.ROLE_NOT_FOUND);
  }

  @Test
  @DisplayName("deleteRole：被引用 → ConflictException(ROLE_REFERENCED)")
  void deleteRole_referenced() {
    IamRole role = new IamRole();
    role.setId("500");
    role.setCode("admin");
    role.setTenantId("t");
    when(roleRepo.findById("500")).thenReturn(Optional.of(role));
    when(aclEntryRepo.countActiveByRoleId("t", "500")).thenReturn(3L);

    ConflictException ex =
        assertThrows(ConflictException.class, () -> roleAdminService.deleteRole("500"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.ROLE_REFERENCED);
    verify(roleRepo, never()).save(role);
  }
}
