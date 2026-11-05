/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserTeamLookupTest {

  @Mock IamUserTeamRepository userTeamRepository;
  @Mock AclCacheService cacheService;
  @Mock TenantContext tenantContext;

  private UserTeamLookup service;

  @BeforeEach
  void setUp() {
    lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new UserTeamLookup(userTeamRepository, cacheService, tenantContext);
  }

  @Test
  @DisplayName("findTeamIdsOfUser：经缓存查询用户团队")
  void findTeamIdsOfUser() {
    when(cacheService.getUserTeams(eq("1"), any())).thenReturn(Set.of("10", "20"));

    var result = service.findTeamIdsOfUser("1");

    assertThat(result).hasSize(2);
    assertThat(result).containsExactlyInAnyOrder("10", "20");
    verify(cacheService).getUserTeams(eq("1"), any());
  }
}
