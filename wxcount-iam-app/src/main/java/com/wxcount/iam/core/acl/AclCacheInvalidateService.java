/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.iam.AclCacheInvalidateApi;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class AclCacheInvalidateService implements AclCacheInvalidateApi {

  private final IamAclEntryRepository aclEntryRepository;
  private final IamUserTeamRepository userTeamRepository;
  private final AclCacheService cacheService;
  private final IamTeamChainApi teamChainApi;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public AclCacheInvalidateService(
      IamAclEntryRepository aclEntryRepository,
      IamUserTeamRepository userTeamRepository,
      AclCacheService cacheService,
      IamTeamChainApi teamChainApi,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.aclEntryRepository = aclEntryRepository;
    this.userTeamRepository = userTeamRepository;
    this.cacheService = cacheService;
    this.teamChainApi = teamChainApi;
    this.tenantContext = tenantContext;
  }

  @Override
  public void onResourceDeleted(String resourceType, String resourceId) {
    invalidateResourceIdentity(ResourceType.fromString(resourceType), resourceId, "deleted");
  }

  @Override
  public void onResourceRestored(String resourceType, String resourceId) {
    invalidateResourceIdentity(ResourceType.fromString(resourceType), resourceId, "restored");
  }

  @Override
  public void onResourceOwnerChainChanged(
      String resourceType,
      String resourceId,
      String oldEffectiveTeamId,
      String newEffectiveTeamId) {
    onResourceOwnerChainChangedReturningAffected(
        resourceType, resourceId, oldEffectiveTeamId, newEffectiveTeamId);
  }

  public Set<String> onResourceOwnerChainChangedReturningAffected(
      String resourceType,
      String resourceId,
      String oldEffectiveTeamId,
      String newEffectiveTeamId) {
    ResourceType type = ResourceType.fromString(resourceType);

    Set<String> chainTeamIds = new HashSet<>();
    if (oldEffectiveTeamId != null) {
      chainTeamIds.addAll(teamChainApi.getAncestorTeamIds(oldEffectiveTeamId));
    }
    if (newEffectiveTeamId != null) {
      chainTeamIds.addAll(teamChainApi.getAncestorTeamIds(newEffectiveTeamId));
    }
    Set<String> affectedUsers = new HashSet<>();
    String tenantId = tenantContext.getCurrentTenantCode();
    for (String teamId : chainTeamIds) {
      List<IamAclEntry> scopedEntries =
          aclEntryRepository.findByTenantIdAndScopeResourceTypeAndScopeResourceId(
              tenantId, ResourceType.IAM_TEAM.name(), teamId);

      for (IamAclEntry entry : scopedEntries) {
        if (entry.getResourceType() == type) {
          collectSubjectUsers(entry, affectedUsers);
        }
      }
    }
    for (String userId : affectedUsers) {
      cacheService.invalidateAllowedCategories(userId);
    }
    log.info(
        "[acl-cache-invalidate] onResourceOwnerChainChanged resourceType={} resourceId={} old={} new={} chainTeams={} affectedUsers={}",
        resourceType,
        resourceId,
        oldEffectiveTeamId,
        newEffectiveTeamId,
        chainTeamIds.size(),
        affectedUsers.size());
    return affectedUsers;
  }

  @Override
  public void onCategoryAclViewChanged() {
    cacheService.invalidateCategoryAclView();
    log.info("[acl-cache-invalidate] onCategoryAclViewChanged → view cache invalidated");
  }

  @Override
  public void onResourceInstanceChainChanged(
      String resourceType, Set<String> oldAncestorIds, Set<String> newAncestorIds) {
    onResourceInstanceChainChangedReturningAffected(resourceType, oldAncestorIds, newAncestorIds);
  }

  public Set<String> onResourceInstanceChainChangedReturningAffected(
      String resourceType, Set<String> oldAncestorIds, Set<String> newAncestorIds) {

    ResourceType type = ResourceType.fromString(resourceType);
    Set<String> affectedUsers = new HashSet<>();
    Set<String> ancestors = new HashSet<>();
    if (oldAncestorIds != null) {
      ancestors.addAll(oldAncestorIds);
    }
    if (newAncestorIds != null) {
      ancestors.addAll(newAncestorIds);
    }
    for (String ancestorId : ancestors) {
      List<IamAclEntry> entries =
          aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
              tenantContext.getCurrentTenantCode(), type, ancestorId);
      for (IamAclEntry entry : entries) {
        collectSubjectUsers(entry, affectedUsers);
      }
    }
    for (String userId : affectedUsers) {
      cacheService.invalidateAllowedCategories(userId);
    }
    log.info(
        "[acl-cache-invalidate] onResourceInstanceChainChanged resourceType={} ancestors={} affectedUsers={}",
        resourceType,
        ancestors.size(),
        affectedUsers.size());
    return affectedUsers;
  }

  private void invalidateResourceIdentity(
      ResourceType resourceType, String resourceId, String action) {

    cacheService.invalidateNodeEntries(ChainNode.instance(resourceType.name(), resourceId));

    List<IamAclEntry> entries =
        aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            tenantContext.getCurrentTenantCode(), resourceType, resourceId);
    Set<String> affectedUsers = new HashSet<>();
    for (IamAclEntry entry : entries) {
      collectSubjectUsers(entry, affectedUsers);
    }
    for (String userId : affectedUsers) {
      cacheService.invalidateAllowedCategories(userId);
    }
    log.info(
        "[acl-cache-invalidate] resource {} resourceType={} resourceId={} entries={} affectedUsers={}",
        action,
        resourceType,
        resourceId,
        entries.size(),
        affectedUsers.size());
  }

  private void collectSubjectUsers(IamAclEntry entry, Set<String> affectedUsers) {
    SubjectType subjectType = entry.getSubjectType();
    if (subjectType == SubjectType.USER) {
      affectedUsers.add(entry.getSubjectId());
    } else if (subjectType == SubjectType.TEAM) {
      List<IamUserTeam> members =
          userTeamRepository.findByTenantIdAndTeamId(
              tenantContext.getCurrentTenantCode(), entry.getSubjectId());
      for (IamUserTeam member : members) {
        affectedUsers.add(member.getUser().getId());
      }
    }

  }
}
