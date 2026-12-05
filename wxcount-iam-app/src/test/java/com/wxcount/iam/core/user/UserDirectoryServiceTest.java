/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.acl.AclResolveBatchService;
import com.wxcount.iam.core.acl.PermissionCode;
import com.wxcount.iam.core.acl.ResourceType;
import com.wxcount.iam.core.acl.SubjectType;
import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAccountRepository;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.enums.AccountStatus;
import com.wxcount.iam.sdk.enums.UserStatus;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class UserDirectoryServiceTest {

  private IamUserRepository userRepo;
  private IamAccountRepository accountRepo;
  private IamUserTeamRepository userTeamRepo;
  private IamAclEntryRepository aclEntryRepo;
  private com.wxcount.iam.core.acl.AclCacheService aclCacheService;
  private com.wxcount.iam.core.acl.AclResolveBatchService aclResolveBatchService;
  private TenantContext tenantContext;
  private PersonalSpaceTakeoverTrigger personalSpaceTakeoverTrigger;
  private UserDirectoryService service;

  @BeforeEach
  void setUp() {
    userRepo = mock(IamUserRepository.class);
    accountRepo = mock(IamAccountRepository.class);
    userTeamRepo = mock(IamUserTeamRepository.class);
    aclEntryRepo = mock(IamAclEntryRepository.class);
    personalSpaceTakeoverTrigger = mock(PersonalSpaceTakeoverTrigger.class);
    aclCacheService = mock(com.wxcount.iam.core.acl.AclCacheService.class);
    aclResolveBatchService = mock(com.wxcount.iam.core.acl.AclResolveBatchService.class);
    tenantContext = mock(TenantContext.class);
    when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service =
        new UserDirectoryService(
            userRepo,
            accountRepo,
            userTeamRepo,
            aclEntryRepo,
            personalSpaceTakeoverTrigger,
            aclCacheService,
            aclResolveBatchService,
            tenantContext);

    ((ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(UserDirectoryService.class))
        .setLevel(ch.qos.logback.classic.Level.DEBUG);
  }

  @AfterEach
  void restoreLogLevel() {
    ((ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(UserDirectoryService.class))
        .setLevel(null);
  }

  @Test
  @DisplayName("get：roles 按引擎结果填实并字典序输出（入参集合迭代顺序 ≠ 字典序，漏排序必红）")
  void get_rolesSortedFromEngineResult() {
    IamUser user = user("10", "u1", "active");
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    when(userTeamRepo.findMembersOfUsers(eq("t"), anyCollection())).thenReturn(List.of());

    stubDirectoryAcl(
        Set.of(),
        Map.of("10", EnumSet.of(PermissionCode.KB_CATEGORY_READ, PermissionCode.IAM_USER_VIEW)));

    var result = service.get("10");

    assertEquals("10", result.id());
    assertEquals("u1", result.username());
    assertEquals(
        List.of("IAM_USER_VIEW", "KB_CATEGORY_READ"),
        result.roles(),
        "roles 应为引擎结果的字典序（与 token roles claim 同一转换点）");
  }

  @Test
  @DisplayName("get：用户零权限码 → roles 为空列表（非 null）；isAdmin 按引擎结果透传")
  void get_zeroCodes_rolesEmptyList_isAdminFilled() {
    IamUser user = user("10", "admin", "active");
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    when(userTeamRepo.findMembersOfUsers(eq("t"), anyCollection())).thenReturn(List.of());
    stubDirectoryAcl(Set.of("10"), Map.of("10", Set.of()));

    var result = service.get("10");

    assertEquals(List.of(), result.roles(), "零权限 → 空列表（与 token roles claim 的空集语义一致）");
    assertEquals(Boolean.TRUE, result.isAdmin(), "详情路径同样填 isAdmin");
  }

  @Test
  @DisplayName("get 未找到 → throw IAM-1001")
  void get_notFound_throws1001() {
    when(userRepo.findById("99")).thenReturn(Optional.empty());
    NotFoundException ex = assertThrows(NotFoundException.class, () -> service.get("99"));
    assertEquals(IamErrorCode.USER_NOT_FOUND.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("updateStatus 正常：同步 iam_user.status + iam_account.status")
  void updateStatus_normal_syncsAccount() {
    IamUser user = user("10", "u1", "active");
    IamAccount account = new IamAccount();
    account.setId("20");
    account.setStatus(AccountStatus.ACTIVE);
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    when(accountRepo.findByTenantIdAndUserId(user.getTenantId(), "10"))
        .thenReturn(List.of(account));

    service.updateStatus("10", UserStatus.INACTIVE);

    assertEquals(UserStatus.INACTIVE, user.getStatus());
    assertEquals(AccountStatus.INACTIVE, account.getStatus(), "iam_account.status 应同步");
    verify(userRepo).save(user);
    verify(accountRepo).save(account);
  }

  @Test
  @DisplayName("resetPassword 正常：bcrypt 临时密码入库 + 明文返回")
  void resetPassword_normal() {
    IamUser user = user("10", "u1", "active");
    IamAccount account = new IamAccount();
    account.setId("20");
    account.setStatus(AccountStatus.ACTIVE);
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    when(accountRepo.findByTenantIdAndUserId(user.getTenantId(), "10"))
        .thenReturn(List.of(account));

    var result = service.resetPassword("10");

    assertNotNull(result.tempPassword(), "应返回临时密码");
    assertEquals(12, result.tempPassword().length(), "临时密码 12 位");

    org.mockito.ArgumentCaptor<IamAccount> accountCaptor =
        org.mockito.ArgumentCaptor.forClass(IamAccount.class);
    verify(accountRepo).save(accountCaptor.capture());
    IamAccount saved = accountCaptor.getValue();
    assertTrue(
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
            .matches(result.tempPassword(), saved.getPasswordHash()),
        "password_hash 应是返回明文临时密码的 bcrypt 摘要");
    assertEquals(AccountStatus.ACTIVE, saved.getStatus());
  }

  @Test
  @DisplayName("resetPassword 停用用户 → throw IAM-1020 RESET_NOT_ALLOWED")
  void resetPassword_inactiveUser_throws1020() {
    IamUser user = user("10", "u1", "inactive");
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    ForbiddenException ex =
        assertThrows(ForbiddenException.class, () -> service.resetPassword("10"));
    assertEquals(IamErrorCode.RESET_NOT_ALLOWED.code(), ex.getErrorCode().code());
  }

  private static IamUser user(String id, String username, String statusStr) {
    IamUser u = new IamUser();
    u.setId(id);
    u.setUsername(username);
    u.setStatus("active".equals(statusStr) ? UserStatus.ACTIVE : UserStatus.INACTIVE);
    u.setPrimaryEmail(username + "@example.com");
    u.setTenantId("t");
    u.setOwnerTeamId("55");
    return u;
  }

  private static IamUserTeam membershipOf(String userId, String teamId) {
    IamUserTeam membership = new IamUserTeam();
    IamUser owner = new IamUser();
    owner.setId(userId);
    membership.setUser(owner);
    IamTeam team = new IamTeam();
    team.setId(teamId);
    membership.setTeam(team);
    return membership;
  }

  private void stubDirectoryAcl(
      Set<String> superUserIds, Map<String, Set<PermissionCode>> codesByUserId) {
    when(aclResolveBatchService.findDirectoryAcl(any()))
        .thenReturn(new AclResolveBatchService.DirectoryAcl(superUserIds, codesByUserId));
  }

  private static IamAclEntry aclEntry(
      SubjectType subjectType, String subjectId, ResourceType resourceType, String resourceId) {
    IamAclEntry e = new IamAclEntry();
    e.setScopeResourceType("NONE");
    e.setScopeResourceId("0");
    e.setResourceType(resourceType);
    e.setResourceId(resourceId);
    e.setSubjectType(subjectType);
    e.setSubjectId(subjectId);
    return e;
  }

  @Test
  @DisplayName("list：分页搜索透传并映射为 DTO（roles 批量填实）")
  void list_mapsPage() {
    when(userTeamRepo.findMembersOfUsers(eq("t"), anyCollection())).thenReturn(List.of());
    when(userRepo.search(any(), any(), any(), any()))
        .thenReturn(new PageImpl<>(List.of(user("10", "u1", "active"))));
    stubDirectoryAcl(Set.of(), Map.of("10", Set.of(PermissionCode.IAM_USER_VIEW)));

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertEquals(1, page.getContent().size());
    assertEquals("u1", page.getContent().get(0).username());
    assertEquals(List.of("IAM_USER_VIEW"), page.getContent().get(0).roles(), "roles 应为该用户有效权限码");
  }

  @Test
  @DisplayName("list：整页恰一次成员关系批量查询 + 一次引擎调用（装配层无逐用户查询）")
  void list_fillsRolesBatchOnce() {
    when(userTeamRepo.findMembersOfUsers(eq("t"), anyCollection()))
        .thenReturn(List.of(membershipOf("10", "55"), membershipOf("11", "66")));
    when(userRepo.search(any(), any(), any(), any()))
        .thenReturn(
            new PageImpl<>(List.of(user("10", "u1", "active"), user("11", "u2", "active"))));
    stubDirectoryAcl(Set.of(), Map.of("10", Set.of(PermissionCode.IAM_USER_VIEW), "11", Set.of()));

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertEquals(List.of("IAM_USER_VIEW"), page.getContent().get(0).roles(), "u1 roles 按引擎结果填实");
    assertEquals(List.of(), page.getContent().get(1).roles(), "u2 零权限 → 空列表");

    verify(userTeamRepo, times(1)).findMembersOfUsers(eq("t"), anyCollection());
    verify(aclResolveBatchService, times(1)).findDirectoryAcl(any());
    verifyNoMoreInteractions(aclResolveBatchService);
  }

  @Test
  @DisplayName("list：空页 → 不查成员关系、不调引擎（短路）")
  void list_emptyPage_noAclQuery() {
    when(userRepo.search(any(), any(), any(), any())).thenReturn(new PageImpl<>(List.of()));

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertTrue(page.getContent().isEmpty());
    verifyNoInteractions(aclResolveBatchService);
    verify(userTeamRepo, never()).findMembersOfUsers(any(), anyCollection());
  }

  @Test
  @DisplayName("list：引擎入参逐用户装配——teamIds 来自成员关系、主团队取用户行 owner_team_id（captor 断言入参）")
  void list_buildsEngineSubjectsFromMembershipsAndOwnerTeam() {
    when(userTeamRepo.findMembersOfUsers(eq("t"), anyCollection()))
        .thenReturn(List.of(membershipOf("10", "55"), membershipOf("10", "66")));
    IamUser u1 = user("10", "u1", "active");
    u1.setOwnerTeamId("55");
    when(userRepo.search(any(), any(), any(), any())).thenReturn(new PageImpl<>(List.of(u1)));
    stubDirectoryAcl(Set.of(), Map.of("10", Set.of()));

    service.list(null, null, PageRequest.of(0, 20));

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Map<String, AclResolveBatchService.DirectorySubject>> captor =
        ArgumentCaptor.forClass(Map.class);
    verify(aclResolveBatchService).findDirectoryAcl(captor.capture());
    var subject = captor.getValue().get("10");
    assertEquals(
        Set.of("55", "66"), subject.teamIds(), "teamIds 应由 findMembersOfUsers 的成员关系装配（两条绑定都进集合）");
    assertEquals("55", subject.primaryTeamId(), "主团队取用户行 owner_team_id");

    @SuppressWarnings("unchecked")
    ArgumentCaptor<java.util.Collection<String>> idsCaptor =
        ArgumentCaptor.forClass(java.util.Collection.class);
    verify(userTeamRepo).findMembersOfUsers(eq("t"), idsCaptor.capture());
    assertEquals(Set.of("10"), Set.copyOf(idsCaptor.getValue()), "成员关系按本批用户 id 一把查");
  }

  @Test
  @DisplayName("get：复用批量装配出口（单元素批）——与列表读法同一轮取数、同一份判定")
  void get_reusesBatchAssembly() {
    IamUser user = user("10", "u1", "active");
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    when(userTeamRepo.findMembersOfUsers(eq("t"), anyCollection()))
        .thenReturn(List.of(membershipOf("10", "55")));
    stubDirectoryAcl(Set.of(), Map.of("10", Set.of()));

    service.get("10");

    verify(userTeamRepo, times(1)).findMembersOfUsers(eq("t"), anyCollection());
    verify(aclResolveBatchService, times(1)).findDirectoryAcl(any());
    verifyNoMoreInteractions(aclResolveBatchService);

    verify(tenantContext, never()).setCurrentTenantCode(any());
  }

  @Test
  @DisplayName("findAllByTenant：装配期间以目标租户建立上下文，用完还原（显式租户面）")
  void findAllByTenant_runsAssemblyUnderTargetTenant() {
    IamUser reminditUser = user("20", "ru", "active");
    reminditUser.setTenantId("remindit");
    when(userRepo.findByTenantId("remindit")).thenReturn(List.of(reminditUser));
    when(userTeamRepo.findMembersOfUsers(eq("remindit"), anyCollection())).thenReturn(List.of());
    stubDirectoryAcl(Set.of(), Map.of("20", Set.of()));

    when(tenantContext.getCurrentTenantCode()).thenReturn("t");

    service.findAllByTenant("remindit");

    org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(tenantContext, userTeamRepo);
    inOrder.verify(tenantContext).setCurrentTenantCode("remindit");
    inOrder.verify(userTeamRepo).findMembersOfUsers(eq("remindit"), anyCollection());
    inOrder.verify(tenantContext).setCurrentTenantCode("t");
    verify(tenantContext, times(2)).setCurrentTenantCode(any());
  }

  @Test
  @DisplayName("findAllByTenant：调用方无租户上下文（平台面）→ 窗口后清除（restore 的 null 分支）")
  void findAllByTenant_clearsContextWhenCallerHadNone() {
    IamUser reminditUser = user("20", "ru", "active");
    reminditUser.setTenantId("remindit");
    when(userRepo.findByTenantId("remindit")).thenReturn(List.of(reminditUser));
    when(userTeamRepo.findMembersOfUsers(eq("remindit"), anyCollection())).thenReturn(List.of());
    stubDirectoryAcl(Set.of(), Map.of("20", Set.of()));

    when(tenantContext.getCurrentTenantCode())
        .thenThrow(
            new com.wxcount.framework.tenant.TenantContextNotSetException(
                "tenant context not set (simulated platform-scope caller)"));

    service.findAllByTenant("remindit");

    inOrderVerifySetThenClear();
  }

  private void inOrderVerifySetThenClear() {
    org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(tenantContext, userTeamRepo);
    inOrder.verify(tenantContext).setCurrentTenantCode("remindit");
    inOrder.verify(userTeamRepo).findMembersOfUsers(eq("remindit"), anyCollection());
    inOrder.verify(tenantContext).clear();
    verify(tenantContext, never()).setCurrentTenantCode(eq("t"));
  }

  @Test
  @DisplayName("softDelete 正常：置 deletedAt + 级联软删双重身份 ACL + 失效缓存 + TAKEOVER 触发")
  void softDelete_normal_cascadesAndTriggers() {
    IamUser u = user("10", "u1", "active");
    when(userRepo.findById("10")).thenReturn(Optional.of(u));

    when(aclEntryRepo.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.USER, "10"))
        .thenReturn(List.of(aclEntry(SubjectType.USER, "10", ResourceType.KB_CATEGORY, "7")));
    when(aclEntryRepo.findByTenantIdAndResourceTypeAndResourceId("t", ResourceType.IAM_USER, "10"))
        .thenReturn(List.of(aclEntry(SubjectType.TEAM, "5", ResourceType.KB_CATEGORY, "8")));
    IamUserTeam member = new IamUserTeam();
    IamUser memberUser = user("11", "u11", "active");
    member.setUser(memberUser);
    when(userTeamRepo.findByTenantIdAndTeamId("t", "5")).thenReturn(List.of(member));
    when(aclEntryRepo.softDeleteBySubject(any(), any(), any(), any())).thenReturn(2);
    when(aclEntryRepo.softDeleteByResource(any(), any(), any(), any())).thenReturn(1);

    service.softDeleteByUserId("10");

    assertNotNull(u.getDeletedAt(), "deleted_at 置位");
    verify(userRepo).save(u);

    verify(aclEntryRepo).softDeleteBySubject(eq("t"), eq(SubjectType.USER), eq("10"), any());
    verify(aclEntryRepo).softDeleteByResource(eq("t"), eq(ResourceType.IAM_USER), eq("10"), any());

    @SuppressWarnings("unchecked")
    ArgumentCaptor<java.util.Set<String>> usersCaptor =
        ArgumentCaptor.forClass(java.util.Set.class);
    verify(aclCacheService).invalidateOnDelete(any(), usersCaptor.capture());
    assertTrue(usersCaptor.getValue().contains("10"));
    assertTrue(usersCaptor.getValue().contains("11"));
    verify(personalSpaceTakeoverTrigger)
        .triggerAfterCommit(
            "10", com.wxcount.iam.sdk.dto.kb.KbPersonalSpaceTakeoverInput.Direction.TAKEOVER);
  }

  @Test
  @DisplayName("softDelete builtin 用户 → ForbiddenException（USER_IS_BUILTIN），零副作用")
  void softDelete_builtinUser_throws() {
    IamUser u = user("1", "builtin", "active");
    u.setIsBuiltin(true);
    when(userRepo.findById("1")).thenReturn(Optional.of(u));

    ForbiddenException ex =
        assertThrows(ForbiddenException.class, () -> service.softDeleteByUserId("1"));
    assertEquals(IamErrorCode.USER_IS_BUILTIN.code(), ex.getErrorCode().code());

    verify(userRepo).findById("1");
    verifyNoMoreInteractions(userRepo);
    verifyNoInteractions(personalSpaceTakeoverTrigger);
  }

  @Test
  @DisplayName("restore 真实恢复（restored>0）→ RETURN 触发；未软删（restored=0）不触发")
  void restore_triggersReturnOnlyWhenRestored() {
    when(userRepo.findIncludingDeletedById("10"))
        .thenReturn(Optional.of(user("10", "u1", "active")));
    doAnswer(inv -> 1).when(userRepo).restoreById("10");
    service.restoreByUserId("10");
    verify(personalSpaceTakeoverTrigger)
        .triggerAfterCommit(
            "10", com.wxcount.iam.sdk.dto.kb.KbPersonalSpaceTakeoverInput.Direction.RETURN);

    when(userRepo.findIncludingDeletedById("11"))
        .thenReturn(Optional.of(user("11", "u11", "active")));
    doAnswer(inv -> 0).when(userRepo).restoreById("11");
    service.restoreByUserId("11");
    verify(personalSpaceTakeoverTrigger, never())
        .triggerAfterCommit(
            "11", com.wxcount.iam.sdk.dto.kb.KbPersonalSpaceTakeoverInput.Direction.RETURN);
  }

  @Test
  @DisplayName("restore 用户不存在 → IAM-1001")
  void restore_notFound_throws1001() {
    when(userRepo.findIncludingDeletedById("99")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> service.restoreByUserId("99"));
    assertEquals(IamErrorCode.USER_NOT_FOUND.code(), ex.getErrorCode().code());
  }
}
