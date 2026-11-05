/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MyPermissionsService {

  private final IamUserRepository userRepository;
  private final IamAclEntryRepository aclEntryRepository;
  private final AclResolver aclResolver;
  private final AclEntryLookup entryLookup;
  private final UserTeamLookup userTeamLookup;
  private final IamTeamChainApi teamChainApi;
  private final AclService aclService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public MyPermissionsService(
      IamUserRepository userRepository,
      IamAclEntryRepository aclEntryRepository,
      AclResolver aclResolver,
      AclEntryLookup entryLookup,
      UserTeamLookup userTeamLookup,
      IamTeamChainApi teamChainApi,
      AclService aclService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userRepository = userRepository;
    this.aclEntryRepository = aclEntryRepository;
    this.aclResolver = aclResolver;
    this.entryLookup = entryLookup;
    this.userTeamLookup = userTeamLookup;
    this.teamChainApi = teamChainApi;
    this.aclService = aclService;
    this.tenantContext = tenantContext;
  }

  public MyPermissionsResult myPermissions(String userId) {

    IamUser user =
        userRepository
            .findById(userId)
            .filter(u -> tenantContext.getCurrentTenantCode().equals(u.getTenantId()))
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.USER_NOT_FOUND, "User not found: " + userId));
    Set<String> teamIds = userTeamLookup.findTeamIdsOfUser(userId);
    AclSubject caller = AclSubject.user(userId, teamIds);
    String rootTeamId = teamChainApi.getRootTeamId();

    List<ChainNode> rootChain =
        List.of(ChainNode.instance(ResourceType.IAM_TEAM.name(), rootTeamId));
    if (hitsSuper(caller, rootChain)) {
      log.info("[my-perms] is_super short-circuit userId={} → full code set", userId);
      return new MyPermissionsResult(Set.copyOf(EnumSet.allOf(PermissionCode.class)), rootTeamId);
    }

    Set<PermissionCode> result = EnumSet.noneOf(PermissionCode.class);

    String primaryTeamId = user.getOwnerTeamId();
    for (ResourceType type : ResourceType.values()) {
      List<ChainNode> chain = aclService.buildChain(ChainNode.scoped(primaryTeamId, type.name()));
      for (String code : aclResolver.resolve(caller, chain, null)) {
        result.add(PermissionCode.fromString(code));
      }
    }

    result.addAll(directAnchorCodes(userId, teamIds));
    log.info(
        "[my-perms] userId={} primaryTeamId={} → {} codes (② primary team chain ∪ ③ direct anchor)",
        userId,
        primaryTeamId,
        result.size());
    return new MyPermissionsResult(Set.copyOf(result), rootTeamId);
  }

  public record MyPermissionsResult(Set<PermissionCode> codes, String rootTeamId) {}

  private boolean hitsSuper(AclSubject caller, List<ChainNode> chain) {
    List<IamAclEntry> entries = entryLookup.findEntriesByNodes(new HashSet<>(chain));
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : entries) {
      if (Boolean.TRUE.equals(entry.getIsDenied()) || entry.getRoleId() == null) {
        continue;
      }
      if (matchesCaller(entry, caller)) {
        grantRoleIds.add(entry.getRoleId());
      }
    }
    return !grantRoleIds.isEmpty() && !entryLookup.findSuperRoleIds(grantRoleIds).isEmpty();
  }

  private boolean matchesCaller(IamAclEntry entry, AclSubject caller) {
    SubjectType entrySubjectType = entry.getSubjectType();
    boolean isSelf =
        entrySubjectType == SubjectType.USER && entry.getSubjectId().equals(caller.subjectId());
    return isSelf
        || entrySubjectType == SubjectType.TEAM && caller.teamIds().contains(entry.getSubjectId());
  }

  private Set<PermissionCode> directAnchorCodes(String userId, Set<String> teamIds) {
    String tenantId = tenantContext.getCurrentTenantCode();
    List<IamAclEntry> entries = new ArrayList<>();
    entries.addAll(
        aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            tenantId, SubjectType.USER, userId));
    for (String teamId : teamIds) {
      entries.addAll(
          aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
              tenantId, SubjectType.TEAM, teamId));
    }
    Set<String> roleIds = new HashSet<>();
    for (IamAclEntry entry : entries) {

      if (ChainNode.TYPE_ANCHOR_ID.equals(entry.getResourceId())
          && !Boolean.TRUE.equals(entry.getIsDenied())
          && entry.getRoleId() != null) {
        roleIds.add(entry.getRoleId());
      }
    }
    if (roleIds.isEmpty()) {
      return Set.of();
    }
    Map<String, Set<PermissionCode>> roleCodes = entryLookup.findRoleCodes(roleIds);
    Set<PermissionCode> result = EnumSet.noneOf(PermissionCode.class);
    for (Set<PermissionCode> codes : roleCodes.values()) {
      result.addAll(codes);
    }
    return result;
  }
}
