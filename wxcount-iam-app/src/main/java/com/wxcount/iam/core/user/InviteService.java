/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.core.entity.IamInvitation;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAccountRepository;
import com.wxcount.iam.core.repository.IamInvitationRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.dto.iam.user.InviteAcceptRequest;
import com.wxcount.iam.sdk.dto.iam.user.RegisterResponse;
import com.wxcount.iam.sdk.enums.AccountStatus;
import com.wxcount.iam.sdk.enums.AccountType;
import com.wxcount.iam.sdk.enums.MfaType;
import com.wxcount.iam.sdk.enums.UserStatus;
import com.wxcount.iam.sdk.error.IamErrorCode;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class InviteService {

  private final IamInvitationRepository invitationRepo;
  private final IamUserRepository userRepo;
  private final IamAccountRepository accountRepo;
  private final IamTeamRepository teamRepo;
  private final IamUserTeamRepository userTeamRepo;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
  private final Duration tokenTtl;

  public InviteService(
      IamInvitationRepository invitationRepo,
      IamUserRepository userRepo,
      IamAccountRepository accountRepo,
      IamTeamRepository teamRepo,
      IamUserTeamRepository userTeamRepo,
      com.wxcount.framework.tenant.TenantContext tenantContext,
      @Value("${wxcount.iam.invite.token-ttl:7d}") String tokenTtl) {
    this.invitationRepo = invitationRepo;
    this.userRepo = userRepo;
    this.accountRepo = accountRepo;
    this.teamRepo = teamRepo;
    this.userTeamRepo = userTeamRepo;
    this.tenantContext = tenantContext;
    this.tokenTtl = parseDuration(tokenTtl);
  }

  public String invite(String email, String teamId, String inviterId) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("invite.create email={} teamId={}", email, teamId);
    }

    List<IamInvitation> active =
        invitationRepo.findActiveByEmail(
            tenantContext.getCurrentTenantCode(), email, OffsetDateTime.now());
    if (!active.isEmpty()) {
      throw new ConflictException(IamErrorCode.INVITE_EMAIL_CONFLICT, new Object[] {email});
    }
    IamTeam team =
        teamRepo
            .findById(teamId)
            .filter(t -> tenantContext.getCurrentTenantCode().equals(t.getTenantId()))
            .orElseThrow(
                () -> new NotFoundException(TeamErrorCode.NOT_FOUND, "team not found: " + teamId));

    IamUser inviter = inviterId == null ? null : userRepo.findById(inviterId).orElse(null);
    String token = UUID.randomUUID().toString().replace("-", "");
    IamInvitation inv = new IamInvitation();
    inv.setTenantId(tenantContext.getCurrentTenantCode());
    inv.setTokenHash(sha256Hex(token));
    inv.setEmail(email);
    inv.setTeam(team);
    inv.setExpiresAt(OffsetDateTime.now().plus(tokenTtl));
    inv.setInviter(inviter);
    invitationRepo.save(inv);

    log.info(
        "Invite generated: email={} token={}... (dev console print, v2 to integrate SMTP)",
        email,
        token.substring(0, Math.min(8, token.length())));
    return token;
  }

  @SuppressWarnings("PMD.CyclomaticComplexity")
  public RegisterResponse accept(InviteAcceptRequest request) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("invite.accept token={}", request.token());
    }

    if (request.tenantCode() == null || request.tenantCode().isBlank()) {
      throw new BadRequestException(IamErrorCode.TENANT_CODE_MISMATCH);
    }
    String tokenHash = sha256Hex(request.token());

    String tenantId = tenantContext.getCurrentTenantCode();
    IamInvitation inv =
        invitationRepo
            .findByTenantIdAndTokenHash(tenantId, tokenHash)
            .orElseThrow(
                () ->
                    new UnauthorizedException(
                        IamErrorCode.INVITE_TOKEN_INVALID, "invite token invalid"));
    OffsetDateTime now = OffsetDateTime.now();
    if (inv.getAcceptedAt() != null) {
      throw new UnauthorizedException(
          IamErrorCode.INVITE_TOKEN_INVALID, "invite token already used");
    }
    if (inv.getExpiresAt().isBefore(now)) {
      throw new UnauthorizedException(IamErrorCode.INVITE_TOKEN_INVALID, "invite token expired");
    }
    String email = inv.getEmail();
    if (accountRepo.existsByTenantIdAndAccountTypeAndIdentifier(
        tenantId, AccountType.EMAIL, email)) {
      throw new ConflictException(IamErrorCode.EMAIL_CONFLICT, new Object[] {email});
    }

    String username =
        request.username() != null && !request.username().isBlank()
            ? request.username()
            : email.substring(0, email.indexOf('@'));
    IamUser user = new IamUser();
    user.setTenantId(tenantId);
    user.setUsername(username);
    user.setDisplayName(username);
    user.setPrimaryEmail(email);
    user.setStatus(UserStatus.ACTIVE);
    user.setOwnerTeamId(inv.getTeam().getId());
    userRepo.save(user);

    IamAccount account = new IamAccount();
    account.setTenantId(tenantId);
    account.setUser(user);
    account.setAccountType(AccountType.EMAIL);
    account.setIdentifier(email);
    account.setPasswordHash(passwordEncoder.encode(request.password()));
    account.setMfaType(MfaType.NONE);
    account.setStatus(AccountStatus.ACTIVE);
    accountRepo.save(account);

    IamUserTeam ut = new IamUserTeam();
    ut.setTenantId(tenantId);
    ut.setUser(user);
    ut.setTeam(inv.getTeam());
    ut.setIsPrimary(true);
    ut.setJoinedAt(now);
    userTeamRepo.save(ut);

    inv.setAcceptedAt(now);
    invitationRepo.save(inv);
    log.info(
        "invite.accepted userId={} email={} ownerTeamId={} (primary team=inviting team)",
        user.getId(),
        email,
        inv.getTeam().getId());
    return new RegisterResponse(user.getId(), null, username, email, List.of());
  }

  private static String sha256Hex(String input) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new SystemException(SystemErrorCode.INTERNAL_ERROR, e);
    }
  }

  private static Duration parseDuration(String spec) {
    if (spec == null || spec.isBlank()) {
      return Duration.ofDays(7);
    }
    char unit = spec.charAt(spec.length() - 1);
    long value = Long.parseLong(spec.substring(0, spec.length() - 1));
    return switch (unit) {
      case 'd' -> Duration.ofDays(value);
      case 'h' -> Duration.ofHours(value);
      case 'm' -> Duration.ofMinutes(value);
      default -> Duration.ofDays(7);
    };
  }
}
