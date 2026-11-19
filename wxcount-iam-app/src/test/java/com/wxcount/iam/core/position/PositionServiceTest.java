/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.position;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamPosition;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.error.PositionErrorCode;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class PositionServiceTest {

  private IamPositionRepository repo;
  private IamTeamRepository teamRepo;
  private com.wxcount.framework.tenant.TenantContext tenantContext;
  private PositionService service;

  @BeforeEach
  void setUp() {
    repo = mock(IamPositionRepository.class);
    teamRepo = mock(IamTeamRepository.class);
    tenantContext = mock(com.wxcount.framework.tenant.TenantContext.class);
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new PositionService(repo, teamRepo, tenantContext);
  }

  @Test
  @DisplayName("create 正常：保存 + 返回 DTO（owner_team_id 默认根团队）")
  void create_normal() {
    when(repo.existsByTenantIdAndCode("t", "pm")).thenReturn(false);
    IamTeam rootTeam = new IamTeam();
    rootTeam.setId("1");
    rootTeam.setCode(IamTeamChainApi.ROOT_TEAM_CODE);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.of(rootTeam));
    when(repo.save(any(IamPosition.class)))
        .thenAnswer(
            inv -> {
              IamPosition p = inv.getArgument(0);
              p.setId("10");
              return p;
            });
    var result = service.create("pm", "项目经理", "项目管理");
    assertEquals("pm", result.code());
    assertEquals("10", result.id());

    org.mockito.ArgumentCaptor<IamPosition> captor =
        org.mockito.ArgumentCaptor.forClass(IamPosition.class);
    verify(repo).save(captor.capture());
    assertEquals("1", captor.getValue().getOwnerTeamId(), "owner_team_id 应默认根团队 id");
  }

  @Test
  @DisplayName("create code 冲突 → throw POS-4002 CODE_CONFLICT")
  void create_codeConflict_throws4002() {
    when(repo.existsByTenantIdAndCode("t", "pm")).thenReturn(true);
    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.create("pm", "项目经理", null));
    assertEquals(PositionErrorCode.CODE_CONFLICT.code(), ex.getErrorCode().code());

    verify(repo).existsByTenantIdAndCode("t", "pm");
    verifyNoMoreInteractions(repo);
  }

  @Test
  @DisplayName("create name 冲突（同 owner_team_id 下 name 已存在）→ throw POS-4004 NAME_CONFLICT")
  void create_nameConflict_throws4004() {
    when(repo.existsByTenantIdAndCode("t", "pm")).thenReturn(false);
    IamTeam rootTeam = new IamTeam();
    rootTeam.setId("1");
    rootTeam.setCode(IamTeamChainApi.ROOT_TEAM_CODE);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.of(rootTeam));
    when(repo.existsByTenantIdAndOwnerTeamIdAndName("t", "1", "项目经理")).thenReturn(true);
    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.create("pm", "项目经理", null));
    assertEquals(PositionErrorCode.NAME_CONFLICT.code(), ex.getErrorCode().code());

    verify(repo).existsByTenantIdAndCode("t", "pm");
    verify(repo).existsByTenantIdAndOwnerTeamIdAndName("t", "1", "项目经理");
    verifyNoMoreInteractions(repo);
  }

  @Test
  @DisplayName("create name 冲突并发兜底（save 撞 uk_iam_position_owner_team_id_and_name）→ throw POS-4004")
  void create_nameConflictConcurrent_throws4004() {
    when(repo.existsByTenantIdAndCode("t", "pm")).thenReturn(false);
    IamTeam rootTeam = new IamTeam();
    rootTeam.setId("1");
    rootTeam.setCode(IamTeamChainApi.ROOT_TEAM_CODE);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.of(rootTeam));
    when(repo.existsByTenantIdAndOwnerTeamIdAndName("t", "1", "项目经理")).thenReturn(false);
    when(repo.save(any(IamPosition.class)))
        .thenThrow(
            new org.springframework.dao.DataIntegrityViolationException(
                "duplicate key value violates unique constraint"
                    + " \"uk_iam_position_owner_team_id_and_name\""));
    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.create("pm", "项目经理", null));
    assertEquals(PositionErrorCode.NAME_CONFLICT.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("update 正常（code 不变）：保存")
  void update_normal_sameCode() {
    IamPosition existing = position("10", "pm", "项目经理");
    when(repo.findById("10")).thenReturn(Optional.of(existing));
    when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    var result = service.update("10", "pm", "项目经理V2", "描述");
    assertEquals("项目经理V2", result.name());
  }

  @Test
  @DisplayName("update code 改为已存在 code → throw POS-4002")
  void update_codeConflict_throws4002() {
    IamPosition existing = position("10", "pm", "项目经理");
    when(repo.findById("10")).thenReturn(Optional.of(existing));
    when(repo.existsByTenantIdAndCode("t", "tech_lead")).thenReturn(true);
    ConflictException ex =
        assertThrows(
            ConflictException.class, () -> service.update("10", "tech_lead", "技术负责人", null));
    assertEquals(PositionErrorCode.CODE_CONFLICT.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("update name 改为同团队已存在 name → throw POS-4004 NAME_CONFLICT")
  void update_nameConflict_throws4004() {
    IamPosition existing = position("10", "pm", "项目经理");
    existing.setOwnerTeamId("1");
    when(repo.findById("10")).thenReturn(Optional.of(existing));
    when(repo.existsByTenantIdAndOwnerTeamIdAndName("t", "1", "技术负责人")).thenReturn(true);
    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.update("10", "pm", "技术负责人", null));
    assertEquals(PositionErrorCode.NAME_CONFLICT.code(), ex.getErrorCode().code());

    verify(repo).findById("10");
    verify(repo).existsByTenantIdAndOwnerTeamIdAndName("t", "1", "技术负责人");
    verifyNoMoreInteractions(repo);
  }

  @Test
  @DisplayName("update name 并发兜底（save 撞 uk_iam_position_owner_team_id_and_name）→ throw POS-4004")
  void update_nameConflictConcurrent_throws4004() {
    IamPosition existing = position("10", "pm", "项目经理");
    existing.setOwnerTeamId("1");
    when(repo.findById("10")).thenReturn(Optional.of(existing));
    when(repo.existsByTenantIdAndOwnerTeamIdAndName("t", "1", "技术负责人")).thenReturn(false);
    when(repo.save(any(IamPosition.class)))
        .thenThrow(
            new org.springframework.dao.DataIntegrityViolationException(
                "duplicate key value violates unique constraint"
                    + " \"uk_iam_position_owner_team_id_and_name\""));
    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.update("10", "pm", "技术负责人", null));
    assertEquals(PositionErrorCode.NAME_CONFLICT.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("update 未找到 → throw POS-4001 NOT_FOUND")
  void update_notFound_throws4001() {
    when(repo.findById("99")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.update("99", "x", "y", null));
    assertEquals(PositionErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("delete 正常：软删（set deletedAt）")
  void delete_normal_softDelete() {
    IamPosition existing = position("10", "pm", "项目经理");
    when(repo.findById("10")).thenReturn(Optional.of(existing));
    when(repo.isInUse("t", "10")).thenReturn(false);
    service.delete("10");
    verify(repo).save(existing);
    assertEquals(1, existing.getDeletedAt() == null ? 0 : 1, "deletedAt 应被设置");
  }

  @Test
  @DisplayName("delete 被引用 → throw POS-4003 IN_USE（no-fallback）")
  void delete_inUse_throws4003() {
    IamPosition existing = position("10", "pm", "项目经理");
    when(repo.findById("10")).thenReturn(Optional.of(existing));
    when(repo.isInUse("t", "10")).thenReturn(true);
    ConflictException ex = assertThrows(ConflictException.class, () -> service.delete("10"));
    assertEquals(PositionErrorCode.IN_USE.code(), ex.getErrorCode().code());

    verify(repo).findById("10");
    verify(repo).isInUse("t", "10");
    verifyNoMoreInteractions(repo);
  }

  @Test
  @DisplayName("delete 未找到 → throw POS-4001")
  void delete_notFound_throws4001() {
    when(repo.findById("99")).thenReturn(Optional.empty());
    NotFoundException ex = assertThrows(NotFoundException.class, () -> service.delete("99"));
    assertEquals(PositionErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("list keyword=null 委托 repo.search(tenantId, keyword, pageable)")
  void list_nullKeyword_delegates() {
    Pageable pageable = PageRequest.of(0, 10);
    Page<IamPosition> mockPage = Page.empty(pageable);
    when(repo.search(any(), any(), any())).thenReturn(mockPage);
    service.list(null, pageable);

    verify(repo).search("t", null, pageable);
  }

  private static IamPosition position(String id, String code, String name) {
    IamPosition p = new IamPosition();
    p.setId(id);
    p.setCode(code);
    p.setName(name);
    p.setTenantId("t");
    return p;
  }
}
