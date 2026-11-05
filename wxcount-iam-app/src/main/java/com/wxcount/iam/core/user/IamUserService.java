/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.core.repository.IamAccountRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.dto.iam.user.RegisterRequest;
import com.wxcount.iam.sdk.dto.iam.user.RegisterResponse;
import com.wxcount.iam.sdk.dto.iam.user.UserInfoResponse;
import com.wxcount.iam.sdk.enums.AccountStatus;
import com.wxcount.iam.sdk.enums.AccountType;
import com.wxcount.iam.sdk.enums.MfaType;
import com.wxcount.iam.sdk.enums.UserStatus;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class IamUserService {

  private static final String ROOT_TEAM_CODE = IamTeamChainApi.ROOT_TEAM_CODE;

  private final IamUserRepository userRepo;
  private final IamAccountRepository accountRepo;
  private final IamTeamRepository teamRepo;
  private final IamUserTeamRepository userTeamRepo;
  private final TenantContext tenantContext;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public IamUserService(
      IamUserRepository userRepo,
      IamAccountRepository accountRepo,
      IamTeamRepository teamRepo,
      IamUserTeamRepository userTeamRepo,
      TenantContext tenantContext) {
    this.userRepo = userRepo;
    this.accountRepo = accountRepo;
    this.teamRepo = teamRepo;
    this.userTeamRepo = userTeamRepo;
    this.tenantContext = tenantContext;
  }

  public RegisterResponse register(RegisterRequest request) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("user.register email={}", request.email());
    }
    String email = request.email();
    String tenantId = tenantContext.getCurrentTenantCode();

    if (accountRepo.existsByTenantIdAndAccountTypeAndIdentifier(
        tenantId, AccountType.EMAIL, email)) {
      throw new ConflictException(IamErrorCode.EMAIL_CONFLICT, new Object[] {email});
    }

    String username =
        request.username() != null && !request.username().isBlank()
            ? request.username()
            : email.substring(0, email.indexOf('@'));

    if (userRepo.existsByTenantIdAndUsername(tenantId, username)) {
      throw new ConflictException(IamErrorCode.USERNAME_CONFLICT, new Object[] {username});
    }

    IamTeam rootTeam =
        teamRepo
            .findByTenantIdAndCode(tenantId, ROOT_TEAM_CODE)
            .orElseThrow(
                () ->
                    new SystemException(
                        SystemErrorCode.INTERNAL_ERROR,
                        "root team " + ROOT_TEAM_CODE + " not found (built-in seed issue)"));
    IamUser user = new IamUser();
    user.setTenantId(tenantId);
    user.setUsername(username);
    user.setDisplayName(username);
    user.setPrimaryEmail(email);
    user.setStatus(UserStatus.ACTIVE);
    user.setOwnerTeamId(rootTeam.getId());
    try {
      userRepo.save(user);
    } catch (DataIntegrityViolationException e) {

      if (isConstraintViolation(e, "uk_iam_user_primary_email")) {
        throw new ConflictException(
            IamErrorCode.EMAIL_CONFLICT, "email already registered: " + email, e);
      }
      throw new ConflictException(
          IamErrorCode.USERNAME_CONFLICT, "username already exists: " + username, e);
    }

    IamAccount account = new IamAccount();
    account.setTenantId(tenantId);
    account.setUser(user);
    account.setAccountType(AccountType.EMAIL);
    account.setIdentifier(email);
    account.setPasswordHash(passwordEncoder.encode(request.password()));
    account.setMfaType(MfaType.NONE);
    account.setStatus(AccountStatus.ACTIVE);
    try {
      accountRepo.save(account);
    } catch (DataIntegrityViolationException e) {

      throw new ConflictException(
          IamErrorCode.EMAIL_CONFLICT, "email already registered: " + email, e);
    }

    IamUserTeam primaryBinding = new IamUserTeam();
    primaryBinding.setTenantId(tenantId);
    primaryBinding.setUser(user);
    primaryBinding.setTeam(rootTeam);
    primaryBinding.setIsPrimary(true);
    primaryBinding.setJoinedAt(OffsetDateTime.now());
    userTeamRepo.save(primaryBinding);
    log.info(
        "user.registered userId={} email={} ownerTeamId={} (primary team=root team)",
        user.getId(),
        email,
        rootTeam.getId());

    return new RegisterResponse(user.getId(), request.tenantCode(), username, email, List.of());
  }

  private static boolean isConstraintViolation(
      DataIntegrityViolationException e, String constraintName) {
    String message = e.getMessage();
    return message != null && message.contains(constraintName);
  }

  public UserInfoResponse getUserInfo(String userId) {

    IamUser user =
        userRepo
            .findById(userId)
            .filter(u -> tenantContext.getCurrentTenantCode().equals(u.getTenantId()))
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.USER_NOT_FOUND, "user not found: " + userId));
    return new UserInfoResponse(
        user.getId(),
        user.getUsername(),
        user.getDisplayName(),
        user.getAvatarUrl(),
        user.getPrimaryEmail(),
        user.getStatus(),
        user.getOwnerTeamId(),
        List.of());
  }

  public IamUserContext newUserContext(String userId, String tenantCode) {
    return new IamUserContext(tenantCode, userId);
  }
}
