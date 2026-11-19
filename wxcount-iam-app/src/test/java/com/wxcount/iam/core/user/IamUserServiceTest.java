/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.core.repository.IamAccountRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.dto.iam.user.RegisterRequest;
import com.wxcount.iam.sdk.enums.AccountType;
import com.wxcount.iam.sdk.enums.UserStatus;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class IamUserServiceTest {

  private IamUserRepository userRepo;
  private IamAccountRepository accountRepo;
  private IamTeamRepository teamRepo;
  private IamUserTeamRepository userTeamRepo;
  private com.wxcount.framework.tenant.TenantContext tenantContext;
  private IamUserService service;

  @BeforeEach
  void setUp() {
    userRepo = mock(IamUserRepository.class);
    accountRepo = mock(IamAccountRepository.class);
    teamRepo = mock(IamTeamRepository.class);
    userTeamRepo = mock(IamUserTeamRepository.class);
    tenantContext = mock(TenantContext.class);
    when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service = new IamUserService(userRepo, accountRepo, teamRepo, userTeamRepo, tenantContext);
  }

  @Test
  @DisplayName("register：邮箱已注册 → ConflictException(EMAIL_CONFLICT)，不写库")
  void register_emailConflict_throws409() {
    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier("t", AccountType.EMAIL, "a@b.com"))
        .thenReturn(true);

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () -> service.register(new RegisterRequest("t1", "a@b.com", "pw", "alice")));

    assertEquals(IamErrorCode.EMAIL_CONFLICT, ex.getErrorCode());

    verify(accountRepo)
        .existsByTenantIdAndAccountTypeAndIdentifier("t", AccountType.EMAIL, "a@b.com");
    verifyNoInteractions(userRepo);
    verifyNoMoreInteractions(accountRepo);
  }

  @Test
  @DisplayName("register：username 为空 → 取 email 本地部分（@ 前）；正常写 user+account+主团队绑定")
  void register_blankUsernameFallsBackToEmailLocalPart() {
    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier(
            "t", AccountType.EMAIL, "bob@x.com"))
        .thenReturn(false);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.of(rootTeam()));

    doAnswer(
            inv -> {
              ((IamUser) inv.getArgument(0)).setId("77");
              return inv.getArgument(0);
            })
        .when(userRepo)
        .save(any(IamUser.class));

    var resp = service.register(new RegisterRequest("t1", "bob@x.com", "secret", "  "));

    assertEquals("77", resp.userId());
    assertEquals("bob", resp.username());
    assertEquals("bob@x.com", resp.email());

    assertTrue(resp.roles().isEmpty(), "注册响应 roles 应恒为空（iam_user_role 已删）");

    ArgumentCaptor<IamAccount> acctCaptor = ArgumentCaptor.forClass(IamAccount.class);
    verify(accountRepo).save(acctCaptor.capture());
    assertNotNull(acctCaptor.getValue().getPasswordHash());
    assertTrue(acctCaptor.getValue().getPasswordHash().startsWith("$2a$"));

    ArgumentCaptor<IamUser> userCaptor = ArgumentCaptor.forClass(IamUser.class);
    verify(userRepo).save(userCaptor.capture());
    assertEquals("1", userCaptor.getValue().getOwnerTeamId(), "owner_team_id 应=根团队 id");
    ArgumentCaptor<com.wxcount.iam.core.entity.IamUserTeam> utCaptor =
        ArgumentCaptor.forClass(com.wxcount.iam.core.entity.IamUserTeam.class);
    verify(userTeamRepo).save(utCaptor.capture());
    assertEquals("1", utCaptor.getValue().getTeam().getId(), "主团队绑定应指向根团队");
    assertTrue(utCaptor.getValue().getIsPrimary(), "主团队绑定 is_primary 应为 TRUE");
  }

  @Test
  @DisplayName("register：根团队 root 未找到 → SystemException(INTERNAL_ERROR)")
  void register_missingRootTeam_throws500() {
    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier("t", AccountType.EMAIL, "d@e.com"))
        .thenReturn(false);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.empty());

    SystemException ex =
        assertThrows(
            SystemException.class,
            () -> service.register(new RegisterRequest("t1", "d@e.com", "pw", "dana")));

    assertEquals(com.wxcount.common.error.SystemErrorCode.INTERNAL_ERROR, ex.getErrorCode());

    verify(userRepo).existsByTenantIdAndUsername("t", "dana");
    verifyNoMoreInteractions(userRepo);
  }

  @Test
  @DisplayName(
      "register：user save 撞 uk_iam_user_username 并发兜底 → ConflictException(USERNAME_CONFLICT)")
  void register_usernameConflictConcurrent_throws409() {
    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier("t", AccountType.EMAIL, "u@x.com"))
        .thenReturn(false);
    when(userRepo.existsByTenantIdAndUsername("t", "alice")).thenReturn(false);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.of(rootTeam()));
    when(userRepo.save(any(IamUser.class)))
        .thenThrow(
            new org.springframework.dao.DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uk_iam_user_username\""));

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () -> service.register(new RegisterRequest("t1", "u@x.com", "pw", "alice")));

    assertEquals(IamErrorCode.USERNAME_CONFLICT, ex.getErrorCode());

    verify(accountRepo)
        .existsByTenantIdAndAccountTypeAndIdentifier("t", AccountType.EMAIL, "u@x.com");
    verifyNoMoreInteractions(accountRepo);
  }

  @Test
  @DisplayName(
      "register：user save 撞 uk_iam_user_primary_email 并发兜底 → ConflictException(EMAIL_CONFLICT)"
          + "（不误映 USERNAME_CONFLICT）")
  void register_emailConflictOnUserSaveConcurrent_throws409() {

    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier(
            "t", AccountType.EMAIL, "dup@x.com"))
        .thenReturn(false);
    when(userRepo.existsByTenantIdAndUsername("t", "userB")).thenReturn(false);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.of(rootTeam()));
    when(userRepo.save(any(IamUser.class)))
        .thenThrow(
            new org.springframework.dao.DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uk_iam_user_primary_email\""));

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () -> service.register(new RegisterRequest("t1", "dup@x.com", "pw", "userB")));

    assertEquals(IamErrorCode.EMAIL_CONFLICT, ex.getErrorCode());

    verify(accountRepo)
        .existsByTenantIdAndAccountTypeAndIdentifier("t", AccountType.EMAIL, "dup@x.com");
    verifyNoMoreInteractions(accountRepo);
  }

  @Test
  @DisplayName(
      "register：account save 撞 uk_iam_account_identifier 并发兜底 → ConflictException(EMAIL_CONFLICT)")
  void register_emailConflictOnAccountSaveConcurrent_throws409() {

    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier(
            "t", AccountType.EMAIL, "acc@x.com"))
        .thenReturn(false);
    when(userRepo.existsByTenantIdAndUsername("t", "carol")).thenReturn(false);
    when(teamRepo.findByTenantIdAndCode("t", IamTeamChainApi.ROOT_TEAM_CODE))
        .thenReturn(Optional.of(rootTeam()));
    doAnswer(
            inv -> {
              ((IamUser) inv.getArgument(0)).setId("88");
              return inv.getArgument(0);
            })
        .when(userRepo)
        .save(any(IamUser.class));
    when(accountRepo.save(any(IamAccount.class)))
        .thenThrow(
            new org.springframework.dao.DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uk_iam_account_identifier\""));

    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () -> service.register(new RegisterRequest("t1", "acc@x.com", "pw", "carol")));

    assertEquals(IamErrorCode.EMAIL_CONFLICT, ex.getErrorCode());
  }

  @Test
  @DisplayName("getUserInfo：用户不存在 → NotFoundException(USER_NOT_FOUND)")
  void getUserInfo_notFound_throws404() {
    when(userRepo.findById("404")).thenReturn(Optional.empty());
    NotFoundException ex = assertThrows(NotFoundException.class, () -> service.getUserInfo("404"));
    assertEquals(IamErrorCode.USER_NOT_FOUND, ex.getErrorCode());
  }

  @Test
  @DisplayName("getUserInfo：正常返回档案（roles 恒空——iam_user_role 已删）")
  void getUserInfo_normal() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setTenantId("t");
    user.setUsername("alice");
    user.setDisplayName("Alice");
    user.setPrimaryEmail("alice@x.com");
    user.setStatus(UserStatus.ACTIVE);
    when(userRepo.findById("1")).thenReturn(Optional.of(user));

    var resp = service.getUserInfo("1");

    assertEquals("1", resp.userId());
    assertEquals("alice", resp.username());
    assertEquals("alice@x.com", resp.primaryEmail());
    assertEquals(UserStatus.ACTIVE, resp.status());
    assertTrue(resp.roles().isEmpty(), "getUserInfo roles 应恒为空（iam_user_role 已删）");
  }

  @Test
  @DisplayName("newUserContext：返回 tenantCode+userId 上下文（M1 P6 起不带 account）")
  void newUserContext_returnsContextFields() {
    IamUserContext ctx = service.newUserContext("5", "tenant-a");

    assertEquals("tenant-a", ctx.getTenantCode());

    assertEquals("5", ctx.getUserId());

    verifyNoInteractions(accountRepo);
  }

  private static IamTeam rootTeam() {
    IamTeam team = new IamTeam();
    team.setId("1");
    team.setCode(IamTeamChainApi.ROOT_TEAM_CODE);
    return team;
  }
}
