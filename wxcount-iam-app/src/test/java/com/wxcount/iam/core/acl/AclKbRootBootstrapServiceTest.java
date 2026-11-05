/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.InternalErrorException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.enums.ChainNode;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclKbRootBootstrapServiceTest {

  @Mock IamUserRepository userRepository;
  @Mock AclService aclService;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private AclKbRootBootstrapService service;

  @BeforeEach
  void setUp() {

    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new AclKbRootBootstrapService(userRepository, aclService, tenantContext);
  }

  @Test
  @DisplayName("resolvePrimaryTeamId：用户存在 + owner_team_id 正常 → 返回团队 id")
  void resolvePrimaryTeamId_success() {
    IamUser user = new IamUser();
    user.setId("42");
    user.setTenantId("t");
    user.setOwnerTeamId("5");
    when(userRepository.findById("42")).thenReturn(Optional.of(user));

    String result = service.resolvePrimaryTeamId("42");

    assertThat(result).isEqualTo("5");
  }

  @Test
  @DisplayName("resolvePrimaryTeamId：用户不存在 → NotFoundException(USER_NOT_FOUND)")
  void resolvePrimaryTeamId_userNotFound() {
    when(userRepository.findById("42")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.resolvePrimaryTeamId("42"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.USER_NOT_FOUND);
  }

  @Test
  @DisplayName("resolvePrimaryTeamId：owner_team_id 为 NULL → InternalErrorException")
  void resolvePrimaryTeamId_nullOwnerTeamId() {
    IamUser user = new IamUser();
    user.setId("42");
    user.setTenantId("t");
    user.setOwnerTeamId(null);
    when(userRepository.findById("42")).thenReturn(Optional.of(user));

    InternalErrorException ex =
        assertThrows(InternalErrorException.class, () -> service.resolvePrimaryTeamId("42"));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }

  @Test
  @DisplayName("grantCreatorManager：委托 AclService.grantSystemInternal 跳过 admin 校验")
  void grantCreatorManager() {

    IamUser user = new IamUser();
    user.setId("42");
    user.setTenantId("t");
    when(userRepository.findById("42")).thenReturn(Optional.of(user));

    service.grantCreatorManager("42", "100");

    ChainNode expectedTarget = ChainNode.instance(ResourceType.KB_CATEGORY.name(), "100");
    verify(aclService).grantSystemInternal(expectedTarget, SubjectType.USER, "42", "manager");
  }

  @Test
  @DisplayName("grantCreatorManager：创建者用户不存在 → NotFoundException(USER_NOT_FOUND)")
  void grantCreatorManager_userNotFound() {
    when(userRepository.findById("42")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.grantCreatorManager("42", "100"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.USER_NOT_FOUND);
  }
}
