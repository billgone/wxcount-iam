/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamUserRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SysAdminDirectoryServiceTest {

  @Mock IamUserRepository userRepository;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private SysAdminDirectoryService service;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new SysAdminDirectoryService(userRepository, tenantContext);
  }

  @Test
  @DisplayName("resolveSysAdminUserId：sys_admin 存在 + is_builtin=true → 返回 user id")
  void resolveSysAdminUserId_success() {
    IamUser sysAdmin = new IamUser();
    sysAdmin.setId("1");
    sysAdmin.setUsername("sys_admin");
    sysAdmin.setIsBuiltin(Boolean.TRUE);
    when(userRepository.findByTenantIdAndUsername("t", "sys_admin"))
        .thenReturn(Optional.of(sysAdmin));

    String result = service.resolveSysAdminUserId();

    assertThat(result).isEqualTo("1");
  }

  @Test
  @DisplayName("resolveSysAdminUserId：sys_admin 不存在 → NotFoundException(USER_NOT_FOUND)")
  void resolveSysAdminUserId_notFound() {
    when(userRepository.findByTenantIdAndUsername("t", "sys_admin")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.resolveSysAdminUserId());
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.USER_NOT_FOUND);
  }

  @Test
  @DisplayName("resolveSysAdminUserId：sys_admin 存在但 is_builtin=false → NotFoundException")
  void resolveSysAdminUserId_notBuiltin() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setUsername("sys_admin");
    user.setIsBuiltin(Boolean.FALSE);
    when(userRepository.findByTenantIdAndUsername("t", "sys_admin")).thenReturn(Optional.of(user));

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.resolveSysAdminUserId());
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.USER_NOT_FOUND);
  }
}
