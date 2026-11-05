/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesResponse;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AclResolveBatchService {

  private final AclSubjectEntryLookup subjectEntryLookup;
  private final AclEntryLookup entryLookup;
  private final IamTeamChainApi teamChainApi;

  public AclResolveBatchService(
      AclSubjectEntryLookup subjectEntryLookup,
      AclEntryLookup entryLookup,
      IamTeamChainApi teamChainApi) {
    this.subjectEntryLookup = subjectEntryLookup;
    this.entryLookup = entryLookup;
    this.teamChainApi = teamChainApi;
  }

  public List<Set<String>> resolve(AclSubject currentUser, List<OwnedChain> checks) {
    return resolve(currentUser, checks, snapshotOf(currentUser));
  }

  private List<Set<String>> resolve(
      AclSubject currentUser, List<OwnedChain> checks, AclResolveCore.Snapshot snapshot) {

    List<Set<String>> result = new ArrayList<>(checks.size());
    for (OwnedChain check : checks) {
      result.add(
          AclResolveCore.codeNames(
              AclResolveCore.resolve(currentUser, check.chain(), check.ownerUserId(), snapshot)));
    }
    log.debug(
        "[acl-resolve-batch] batch resolve subject={}:{} checks={} → completed",
        currentUser.subjectType(),
        currentUser.subjectId(),
        checks.size());
    return result;
  }

  private AclResolveCore.Snapshot snapshotOf(AclSubject currentUser) {
    Set<String> teamIds =
        AclSubject.TYPE_USER.equals(currentUser.subjectType()) ? currentUser.teamIds() : Set.of();
    return buildSnapshot(
        subjectEntryLookup.findEntriesBySubjects(currentUser.subjectId(), teamIds));
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private AclResolveCore.Snapshot buildSnapshot(List<IamAclEntry> subjectEntries) {
    Map<ChainNode, List<IamAclEntry>> entriesByNode = new HashMap<>();
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : subjectEntries) {
      entriesByNode.computeIfAbsent(nodeOf(entry), k -> new ArrayList<>()).add(entry);
      if (isGrant(entry)) {
        grantRoleIds.add(entry.getRoleId());
      }
    }
    Map<String, Set<PermissionCode>> roleCodes =
        grantRoleIds.isEmpty() ? Map.of() : entryLookup.findRoleCodes(grantRoleIds);
    Set<String> superRoleIds =
        grantRoleIds.isEmpty() ? Set.of() : entryLookup.findSuperRoleIds(grantRoleIds);
    return new AclResolveCore.Snapshot(entriesByNode, roleCodes, superRoleIds);
  }

  private static ChainNode nodeOf(IamAclEntry entry) {
    return new ChainNode(
        entry.getScopeResourceType(),
        entry.getScopeResourceId(),
        entry.getResourceType().name(),
        entry.getResourceId());
  }

  private static boolean isGrant(IamAclEntry entry) {
    return !Boolean.TRUE.equals(entry.getIsDenied()) && entry.getRoleId() != null;
  }

  private static boolean isSuperGrant(IamAclEntry entry, Set<String> superRoleIds) {
    return isGrant(entry) && superRoleIds.contains(entry.getRoleId());
  }

  public record OwnedChain(List<ChainNode> chain, String ownerUserId) {}

  public VisibleCategoriesResponse visibleCategories(
      AclSubject currentUser, List<KbCategoryAclView> views) {

    AclResolveCore.Snapshot snapshot = snapshotOf(currentUser);
    if (isSuper(snapshot)) {
      log.info(
          "[acl-visible] is_super short-circuit subject={}:{} → no filtering (pushed views not involved in computation)",
          currentUser.subjectType(),
          currentUser.subjectId());
      return VisibleCategoriesResponse.notFiltered();
    }
    List<OwnedChain> chains = new ArrayList<>(views.size());
    for (KbCategoryAclView view : views) {
      chains.add(
          new OwnedChain(KbCategoryChainAssembler.build(view, teamChainApi), view.ownerUserId()));
    }
    List<Long> visibleIds = filterVisibleIds(views, resolve(currentUser, chains, snapshot));
    log.debug(
        "[acl-visible] visible set completed subject={}:{} views={} visible={}",
        currentUser.subjectType(),
        currentUser.subjectId(),
        views.size(),
        visibleIds.size());
    return VisibleCategoriesResponse.of(visibleIds);
  }

  public List<Long> visibleCategoryIds(AclSubject currentUser, List<KbCategoryAclView> views) {
    int size = views.size();
    List<OwnedChain> chains = new ArrayList<>(size);
    for (KbCategoryAclView view : views) {
      chains.add(
          new OwnedChain(KbCategoryChainAssembler.build(view, teamChainApi), view.ownerUserId()));
    }
    return filterVisibleIds(views, resolve(currentUser, chains));
  }

  private static List<Long> filterVisibleIds(
      List<KbCategoryAclView> views, List<Set<String>> codesPerView) {
    List<Long> visibleIds = new ArrayList<>(views.size());
    for (int i = 0; i < views.size(); i++) {
      if (codesPerView.get(i).contains(PermissionCode.KB_CATEGORY_READ.name())) {
        visibleIds.add(views.get(i).id());
      }
    }
    return visibleIds;
  }

  public boolean isSuper(AclSubject currentUser) {
    return isSuper(snapshotOf(currentUser));
  }

  private boolean isSuper(AclResolveCore.Snapshot snapshot) {
    ChainNode rootNode =
        ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId());
    for (IamAclEntry entry : snapshot.entriesByNode().getOrDefault(rootNode, List.of())) {
      if (isSuperGrant(entry, snapshot.superRoleIds())) {
        return true;
      }
    }
    return false;
  }

  public Set<String> findSuperUserIds(Map<String, Set<String>> teamIdsByUserId) {
    if (teamIdsByUserId.isEmpty()) {
      return Set.of();
    }
    Set<String> teamIds = new HashSet<>();
    for (Set<String> ids : teamIdsByUserId.values()) {
      teamIds.addAll(ids);
    }

    List<IamAclEntry> subjectEntries =
        subjectEntryLookup.findEntriesByUsersAndTeams(teamIdsByUserId.keySet(), teamIds);
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : subjectEntries) {
      if (isGrant(entry)) {
        grantRoleIds.add(entry.getRoleId());
      }
    }

    Set<String> superRoleIds =
        grantRoleIds.isEmpty() ? Set.of() : entryLookup.findSuperRoleIds(grantRoleIds);
    ChainNode rootNode =
        ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId());
    Set<String> superUserIds = new HashSet<>();
    for (IamAclEntry entry : subjectEntries) {
      if (!rootNode.equals(nodeOf(entry)) || !isSuperGrant(entry, superRoleIds)) {
        continue;
      }

      for (Map.Entry<String, Set<String>> userEntry : teamIdsByUserId.entrySet()) {
        if (hitsUser(entry, userEntry.getKey(), userEntry.getValue())) {
          superUserIds.add(userEntry.getKey());
        }
      }
    }
    log.debug(
        "[acl-super-batch] is_super batch judged users={} teamIds={} subjectEntries={} super={}",
        teamIdsByUserId.size(),
        teamIds.size(),
        subjectEntries.size(),
        superUserIds.size());
    return superUserIds;
  }

  private static boolean hitsUser(IamAclEntry entry, String userId, Set<String> teamIds) {
    if (entry.getSubjectType() == SubjectType.USER) {
      return userId.equals(entry.getSubjectId());
    }
    return entry.getSubjectType() == SubjectType.TEAM && teamIds.contains(entry.getSubjectId());
  }

  public List<Set<String>> resolveViews(AclSubject currentUser, List<KbCategoryAclView> views) {
    List<OwnedChain> chains = new ArrayList<>(views.size());
    for (KbCategoryAclView view : views) {
      chains.add(
          new OwnedChain(KbCategoryChainAssembler.build(view, teamChainApi), view.ownerUserId()));
    }

    return resolve(currentUser, chains);
  }
}
