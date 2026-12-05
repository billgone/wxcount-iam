/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.user;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.framework.tenant.TenantContextNotSetException;
import com.wxcount.iam.core.acl.AclCacheService;
import com.wxcount.iam.core.acl.AclResolveBatchService;
import com.wxcount.iam.core.acl.PermissionCode;
import com.wxcount.iam.core.acl.ResourceType;
import com.wxcount.iam.core.acl.SubjectType;
import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAccountRepository;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.dto.iam.user.ResetPasswordResponse;
import com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse;
import com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse.TeamBrief;
import com.wxcount.iam.sdk.dto.kb.KbPersonalSpaceTakeoverInput;
import com.wxcount.iam.sdk.enums.AccountStatus;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.enums.UserStatus;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class UserDirectoryService {

  private static final SecureRandom RANDOM = new SecureRandom();
  private static final String TEMP_PASSWORD_CHARS =
      "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

  private final IamUserRepository userRepo;
  private final IamAccountRepository accountRepo;
  private final IamUserTeamRepository userTeamRepo;
  private final IamAclEntryRepository aclEntryRepo;
  private final PersonalSpaceTakeoverTrigger personalSpaceTakeoverTrigger;
  private final AclCacheService aclCacheService;
  private final AclResolveBatchService aclResolveBatchService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public UserDirectoryService(
      IamUserRepository userRepo,
      IamAccountRepository accountRepo,
      IamUserTeamRepository userTeamRepo,
      IamAclEntryRepository aclEntryRepo,
      PersonalSpaceTakeoverTrigger personalSpaceTakeoverTrigger,
      AclCacheService aclCacheService,
      AclResolveBatchService aclResolveBatchService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userRepo = userRepo;
    this.accountRepo = accountRepo;
    this.userTeamRepo = userTeamRepo;
    this.aclEntryRepo = aclEntryRepo;
    this.personalSpaceTakeoverTrigger = personalSpaceTakeoverTrigger;
    this.aclCacheService = aclCacheService;
    this.aclResolveBatchService = aclResolveBatchService;
    this.tenantContext = tenantContext;
  }

  public Page<UserDirectoryResponse> list(String keyword, UserStatus status, Pageable pageable) {
    Page<IamUser> page =
        userRepo.search(
            tenantContext.getCurrentTenantCode(),
            keyword,

            status == null ? null : status.wireValue(),
            pageable);
    return new PageImpl<>(
        toResponses(page.getContent()), page.getPageable(), page.getTotalElements());
  }

  public UserDirectoryResponse get(String id) {
    IamUser user = findUserOrThrow(id);
    return toResponses(List.of(user)).get(0);
  }

  public List<UserDirectoryResponse> findAllByIdInTenant(String tenantId, List<String> ids) {
    if (ids == null || ids.isEmpty()) {
      return List.of();
    }
    List<IamUser> users =
        userRepo.findByTenantIdAndIdIn(tenantId, ids).stream()
            .sorted(Comparator.comparing(IamUser::getId))
            .toList();
    return inTenantContext(tenantId, () -> toResponses(users));
  }

  public List<UserDirectoryResponse> findAllByTenant(String tenantId) {
    List<IamUser> users =
        userRepo.findByTenantId(tenantId).stream()
            .sorted(Comparator.comparing(IamUser::getId))
            .toList();
    return inTenantContext(tenantId, () -> toResponses(users));
  }

  public StatusUpdate updateStatus(String id, UserStatus status) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("user.statusUpdate id={} newStatus={}", id, status);
    }
    IamUser user = findUserOrThrow(id);
    UserStatus oldStatus = user.getStatus();
    user.setStatus(status);
    userRepo.save(user);

    for (IamAccount account : accountRepo.findByTenantIdAndUserId(user.getTenantId(), id)) {
      account.setStatus(
          status == UserStatus.ACTIVE ? AccountStatus.ACTIVE : AccountStatus.INACTIVE);
      accountRepo.save(account);
    }
    log.info("user.statusChanged id={} oldStatus={} newStatus={}", id, oldStatus, status);
    return new StatusUpdate(
        user.getTenantId(), status == UserStatus.INACTIVE && oldStatus == UserStatus.ACTIVE);
  }

  public record StatusUpdate(String tenantCode, boolean becameInactive) {}

  public String softDeleteByUserId(String id) {
    IamUser user = findUserOrThrow(id);
    if (Boolean.TRUE.equals(user.getIsBuiltin())) {
      throw new ForbiddenException(IamErrorCode.USER_IS_BUILTIN);
    }
    OffsetDateTime now = OffsetDateTime.now();
    user.setDeletedAt(now);
    userRepo.save(user);

    List<ChainNode> affectedNodes = new ArrayList<>();
    Set<String> affectedUsers = new HashSet<>();
    collectSubjectDeleteImpact(id, affectedNodes, affectedUsers);

    int cascadedSubject =
        aclEntryRepo.softDeleteBySubject(user.getTenantId(), SubjectType.USER, id, now);
    int cascadedResource =
        aclEntryRepo.softDeleteByResource(user.getTenantId(), ResourceType.IAM_USER, id, now);
    log.info(
        "[user] softDeleted id={} cascadedSubjectAcl={} cascadedResourceAcl={}",
        id,
        cascadedSubject,
        cascadedResource);

    affectedUsers.add(id);
    aclCacheService.invalidateOnDelete(affectedNodes, affectedUsers);

    personalSpaceTakeoverTrigger.triggerAfterCommit(
        id, KbPersonalSpaceTakeoverInput.Direction.TAKEOVER);
    return user.getTenantId();
  }

  private void collectSubjectDeleteImpact(
      String userId, List<ChainNode> affectedNodes, Set<String> affectedUsers) {
    String tenantId = tenantContext.getCurrentTenantCode();
    List<IamAclEntry> dual = new ArrayList<>();
    dual.addAll(
        aclEntryRepo.findByTenantIdAndSubjectTypeAndSubjectId(tenantId, SubjectType.USER, userId));
    dual.addAll(
        aclEntryRepo.findByTenantIdAndResourceTypeAndResourceId(
            tenantId, ResourceType.IAM_USER, userId));
    for (IamAclEntry entry : dual) {
      affectedNodes.add(
          new ChainNode(
              entry.getScopeResourceType(),
              entry.getScopeResourceId(),
              entry.getResourceType().name(),
              entry.getResourceId()));
      SubjectType subjectType = entry.getSubjectType();
      if (subjectType == SubjectType.USER) {
        affectedUsers.add(entry.getSubjectId());
      } else if (subjectType == SubjectType.TEAM) {
        for (IamUserTeam member :
            userTeamRepo.findByTenantIdAndTeamId(tenantId, entry.getSubjectId())) {
          affectedUsers.add(member.getUser().getId());
        }
      }

    }
  }

  public void restoreByUserId(String id) {

    userRepo
        .findIncludingDeletedById(id)
        .orElseThrow(
            () -> new NotFoundException(IamErrorCode.USER_NOT_FOUND, "User not found: " + id));

    int restored = userRepo.restoreById(id);
    log.info(
        "[user] restored id={} restoredRows={} (ACL not restored, preventing privilege escalation)",
        id,
        restored);

    if (restored > 0) {
      personalSpaceTakeoverTrigger.triggerAfterCommit(
          id, KbPersonalSpaceTakeoverInput.Direction.RETURN);
    }
  }

  public ResetPasswordResponse resetPassword(String id) {
    if (log.isInfoEnabled()) {
      log.info("user.resetPassword id={}", id);
    }
    IamUser user = findUserOrThrow(id);
    if (user.getStatus() == UserStatus.INACTIVE) {
      throw new ForbiddenException(IamErrorCode.RESET_NOT_ALLOWED);
    }
    String temp = generateTempPassword(12);
    List<IamAccount> accounts = accountRepo.findByTenantIdAndUserId(user.getTenantId(), id);
    if (accounts.isEmpty()) {
      throw new SystemException(SystemErrorCode.INTERNAL_ERROR, new Object[] {id});
    }
    for (IamAccount account : accounts) {
      account.setPasswordHash(passwordEncoder.encode(temp));
      account.setStatus(AccountStatus.ACTIVE);
      accountRepo.save(account);
    }
    if (log.isInfoEnabled()) {
      log.info("user.passwordReset id={}", id);
    }
    return new ResetPasswordResponse(temp);
  }

  private IamUser findUserOrThrow(String id) {

    return userRepo
        .findById(id)
        .filter(u -> tenantContext.getCurrentTenantCode().equals(u.getTenantId()))
        .orElseThrow(
            () -> new NotFoundException(IamErrorCode.USER_NOT_FOUND, "User not found: " + id));
  }

  private UserDirectoryResponse toResponse(
      IamUser user, List<IamUserTeam> memberships, List<String> roles, boolean isAdmin) {
    List<TeamBrief> teams =
        memberships.stream()
            .map(
                ut ->
                    new TeamBrief(
                        ut.getTeam().getId(),
                        ut.getTeam().getCode(),
                        ut.getIsPrimary(),
                        ut.getPosition() == null ? null : ut.getPosition().getCode()))
            .toList();
    return new UserDirectoryResponse(
        user.getId(),
        user.getUsername(),
        user.getDisplayName(),
        user.getPrimaryEmail(),
        user.getStatus(),
        roles,
        teams,
        isAdmin);
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private List<UserDirectoryResponse> toResponses(List<IamUser> users) {
    if (users.isEmpty()) {
      return List.of();
    }
    String tenantId = users.get(0).getTenantId();
    List<String> userIds = users.stream().map(IamUser::getId).toList();

    Map<String, List<IamUserTeam>> membershipsByUserId = new HashMap<>();
    for (IamUserTeam membership : userTeamRepo.findMembersOfUsers(tenantId, userIds)) {
      membershipsByUserId
          .computeIfAbsent(membership.getUser().getId(), k -> new ArrayList<>())
          .add(membership);
    }
    Map<String, AclResolveBatchService.DirectorySubject> subjectsByUserId =
        new HashMap<>(users.size());
    for (IamUser user : users) {
      Set<String> teamIds = new HashSet<>();
      for (IamUserTeam membership : membershipsByUserId.getOrDefault(user.getId(), List.of())) {
        teamIds.add(membership.getTeam().getId());
      }
      subjectsByUserId.put(
          user.getId(),
          new AclResolveBatchService.DirectorySubject(teamIds, user.getOwnerTeamId()));
    }
    AclResolveBatchService.DirectoryAcl acl =
        aclResolveBatchService.findDirectoryAcl(subjectsByUserId);
    List<UserDirectoryResponse> result = new ArrayList<>(users.size());
    for (IamUser user : users) {
      result.add(
          toResponse(
              user,
              membershipsByUserId.getOrDefault(user.getId(), List.of()),
              PermissionCode.sortedNames(acl.codesByUserId().get(user.getId())),
              acl.superUserIds().contains(user.getId())));
    }
    return result;
  }

  private <T> T inTenantContext(String tenantId, Supplier<T> action) {
    String previousTenant = currentTenantOrNull();
    try {
      tenantContext.setCurrentTenantCode(tenantId);
      return action.get();
    } finally {
      restoreTenant(previousTenant);
    }
  }

  private String currentTenantOrNull() {
    try {
      return tenantContext.getCurrentTenantCode();
    } catch (TenantContextNotSetException e) {
      return null;
    }
  }

  private void restoreTenant(String previousTenant) {
    if (previousTenant == null) {
      tenantContext.clear();
    } else {
      tenantContext.setCurrentTenantCode(previousTenant);
    }
  }

  private static String generateTempPassword(int length) {
    StringBuilder sb = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      sb.append(TEMP_PASSWORD_CHARS.charAt(RANDOM.nextInt(TEMP_PASSWORD_CHARS.length())));
    }
    return sb.toString();
  }
}
