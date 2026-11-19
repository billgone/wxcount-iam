/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.acl.AclCacheService;
import com.wxcount.iam.core.entity.IamPosition;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.dto.iam.team.MemberResponse;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TeamMemberServiceTest {

  private IamUserRepository userRepo;
  private IamTeamRepository teamRepo;
  private IamPositionRepository positionRepo;
  private IamUserTeamRepository userTeamRepo;
  private com.wxcount.framework.tenant.TenantContext tenantContext;
  private TeamMemberService service;

  @BeforeEach
  void setUp() {
    userRepo = mock(IamUserRepository.class);
    teamRepo = mock(IamTeamRepository.class);
    positionRepo = mock(IamPositionRepository.class);
    userTeamRepo = mock(IamUserTeamRepository.class);
    tenantContext = mock(TenantContext.class);
    when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service =
        new TeamMemberService(
            userRepo,
            teamRepo,
            positionRepo,
            userTeamRepo,
            mock(AclCacheService.class),
            tenantContext);

    ((ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(TeamMemberService.class))
        .setLevel(ch.qos.logback.classic.Level.DEBUG);
  }

  @AfterEach
  void restoreLogLevel() {
    ((ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(TeamMemberService.class))
        .setLevel(null);
  }

  @Test
  @DisplayName("bindMember positionId=null：position 保持 null，响应 position 字段为 null")
  void bindMember_nullPosition_positionFieldsNull() {
    when(userRepo.findById("10")).thenReturn(Optional.of(user("10", "u1")));
    when(teamRepo.findById("20")).thenReturn(Optional.of(team("20", "t1", "20")));
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.empty());
    when(userTeamRepo.save(any(IamUserTeam.class)))
        .thenAnswer(
            inv -> {
              IamUserTeam ut = inv.getArgument(0);
              ut.setId("101");
              return ut;
            });

    MemberResponse result = service.bindMember("10", "20", null, false);

    assertEquals("10", result.userId());
    org.junit.jupiter.api.Assertions.assertNull(result.positionId(), "无 position → null");
    org.junit.jupiter.api.Assertions.assertNull(result.positionCode(), "无 position → null");
  }

  @Test
  @DisplayName("bindMember 正常（isPrimary=false）：创建绑定 + save")
  void bindMember_normal() {
    when(userRepo.findById("10")).thenReturn(Optional.of(user("10", "u1")));
    when(teamRepo.findById("20")).thenReturn(Optional.of(team("20", "t1", "20")));
    when(positionRepo.findById("30")).thenReturn(Optional.of(position("30", "tech_lead")));
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.empty());
    when(userTeamRepo.save(any(IamUserTeam.class)))
        .thenAnswer(
            inv -> {
              IamUserTeam ut = inv.getArgument(0);
              ut.setId("100");
              return ut;
            });

    MemberResponse result = service.bindMember("10", "20", "30", false);

    org.mockito.ArgumentCaptor<IamUserTeam> bindCaptor =
        org.mockito.ArgumentCaptor.forClass(IamUserTeam.class);
    verify(userTeamRepo).save(bindCaptor.capture());
    IamUserTeam bound = bindCaptor.getValue();
    org.junit.jupiter.api.Assertions.assertEquals("10", bound.getUser().getId());
    org.junit.jupiter.api.Assertions.assertEquals("20", bound.getTeam().getId());
    org.junit.jupiter.api.Assertions.assertEquals("30", bound.getPosition().getId());
    org.junit.jupiter.api.Assertions.assertEquals(Boolean.FALSE, bound.getIsPrimary());
    assertEquals("10", result.userId());
    assertEquals("20", result.teamId());
    assertEquals("30", result.positionId());
    assertEquals(false, result.isPrimary());
  }

  @Test
  @DisplayName("bindMember 已绑定（同 user×team 未软删）→ throw TEAM-2006 MEMBER_ALREADY_BOUND")
  void bindMember_alreadyBound_throws2006() {
    when(userRepo.findById("10")).thenReturn(Optional.of(user("10", "u1")));
    when(teamRepo.findById("20")).thenReturn(Optional.of(team("20", "t1", "20")));
    when(positionRepo.findById("30")).thenReturn(Optional.of(position("30", "tech_lead")));
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.of(userTeam("99", "10", "20", false)));

    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.bindMember("10", "20", "30", false));
    assertEquals(TeamErrorCode.MEMBER_ALREADY_BOUND.code(), ex.getErrorCode().code());

    verify(userTeamRepo).findByTenantIdAndUserIdAndTeamId("t", "10", "20");
    verifyNoMoreInteractions(userTeamRepo);
  }

  @Test
  @DisplayName("bindMember isPrimary=true 但 user 已有主部门 → throw TEAM-2008 PRIMARY_TEAM_CONFLICT")
  void bindMember_isPrimaryConflict_throws2008() {
    when(userRepo.findById("10")).thenReturn(Optional.of(user("10", "u1")));
    when(teamRepo.findById("20")).thenReturn(Optional.of(team("20", "t1", "20")));
    when(positionRepo.findById("30")).thenReturn(Optional.of(position("30", "tech_lead")));
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.empty());

    when(userTeamRepo.findByTenantIdAndUserIdAndIsPrimary("t", "10", true))
        .thenReturn(List.of(userTeam("98", "10", "50", true)));

    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.bindMember("10", "20", "30", true));
    assertEquals(TeamErrorCode.PRIMARY_TEAM_CONFLICT.code(), ex.getErrorCode().code());

    verify(userTeamRepo).findByTenantIdAndUserIdAndTeamId("t", "10", "20");
    verify(userTeamRepo).findByTenantIdAndUserIdAndIsPrimary("t", "10", true);
    verifyNoMoreInteractions(userTeamRepo);
  }

  @Test
  @DisplayName("bindMember user 未找到 → throw NOT_FOUND")
  void bindMember_userNotFound_throws() {
    when(userRepo.findById("99")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.bindMember("99", "20", null, false));
    assertEquals(TeamErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("unbindMember 正常：软删绑定（set deletedAt + save）")
  void unbindMember_normal() {
    IamUserTeam existing = userTeam("99", "10", "20", false);
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.of(existing));

    service.unbindMember("10", "20");

    verify(userTeamRepo).save(existing);
    assertEquals(1, existing.getDeletedAt() == null ? 0 : 1, "unbind 后 deletedAt 应被设置");
  }

  @Test
  @DisplayName("unbindMember 未绑定 → throw TEAM-2007 MEMBER_NOT_FOUND")
  void unbindMember_notBound_throws2007() {
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.unbindMember("10", "20"));
    assertEquals(TeamErrorCode.MEMBER_NOT_FOUND.code(), ex.getErrorCode().code());

    verify(userTeamRepo).findByTenantIdAndUserIdAndTeamId("t", "10", "20");
    verifyNoMoreInteractions(userTeamRepo);
  }

  @Test
  @DisplayName("setPrimary 正常：先 unset 旧主部门（team50）再设新主部门（team20）")
  void setPrimary_normal_unsetsOldPrimaryFirst() {
    IamUserTeam current = userTeam("99", "10", "20", false);
    IamUserTeam oldPrimary = userTeam("98", "10", "50", true);
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.of(current));
    when(userTeamRepo.findByTenantIdAndUserIdAndIsPrimary("t", "10", true))
        .thenReturn(List.of(oldPrimary));

    service.setPrimary("10", "20");

    verify(userTeamRepo).saveAndFlush(oldPrimary);
    assertEquals(false, oldPrimary.getIsPrimary(), "旧主部门应 unset");

    verify(userTeamRepo).save(current);
    assertEquals(true, current.getIsPrimary(), "当前 team 应设为主部门");

    verify(userRepo).save(current.getUser());
    assertEquals("20", current.getUser().getOwnerTeamId(), "owner_team_id 应同步为新主团队 id");
  }

  @Test
  @DisplayName("setPrimary 未绑定 → throw TEAM-2007")
  void setPrimary_notBound_throws2007() {
    when(userTeamRepo.findByTenantIdAndUserIdAndTeamId("t", "10", "20"))
        .thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.setPrimary("10", "20"));
    assertEquals(TeamErrorCode.MEMBER_NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("findByTeamSubtree：path 不为空时使用 ltree <@ 查询")
  void findByTeamSubtree_withPath_usesLtreeQuery() {
    IamTeam root = team("20", "root", "20");
    when(teamRepo.findById("20")).thenReturn(Optional.of(root));
    MemberSummary m1 = mockSummary("10", "u1", "20", "root", "30", "tech_lead", true);
    MemberSummary m2 = mockSummary("11", "u2", "21", "child", null, null, false);
    when(userTeamRepo.findMembersByTeamSubtreeByPath(eq("t"), eq("20")))
        .thenReturn(List.of(m1, m2));

    List<MemberResponse> result = service.findByTeamSubtree("20");

    assertEquals(2, result.size());
    assertEquals("10", result.get(0).userId());
    assertEquals("tech_lead", result.get(0).positionCode());
    verify(userTeamRepo).findMembersByTeamSubtreeByPath(eq("t"), eq("20"));
  }

  @Test
  @DisplayName("findByTeamSubtree：path 为空时 fallback 到递归 CTE")
  void findByTeamSubtree_nullPath_fallbackToCte() {
    when(teamRepo.findById("1")).thenReturn(Optional.of(team("1", "root", null)));
    when(userTeamRepo.findMembersByTeamSubtree(eq("t"), eq("1"))).thenReturn(List.of());
    List<MemberResponse> result = service.findByTeamSubtree("1");
    assertEquals(0, result.size());
    verify(userTeamRepo).findMembersByTeamSubtree(eq("t"), eq("1"));
  }

  @Test
  @DisplayName("findByTeamSubtree：team 不存在 → NotFoundException")
  void findByTeamSubtree_teamNotFound() {
    when(teamRepo.findById("99")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.findByTeamSubtree("99"));
    assertEquals(TeamErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("bindMember positionId 非空但 position 不存在 → NotFoundException")
  void bindMember_positionNotFound() {
    when(userRepo.findById("10")).thenReturn(Optional.of(user("10", "u1")));
    when(teamRepo.findById("20")).thenReturn(Optional.of(team("20", "t1", "20")));
    when(positionRepo.findById("99")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.bindMember("10", "20", "99", false));
    assertEquals(TeamErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  private static IamUser user(String id, String username) {
    IamUser u = new IamUser();
    u.setId(id);
    u.setUsername(username);
    u.setTenantId("t");
    return u;
  }

  private static IamTeam team(String id, String code, String path) {
    IamTeam t = new IamTeam();
    t.setId(id);
    t.setTenantId("t");
    t.setCode(code);
    t.setName(code);
    t.setPath(path);
    t.setIsBuiltin(false);
    return t;
  }

  private static IamPosition position(String id, String code) {
    IamPosition p = new IamPosition();
    p.setId(id);
    p.setTenantId("t");
    p.setCode(code);
    p.setName(code);
    return p;
  }

  private static IamUserTeam userTeam(String id, String userId, String teamId, boolean primary) {
    IamUserTeam ut = new IamUserTeam();
    ut.setId(id);
    ut.setTenantId("t");
    ut.setUser(user(userId, "u"));
    ut.setTeam(team(teamId, "t", String.valueOf(teamId)));
    ut.setIsPrimary(primary);
    return ut;
  }

  private static MemberSummary mockSummary(
      String userId,
      String username,
      String teamId,
      String teamCode,
      String positionId,
      String positionCode,
      boolean isPrimary) {
    MemberSummary s = org.mockito.Mockito.mock(MemberSummary.class);
    when(s.getUserId()).thenReturn(userId);
    when(s.getUsername()).thenReturn(username);
    when(s.getDisplayName()).thenReturn(username);
    when(s.getTeamId()).thenReturn(teamId);
    when(s.getTeamCode()).thenReturn(teamCode);
    when(s.getPositionId()).thenReturn(positionId);
    when(s.getPositionCode()).thenReturn(positionCode);
    when(s.getIsPrimary()).thenReturn(isPrimary);
    return s;
  }
}
