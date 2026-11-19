/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.core.entity.IamInvitation;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamAccountRepository;
import com.wxcount.iam.core.repository.IamInvitationRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.dto.iam.user.InviteAcceptRequest;
import com.wxcount.iam.sdk.enums.AccountType;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class InviteServiceTest {

  private IamInvitationRepository invitationRepo;
  private IamUserRepository userRepo;
  private IamAccountRepository accountRepo;
  private IamTeamRepository teamRepo;
  private IamUserTeamRepository userTeamRepo;
  private TenantContext tenantContext;
  private InviteService service;

  @BeforeEach
  void setUp() {
    invitationRepo = mock(IamInvitationRepository.class);
    userRepo = mock(IamUserRepository.class);
    accountRepo = mock(IamAccountRepository.class);
    teamRepo = mock(IamTeamRepository.class);
    userTeamRepo = mock(IamUserTeamRepository.class);
    tenantContext = mock(TenantContext.class);
    when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service =
        new InviteService(
            invitationRepo, userRepo, accountRepo, teamRepo, userTeamRepo, tenantContext, "7d");
  }

  @Test
  @DisplayName("invite 正常：生成 token + 存 SHA-256(token) + dev console 打印 + 返回明文 token")
  void invite_normal_generatesAndStoresHash() {
    when(invitationRepo.findActiveByEmail(eq("t"), eq("u@x.com"), any())).thenReturn(List.of());
    when(teamRepo.findById("10")).thenReturn(Optional.of(team("10")));
    when(invitationRepo.save(any(IamInvitation.class)))
        .thenAnswer(
            inv -> {
              IamInvitation i = inv.getArgument(0);
              i.setId("100");
              return i;
            });

    String token = service.invite("u@x.com", "10", null);

    assertNotNull(token, "应返回明文 token");
    assertTrue(token.matches("^[0-9a-f]{32}$"), "token 应是 32 位 hex（UUID 去横线）: " + token);

    verify(invitationRepo)
        .save(
            org.mockito.ArgumentMatchers.argThat(
                i ->
                    i.getTokenHash().matches("^[0-9a-f]{64}$") && !i.getTokenHash().equals(token)));
  }

  @Test
  @DisplayName("invite email 已有未接受邀请 → throw IAM-1021 INVITE_EMAIL_CONFLICT")
  void invite_emailConflict_throws1021() {
    when(invitationRepo.findActiveByEmail(eq("t"), eq("u@x.com"), any()))
        .thenReturn(List.of(invitation("99", "hash", "u@x.com")));
    ConflictException ex =
        assertThrows(ConflictException.class, () -> service.invite("u@x.com", "10", null));
    assertEquals(IamErrorCode.INVITE_EMAIL_CONFLICT.code(), ex.getErrorCode().code());

    verify(invitationRepo).findActiveByEmail(eq("t"), eq("u@x.com"), any());
    verifyNoMoreInteractions(invitationRepo);
  }

  @Test
  @DisplayName("invite team 未找到 → throw TEAM-2001")
  void invite_teamNotFound_throws() {
    when(invitationRepo.findActiveByEmail(eq("t"), eq("u@x.com"), any())).thenReturn(List.of());
    when(teamRepo.findById("99")).thenReturn(Optional.empty());
    assertThrows(NotFoundException.class, () -> service.invite("u@x.com", "99", null));
  }

  @Test
  @DisplayName(
      "accept 正常：SHA-256(token) 比对通过 → 创建 user+account+team + 标记 acceptedAt（13A：不落 iam_user_role；section 14：roles 恒空）")
  void accept_normal_createsUserAndMarksAccepted() {

    when(tenantContext.getCurrentTenantCode()).thenReturn("yuncui");
    String token = "abc123";
    String hash = sha256Hex(token);
    IamInvitation inv = invitation("100", hash, "u@x.com");
    inv.setTeam(team("10"));
    inv.setExpiresAt(OffsetDateTime.now().plusDays(7));
    when(invitationRepo.findByTenantIdAndTokenHash(eq("yuncui"), eq(hash)))
        .thenReturn(Optional.of(inv));
    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier(
            "yuncui", AccountType.EMAIL, "u@x.com"))
        .thenReturn(false);
    when(userRepo.save(any(IamUser.class)))
        .thenAnswer(
            inv2 -> {
              IamUser u = inv2.getArgument(0);
              u.setId("50");
              return u;
            });

    var result = service.accept(new InviteAcceptRequest("yuncui", token, "password123", "u1"));

    assertEquals("50", result.userId());
    assertEquals("u1", result.username());
    assertEquals(List.of(), result.roles());

    assertNotNull(inv.getAcceptedAt(), "acceptedAt 应被设置（一次性）");

    org.mockito.ArgumentCaptor<IamAccount> accountCaptor =
        org.mockito.ArgumentCaptor.forClass(IamAccount.class);
    verify(accountRepo).save(accountCaptor.capture());
    IamAccount savedAccount = accountCaptor.getValue();
    assertEquals("yuncui", savedAccount.getTenantId());
    assertEquals(AccountType.EMAIL, savedAccount.getAccountType());
    assertEquals("u@x.com", savedAccount.getIdentifier());
    assertEquals("50", savedAccount.getUser().getId());
    assertEquals(com.wxcount.iam.sdk.enums.AccountStatus.ACTIVE, savedAccount.getStatus());
    assertTrue(savedAccount.getPasswordHash() != null && !savedAccount.getPasswordHash().isBlank());
    assertTrue(!savedAccount.getPasswordHash().contains("password123"), "密码必须是 bcrypt 摘要，不落明文");

    org.mockito.ArgumentCaptor<com.wxcount.iam.core.entity.IamUserTeam> utCaptor =
        org.mockito.ArgumentCaptor.forClass(com.wxcount.iam.core.entity.IamUserTeam.class);
    verify(userTeamRepo).save(utCaptor.capture());
    assertEquals("50", utCaptor.getValue().getUser().getId());
    assertEquals("10", utCaptor.getValue().getTeam().getId());
    assertEquals(Boolean.TRUE, utCaptor.getValue().getIsPrimary());
  }

  @Test
  @DisplayName("accept token 无效（hash 不匹配）→ throw IAM-1018 INVITE_TOKEN_INVALID")
  void accept_invalidToken_throws1018() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("g");
    when(invitationRepo.findByTenantIdAndTokenHash(eq("g"), any())).thenReturn(Optional.empty());
    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () -> service.accept(new InviteAcceptRequest("g", "bad", "password123", null)));
    assertEquals(IamErrorCode.INVITE_TOKEN_INVALID.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("accept token 已使用（acceptedAt != null）→ throw IAM-1018")
  void accept_alreadyAccepted_throws1018() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("g");
    String hash = sha256Hex("abc");
    IamInvitation inv = invitation("100", hash, "u@x.com");
    inv.setAcceptedAt(OffsetDateTime.now().minusDays(1));
    inv.setExpiresAt(OffsetDateTime.now().plusDays(7));
    when(invitationRepo.findByTenantIdAndTokenHash(eq("g"), eq(hash))).thenReturn(Optional.of(inv));
    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () -> service.accept(new InviteAcceptRequest("g", "abc", "password123", null)));
    assertEquals(IamErrorCode.INVITE_TOKEN_INVALID.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("accept token 已过期 → throw IAM-1018")
  void accept_expired_throws1018() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("g");
    String hash = sha256Hex("abc");
    IamInvitation inv = invitation("100", hash, "u@x.com");
    inv.setExpiresAt(OffsetDateTime.now().minusDays(1));
    when(invitationRepo.findByTenantIdAndTokenHash(eq("g"), eq(hash))).thenReturn(Optional.of(inv));
    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () -> service.accept(new InviteAcceptRequest("g", "abc", "password123", null)));
    assertEquals(IamErrorCode.INVITE_TOKEN_INVALID.code(), ex.getErrorCode().code());
  }

  @Test
  @DisplayName("accept email 已注册 → throw IAM-1009 EMAIL_CONFLICT")
  void accept_emailConflict_throws1009() {
    when(tenantContext.getCurrentTenantCode()).thenReturn("g");
    String hash = sha256Hex("abc");
    IamInvitation inv = invitation("100", hash, "u@x.com");
    inv.setExpiresAt(OffsetDateTime.now().plusDays(7));
    when(invitationRepo.findByTenantIdAndTokenHash(eq("g"), eq(hash))).thenReturn(Optional.of(inv));
    when(accountRepo.existsByTenantIdAndAccountTypeAndIdentifier("g", AccountType.EMAIL, "u@x.com"))
        .thenReturn(true);
    ConflictException ex =
        assertThrows(
            ConflictException.class,
            () -> service.accept(new InviteAcceptRequest("g", "abc", "password123", null)));
    assertEquals(IamErrorCode.EMAIL_CONFLICT.code(), ex.getErrorCode().code());
  }

  private static String sha256Hex(String input) {
    try {
      var md = java.security.MessageDigest.getInstance("SHA-256");
      return java.util.HexFormat.of()
          .formatHex(md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private static IamTeam team(String id) {
    IamTeam t = new IamTeam();
    t.setId(id);
    t.setTenantId("t");
    t.setCode("team" + id);
    t.setName("team");
    return t;
  }

  private static IamInvitation invitation(String id, String hash, String email) {
    IamInvitation i = new IamInvitation();
    i.setId(id);
    i.setTokenHash(hash);
    i.setEmail(email);
    return i;
  }

  @SuppressWarnings("unused")
  private static void assertBcryptMatches(String plain, String hash) {
    assertTrue(new BCryptPasswordEncoder().matches(plain, hash));
  }

  @Test
  @DisplayName("parseDuration: null → 默认 7d")
  void parseDuration_nullDefaults() throws Exception {
    java.lang.reflect.Method m =
        InviteService.class.getDeclaredMethod("parseDuration", String.class);
    m.setAccessible(true);
    assertEquals(java.time.Duration.ofDays(7), m.invoke(null, (Object) null));
  }

  @Test
  @DisplayName("parseDuration: 12h → Duration.ofHours(12)")
  void parseDuration_hours() throws Exception {
    java.lang.reflect.Method m =
        InviteService.class.getDeclaredMethod("parseDuration", String.class);
    m.setAccessible(true);
    assertEquals(java.time.Duration.ofHours(12), m.invoke(null, "12h"));
  }

  @Test
  @DisplayName("parseDuration: 30m → Duration.ofMinutes(30)")
  void parseDuration_minutes() throws Exception {
    java.lang.reflect.Method m =
        InviteService.class.getDeclaredMethod("parseDuration", String.class);
    m.setAccessible(true);
    assertEquals(java.time.Duration.ofMinutes(30), m.invoke(null, "30m"));
  }

  @Test
  @DisplayName("parseDuration: 未知单位 → 默认 7d")
  void parseDuration_unknownUnitDefaults() throws Exception {
    java.lang.reflect.Method m =
        InviteService.class.getDeclaredMethod("parseDuration", String.class);
    m.setAccessible(true);
    assertEquals(java.time.Duration.ofDays(7), m.invoke(null, "7x"));
  }
}
