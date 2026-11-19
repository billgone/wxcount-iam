/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.framework.tenant.TenantContext;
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
  @DisplayName("get 正常：返回含 teams 摘要的 DTO（roles 恒空——iam_user_role 已删）")
  void get_normal() {
    IamUser user = user("10", "u1", "active");
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    when(userTeamRepo.findByTenantIdAndUserId("t", "10")).thenReturn(List.of());
    when(aclResolveBatchService.findSuperUserIds(any())).thenReturn(Set.of());

    var result = service.get("10");
    assertEquals("10", result.id());
    assertEquals("u1", result.username());
    assertEquals(0, result.roles().size(), "roles 应恒为空（iam_user_role 已删）");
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
    return u;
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
  @DisplayName("list：分页搜索透传并映射为 DTO")
  void list_mapsPage() {
    when(userTeamRepo.findByTenantIdAndUserId(any(), any())).thenReturn(List.of());
    when(userRepo.search(any(), any(), any(), any()))
        .thenReturn(new PageImpl<>(List.of(user("10", "u1", "active"))));
    when(aclResolveBatchService.findSuperUserIds(any())).thenReturn(Set.of());

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertEquals(1, page.getContent().size());
    assertEquals("u1", page.getContent().get(0).username());
  }

  @Test
  @DisplayName("list：本页含 is_super 用户 → 该行 isAdmin=true")
  void list_isAdminTrueForSuperUser() {
    when(userTeamRepo.findByTenantIdAndUserId(any(), any())).thenReturn(List.of());
    when(userRepo.search(any(), any(), any(), any()))
        .thenReturn(
            new PageImpl<>(
                List.of(user("10", "admin", "active"), user("11", "regular", "active"))));
    when(aclResolveBatchService.findSuperUserIds(any())).thenReturn(Set.of("10"));

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertEquals(Boolean.TRUE, page.getContent().get(0).isAdmin(), "持 is_super 的用户行 isAdmin=true");
    assertEquals(Boolean.FALSE, page.getContent().get(1).isAdmin(), "普通用户行 isAdmin=false");
  }

  @Test
  @DisplayName("list：本页无 is_super 用户 → 全部 isAdmin=false")
  void list_isAdminFalseForRegularUsers() {
    when(userTeamRepo.findByTenantIdAndUserId(any(), any())).thenReturn(List.of());
    when(userRepo.search(any(), any(), any(), any()))
        .thenReturn(new PageImpl<>(List.of(user("11", "regular", "active"))));
    when(aclResolveBatchService.findSuperUserIds(any())).thenReturn(Set.of());

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertEquals(Boolean.FALSE, page.getContent().get(0).isAdmin());
  }

  @Test
  @DisplayName("list：TEAM 传递的 is_super（用户所属 team 持 grant）→ isAdmin=true")
  void list_isAdminTrueViaTeamMediatedGrant() {
    when(userTeamRepo.findByTenantIdAndUserId(any(), any())).thenReturn(List.of());
    when(userRepo.search(any(), any(), any(), any()))
        .thenReturn(new PageImpl<>(List.of(user("11", "team-admin", "active"))));

    when(aclResolveBatchService.findSuperUserIds(any())).thenReturn(Set.of("11"));

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertEquals(Boolean.TRUE, page.getContent().get(0).isAdmin());
  }

  @Test
  @DisplayName("list：传给 acl 的 teamIds 来自 userTeamRepo（已在查的成员关系，零额外查询）")
  void list_passesTeamIdsFromUserTeamRepo() {
    IamUserTeam membership = new IamUserTeam();
    IamTeam team = new IamTeam();
    team.setId("55");
    membership.setTeam(team);
    when(userTeamRepo.findByTenantIdAndUserId("t", "10")).thenReturn(List.of(membership));
    when(userRepo.search(any(), any(), any(), any()))
        .thenReturn(new PageImpl<>(List.of(user("10", "u1", "active"))));
    when(aclResolveBatchService.findSuperUserIds(any())).thenReturn(Set.of());

    service.list(null, null, PageRequest.of(0, 20));

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Map<String, Set<String>>> captor = ArgumentCaptor.forClass(Map.class);
    verify(aclResolveBatchService).findSuperUserIds(captor.capture());
    assertEquals(Set.of("55"), captor.getValue().get("10"), "teamIds 应由 userTeamRepo 成员关系装配");

    verify(userTeamRepo, times(1)).findByTenantIdAndUserId("t", "10");
  }

  @Test
  @DisplayName("list：空页 → 不调 acl 批量判定（短路）")
  void list_emptyPage_noAclQuery() {
    when(userRepo.search(any(), any(), any(), any())).thenReturn(new PageImpl<>(List.of()));

    var page = service.list(null, null, PageRequest.of(0, 20));

    assertTrue(page.getContent().isEmpty());
    verifyNoInteractions(aclResolveBatchService);
  }

  @Test
  @DisplayName("get：单查也填 isAdmin（持 is_super → true）")
  void get_isAdminFilled() {
    IamUser user = user("10", "admin", "active");
    when(userRepo.findById("10")).thenReturn(Optional.of(user));
    when(userTeamRepo.findByTenantIdAndUserId("t", "10")).thenReturn(List.of());
    when(aclResolveBatchService.findSuperUserIds(any())).thenReturn(Set.of("10"));

    var result = service.get("10");

    assertEquals(Boolean.TRUE, result.isAdmin(), "详情路径同样要填 isAdmin");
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
