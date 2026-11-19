/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbOwnershipQueryApi;
import com.wxcount.iam.sdk.dto.iam.team.TeamResponse;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TeamTreeServiceTest {

  private IamTeamRepository teamRepo;
  private IamUserTeamRepository userTeamRepo;
  private IamAclEntryRepository aclEntryRepo;
  private IamUserRepository userRepo;
  private IamPositionRepository positionRepo;
  private IamRoleRepository roleRepo;
  private IamOauth2ClientRepository oauth2ClientRepo;
  private KbOwnershipQueryApi kbOwnershipQuery;
  private com.wxcount.framework.tenant.TenantContext tenantContext;
  private TeamTreeService service;

  @BeforeEach
  void setUp() {
    teamRepo = mock(IamTeamRepository.class);
    userTeamRepo = mock(IamUserTeamRepository.class);
    aclEntryRepo = mock(IamAclEntryRepository.class);
    userRepo = mock(IamUserRepository.class);
    positionRepo = mock(IamPositionRepository.class);
    roleRepo = mock(IamRoleRepository.class);
    oauth2ClientRepo = mock(IamOauth2ClientRepository.class);
    kbOwnershipQuery = mock(KbOwnershipQueryApi.class);
    tenantContext = mock(TenantContext.class);
    when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service =
        new TeamTreeService(
            teamRepo,
            userTeamRepo,
            aclEntryRepo,
            userRepo,
            positionRepo,
            roleRepo,
            oauth2ClientRepo,
            kbOwnershipQuery,
            mock(com.wxcount.iam.core.acl.AclCacheService.class),
            tenantContext);
  }

  @Test
  @DisplayName("createNode 根节点（parentId=NULL）：path=NULL，save 1 次")
  void createNode_root_pathNull() {
    when(teamRepo.findByTenantIdAndCode("t", "r1")).thenReturn(Optional.empty());

    java.util.List<String> savedPathsAtFlush = new java.util.ArrayList<>();
    when(teamRepo.saveAndFlush(any(IamTeam.class)))
        .thenAnswer(
            inv -> {
              IamTeam t = inv.getArgument(0);
              savedPathsAtFlush.add(t.getPath());
              if (t.getId() == null) {
                t.setId("10");
              }
              return t;
            });

    TeamResponse created = service.createNode("r1", "根1", null);

    assertEquals("r1", created.code());
    assertEquals("根1", created.name());

    assertEquals("10", created.path(), "根节点 path 应为 self.id");
    assertNull(created.parentId(), "根节点 parentId 为 NULL");

    org.mockito.ArgumentCaptor<IamTeam> flushCaptor =
        org.mockito.ArgumentCaptor.forClass(IamTeam.class);
    verify(teamRepo, org.mockito.Mockito.times(2)).saveAndFlush(flushCaptor.capture());
    org.junit.jupiter.api.Assertions.assertEquals(
        java.util.Arrays.asList(null, "10"),
        savedPathsAtFlush,
        "先 INSERT（path=NULL）再 UPDATE（path=self.id）");
  }

  @Test
  @DisplayName("createNode 子节点（parent 为根 path=NULL）：INSERT-then-UPDATE，path=self_id")
  void createNode_childWithRootParent_pathIsSelfId() {
    IamTeam root = team("1", "root", null, null, false);
    when(teamRepo.findByTenantIdAndCode("t", "c1")).thenReturn(Optional.empty());
    when(teamRepo.findById("1")).thenReturn(Optional.of(root));

    java.util.List<String> savedPathsAtFlush = new java.util.ArrayList<>();
    when(teamRepo.saveAndFlush(any(IamTeam.class)))
        .thenAnswer(
            inv -> {
              IamTeam t = inv.getArgument(0);
              savedPathsAtFlush.add(t.getPath());
              if (t.getId() == null) {
                t.setId("20");
              }
              return t;
            });

    TeamResponse created = service.createNode("c1", "子1", "1");

    assertEquals("20", created.path(), "根的子节点 path=self.id");
    assertEquals("1", created.parentId());

    org.mockito.ArgumentCaptor<IamTeam> flushCaptor =
        org.mockito.ArgumentCaptor.forClass(IamTeam.class);
    verify(teamRepo, org.mockito.Mockito.times(2)).saveAndFlush(flushCaptor.capture());
    org.junit.jupiter.api.Assertions.assertEquals(
        java.util.Arrays.asList(null, "20"),
        savedPathsAtFlush,
        "先 INSERT（path=NULL）再 UPDATE（path=self.id）");
  }

  @Test
  @DisplayName("createNode 深层子节点（parent.path='1.5'）：path='1.5.self_id'")
  void createNode_deepChild_pathIsParentPathDotSelfId() {
    IamTeam parent = team("5", "p", null, "1.5", false);
    when(teamRepo.findByTenantIdAndCode("t", "c2")).thenReturn(Optional.empty());
    when(teamRepo.findById("5")).thenReturn(Optional.of(parent));
    when(teamRepo.saveAndFlush(any(IamTeam.class)))
        .thenAnswer(
            inv -> {
              IamTeam t = inv.getArgument(0);
              if (t.getId() == null) {
                t.setId("30");
              }
              return t;
            });

    TeamResponse created = service.createNode("c2", "子2", "5");

    assertEquals("1.5.30", created.path(), "深层子节点 path=parent_path.self_id");
  }

  @Test
  @DisplayName("createNode 父节点未找到：throw NotFoundException(NOT_FOUND)")
  void createNode_parentNotFound_throws() {
    when(teamRepo.findByTenantIdAndCode("t", "c3")).thenReturn(Optional.empty());
    when(teamRepo.findById("99")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.createNode("c3", "子3", "99"));
    assertEquals(TeamErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("createNode code 冲突：throw ConflictException(CODE_CONFLICT)")
  void createNode_codeConflict_throws() {
    when(teamRepo.findByTenantIdAndCode("t", "existing"))
        .thenReturn(Optional.of(team("1", "existing", null, null, false)));

    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.createNode("existing", "已存在", null));
    assertEquals(TeamErrorCode.CODE_CONFLICT.code(), ex.getErrorCode().code());

    verify(teamRepo).findByTenantIdAndCode("t", "existing");
    verifyNoMoreInteractions(teamRepo);
  }

  @Test
  @DisplayName("moveNode self==target：throw BadRequestException(CYCLE)")
  void moveNode_selfEqualsTarget_throws() {
    IamTeam self = team("10", "n", null, "1.10", false);
    when(teamRepo.findById("10")).thenReturn(Optional.of(self));

    BadRequestException ex =
        assertThrows(BadRequestException.class, () -> service.moveNode("10", "10"));
    assertEquals(TeamErrorCode.CYCLE.code(), ex.getErrorCode().code());

    verify(teamRepo, org.mockito.Mockito.times(2)).findById("10");
    verifyNoMoreInteractions(teamRepo);
  }

  @Test
  @DisplayName("moveNode target 是 self 后代（target.path <@ self.path）：throw CYCLE")
  void moveNode_targetIsDescendant_throws() {
    IamTeam self = team("10", "n", null, "1.10", false);
    IamTeam descendant = team("20", "d", self, "1.10.20", false);
    when(teamRepo.findById("10")).thenReturn(Optional.of(self));
    when(teamRepo.findById("20")).thenReturn(Optional.of(descendant));

    BadRequestException ex =
        assertThrows(BadRequestException.class, () -> service.moveNode("10", "20"));
    assertEquals(TeamErrorCode.CYCLE.code(), ex.getErrorCode().code());

    verify(teamRepo).findById("10");
    verify(teamRepo).findById("20");
    verifyNoMoreInteractions(teamRepo);
  }

  @Test
  @DisplayName("moveNode self 是根（path=self.id）：正常移动到另一根下")
  void moveNode_rootToAnotherRoot_movesNormally() {

    IamTeam self = team("1", "root", null, "1", false);
    IamTeam target = team("2", "root2", null, "2", false);
    when(teamRepo.findById("1")).thenReturn(Optional.of(self));
    when(teamRepo.findById("2")).thenReturn(Optional.of(target));
    when(teamRepo.moveSubtree("t", "1", "2.1")).thenReturn(1);

    service.moveNode("1", "2");

    verify(teamRepo).moveSubtree("t", "1", "2.1");
  }

  @Test
  @DisplayName("moveNode 内置团队（root）：throw IS_BUILTIN")
  void moveNode_builtin_throws() {
    IamTeam builtin = team("1", IamTeamChainApi.ROOT_TEAM_CODE, null, null, true);
    when(teamRepo.findById("1")).thenReturn(Optional.of(builtin));

    ForbiddenException ex =
        assertThrows(ForbiddenException.class, () -> service.moveNode("1", "5"));
    assertEquals(TeamErrorCode.IS_BUILTIN.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("moveNode 正常（target 非根 path='2'）：moveSubtree('1.10', '2.10') + 更新 parent/path")
  void moveNode_normalToNonRoot_updatesSubtreeAndPath() {
    IamTeam self = team("10", "n", null, "1.10", false);
    IamTeam target = team("2", "t", null, "2", false);
    when(teamRepo.findById("10")).thenReturn(Optional.of(self));
    when(teamRepo.findById("2")).thenReturn(Optional.of(target));

    service.moveNode("10", "2");

    verify(teamRepo).moveSubtree(eq("t"), eq("1.10"), eq("2.10"));

    assertEquals("2", self.getParent().getId());
    assertEquals("2.10", self.getPath());
    verify(teamRepo).saveAndFlush(self);
  }

  @Test
  @DisplayName("moveNode 到根下（target.path=self.id）：newPrefix=target.path.self.id")
  void moveNode_toRoot_newPathIsTargetDotSelf() {
    IamTeam self = team("10", "n", null, "1.10", false);

    IamTeam rootTarget = team("2", "root2", null, "2", false);
    when(teamRepo.findById("10")).thenReturn(Optional.of(self));
    when(teamRepo.findById("2")).thenReturn(Optional.of(rootTarget));

    service.moveNode("10", "2");

    verify(teamRepo).moveSubtree(eq("t"), eq("1.10"), eq("2.10"));
    assertEquals("2.10", self.getPath(), "移到根下 path=target.self");
    assertEquals("2", self.getParent().getId());
  }

  @Test
  @DisplayName("moveNode 移动带子节点的子树：moveSubtree 更新所有子孙 path")
  void moveNode_withDescendants_updatesAllPaths() {

    IamTeam self = team("11", "child", null, "1.11", false);
    IamTeam target = team("2", "root2", null, "2", false);
    when(teamRepo.findById("11")).thenReturn(Optional.of(self));
    when(teamRepo.findById("2")).thenReturn(Optional.of(target));

    when(teamRepo.moveSubtree("t", "1.11", "2.11")).thenReturn(2);

    service.moveNode("11", "2");

    verify(teamRepo).moveSubtree(eq("t"), eq("1.11"), eq("2.11"));

    assertEquals("2.11", self.getPath());
    assertEquals("2", self.getParent().getId());
  }

  @Test
  @DisplayName("deleteNode 内置团队：throw IS_BUILTIN")
  void deleteNode_builtin_throws() {
    IamTeam builtin = team("1", IamTeamChainApi.ROOT_TEAM_CODE, null, null, true);
    when(teamRepo.findById("1")).thenReturn(Optional.of(builtin));

    ForbiddenException ex = assertThrows(ForbiddenException.class, () -> service.deleteNode("1"));
    assertEquals(TeamErrorCode.IS_BUILTIN.code(), ex.getErrorCode().code());
    verifyNoInteractions(userTeamRepo);
  }

  @Test
  @DisplayName("deleteNode 有子节点：throw HAS_CHILDREN（no-fallback）")
  void deleteNode_hasChildren_throws() {
    IamTeam node = team("10", "n", null, "1.10", false);
    when(teamRepo.findById("10")).thenReturn(Optional.of(node));
    when(teamRepo.findChildren("t", "10"))
        .thenReturn(List.of(team("11", "child", node, "1.10.11", false)));

    ConflictException ex = assertThrows(ConflictException.class, () -> service.deleteNode("10"));
    assertEquals(TeamErrorCode.HAS_CHILDREN.code(), ex.getErrorCode().code());

    verify(teamRepo).findById("10");
    verify(teamRepo).findChildren("t", "10");
    verifyNoMoreInteractions(teamRepo);
    verifyNoInteractions(userTeamRepo);
  }

  @Test
  @DisplayName("deleteNode 未找到：throw NOT_FOUND")
  void deleteNode_notFound_throws() {
    when(teamRepo.findById("99")).thenReturn(Optional.empty());
    NotFoundException ex = assertThrows(NotFoundException.class, () -> service.deleteNode("99"));
    assertEquals(TeamErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("deleteNode 正常：软删 team（set deletedAt + save）+ 解绑成员（softDeleteByTeamId）")
  void deleteNode_normal_softDeletesAndUnbinds() {
    IamTeam node = team("10", "n", null, "1.10", false);
    when(teamRepo.findById("10")).thenReturn(Optional.of(node));
    when(teamRepo.findChildren("t", "10")).thenReturn(List.of());
    when(userTeamRepo.softDeleteByTeamId(eq("t"), eq("10"), any())).thenReturn(3);

    service.deleteNode("10");

    verify(teamRepo).save(node);
    assertEquals(1, node.getDeletedAt() == null ? 0 : 1, "deletedAt 应被设置（软删标记）");

    verify(userTeamRepo).softDeleteByTeamId(eq("t"), eq("10"), any());

    verify(kbOwnershipQuery).hasOwnedCategory("10");
  }

  @Test
  @DisplayName("deleteNode KB 占有命中：hasOwnedCategory=true → throw HAS_OWNED_RESOURCES（R4 校验恢复）")
  void deleteNode_hasOwnedKbCategory_throws() {
    IamTeam node = team("10", "n", null, "1.10", false);
    when(teamRepo.findById("10")).thenReturn(Optional.of(node));
    when(teamRepo.findChildren("t", "10")).thenReturn(List.of());
    when(kbOwnershipQuery.hasOwnedCategory("10")).thenReturn(true);

    ConflictException ex = assertThrows(ConflictException.class, () -> service.deleteNode("10"));
    assertEquals(TeamErrorCode.HAS_OWNED_RESOURCES.code(), ex.getErrorCode().code());

    verify(teamRepo).findById("10");
    verify(teamRepo).findChildren("t", "10");
    verifyNoMoreInteractions(teamRepo);
    verifyNoInteractions(userTeamRepo);
  }

  private static IamTeam team(
      String id, String code, IamTeam parent, String path, boolean builtin) {
    IamTeam t = new IamTeam();
    t.setId(id);
    t.setCode(code);
    t.setName(code);
    t.setParent(parent);
    t.setPath(path);
    t.setIsBuiltin(builtin);
    t.setTenantId("t");
    return t;
  }

  @Test
  @DisplayName("updateNode: 内置团队改 code → throw ForbiddenException(IS_BUILTIN)")
  void updateNode_builtinChangeCode_throws() {
    IamTeam builtin = team("1", IamTeamChainApi.ROOT_TEAM_CODE, null, null, true);
    when(teamRepo.findById("1")).thenReturn(Optional.of(builtin));
    com.wxcount.common.exception.ForbiddenException ex =
        assertThrows(
            com.wxcount.common.exception.ForbiddenException.class,
            () -> service.updateNode("1", "renamed", "new-name"));
    assertEquals(TeamErrorCode.IS_BUILTIN.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("updateNode: 新 code 已被其他节点占用 → throw ConflictException(CODE_CONFLICT)")
  void updateNode_codeConflict_throws() {
    IamTeam node = team("5", "old_code", null, "1", false);
    when(teamRepo.findById("5")).thenReturn(Optional.of(node));
    when(teamRepo.findByTenantIdAndCode("t", "new_code"))
        .thenReturn(Optional.of(team("99", "new_code", null, "1", false)));
    com.wxcount.common.exception.ConflictException ex =
        assertThrows(
            com.wxcount.common.exception.ConflictException.class,
            () -> service.updateNode("5", "new_code", "name"));
    assertEquals(TeamErrorCode.CODE_CONFLICT.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("updateNode: 节点未找到 → throw NotFoundException")
  void updateNode_notFound_throws() {
    when(teamRepo.findById("99")).thenReturn(Optional.empty());
    com.wxcount.common.exception.NotFoundException ex =
        assertThrows(
            com.wxcount.common.exception.NotFoundException.class,
            () -> service.updateNode("99", "x", "x"));
    assertEquals(TeamErrorCode.NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("getTree: 单根无子 → 顶层 1 个根 + children 为空(buildTree 走 fallback empty list)")
  void getTree_rootWithNoChildren() {
    IamTeam root = team("1", "root", null, "1", false);
    when(teamRepo.findAllActive("t")).thenReturn(java.util.List.of(root));
    var result = service.getTree();
    assertEquals(1, result.size());
    assertEquals("root", result.get(0).code());
    assertEquals(0, result.get(0).children().size());
  }
}
