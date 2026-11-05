/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.acl.AclCacheService;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.repository.IamTeamRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IamTeamChainServiceTest {

  @Mock IamTeamRepository teamRepository;
  @Mock AclCacheService cacheService;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private IamTeamChainService service;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new IamTeamChainService(teamRepository, cacheService, tenantContext);
  }

  @Test
  @DisplayName("getAncestorTeamIds：正常 team path → 反转为自身在前根在后")
  void getAncestorTeamIds_success() {
    IamTeam team = new IamTeam();
    team.setId("10");
    team.setTenantId("t");
    team.setPath("1.5.10");

    when(teamRepository.findById("10")).thenReturn(Optional.of(team));

    when(cacheService.getTeamAncestors(eq("10"), any()))
        .thenAnswer(
            inv -> {
              java.util.function.Supplier<List<Long>> loader = inv.getArgument(1);
              return loader.get();
            });

    List<String> result = service.getAncestorTeamIds("10");

    assertThat(result).containsExactly("10", "5", "1");
  }

  @Test
  @DisplayName("getAncestorTeamIds：team 不存在 → 空链（不抛异常）")
  void getAncestorTeamIds_notFound() {
    when(teamRepository.findById("99")).thenReturn(Optional.empty());
    when(cacheService.getTeamAncestors(eq("99"), any()))
        .thenAnswer(
            inv -> {
              java.util.function.Supplier<List<Long>> loader = inv.getArgument(1);
              return loader.get();
            });

    List<String> result = service.getAncestorTeamIds("99");

    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("getAncestorTeamIds：path 为 null → SystemException")
  void getAncestorTeamIds_nullPath() {
    IamTeam team = new IamTeam();
    team.setId("10");
    team.setTenantId("t");
    team.setPath(null);

    when(teamRepository.findById("10")).thenReturn(Optional.of(team));
    when(cacheService.getTeamAncestors(eq("10"), any()))
        .thenAnswer(
            inv -> {
              java.util.function.Supplier<List<Long>> loader = inv.getArgument(1);
              return loader.get();
            });

    SystemException ex =
        assertThrows(SystemException.class, () -> service.getAncestorTeamIds("10"));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }

  @Test
  @DisplayName("getAncestorTeamIds：path 为空字符串 → SystemException")
  void getAncestorTeamIds_blankPath() {
    IamTeam team = new IamTeam();
    team.setId("10");
    team.setTenantId("t");
    team.setPath("");

    when(teamRepository.findById("10")).thenReturn(Optional.of(team));
    when(cacheService.getTeamAncestors(eq("10"), any()))
        .thenAnswer(
            inv -> {
              java.util.function.Supplier<List<Long>> loader = inv.getArgument(1);
              return loader.get();
            });

    SystemException ex =
        assertThrows(SystemException.class, () -> service.getAncestorTeamIds("10"));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }

  @Test
  @DisplayName("getRootTeamId：根团队存在 → 返回 id（经缓存 team:root:id，M2-P4 Task 4 根因修复）")
  void getRootTeamId_success() {
    IamTeam rootTeam = new IamTeam();
    rootTeam.setId("1");
    rootTeam.setCode("root");
    when(teamRepository.findByTenantIdAndCode("t", "root")).thenReturn(Optional.of(rootTeam));

    when(cacheService.getRootTeamId(any()))
        .thenAnswer(
            inv -> {
              java.util.function.Supplier<String> loader = inv.getArgument(0);
              return loader.get();
            });

    String result = service.getRootTeamId();

    assertThat(result).isEqualTo("1");
    org.mockito.Mockito.verify(teamRepository).findByTenantIdAndCode("t", "root");
  }

  @Test
  @DisplayName("getRootTeamId：根团队不存在 → SystemException（loader 内 fail-fast，no fallback）")
  void getRootTeamId_notFound() {
    when(teamRepository.findByTenantIdAndCode("t", "root")).thenReturn(Optional.empty());
    when(cacheService.getRootTeamId(any()))
        .thenAnswer(
            inv -> {
              java.util.function.Supplier<String> loader = inv.getArgument(0);
              return loader.get();
            });

    SystemException ex = assertThrows(SystemException.class, () -> service.getRootTeamId());
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }
}
