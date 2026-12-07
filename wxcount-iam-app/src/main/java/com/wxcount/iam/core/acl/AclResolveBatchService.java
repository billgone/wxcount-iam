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
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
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
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve-batch] batch resolve subject={}:{} checks={} → completed",
          currentUser.subjectType(),
          currentUser.subjectId(),
          checks.size());
    }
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
      if (AclResolveCore.isGrant(entry)) {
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

  private static boolean isSuperGrant(IamAclEntry entry, Set<String> superRoleIds) {
    return AclResolveCore.isGrant(entry) && superRoleIds.contains(entry.getRoleId());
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
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-visible] visible set completed subject={}:{} views={} visible={}",
          currentUser.subjectType(),
          currentUser.subjectId(),
          views.size(),
          visibleIds.size());
    }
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

  public record DirectorySubject(Set<String> teamIds, String primaryTeamId) {}

  public record DirectoryAcl(
      Set<String> superUserIds, Map<String, Set<PermissionCode>> codesByUserId) {}

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  public DirectoryAcl findDirectoryAcl(Map<String, DirectorySubject> subjectsByUserId) {
    if (subjectsByUserId.isEmpty()) {
      return new DirectoryAcl(Set.of(), Map.of());
    }
    Set<String> allTeamIds = new HashSet<>();
    for (DirectorySubject subject : subjectsByUserId.values()) {
      allTeamIds.addAll(subject.teamIds());
    }

    List<IamAclEntry> subjectEntries =
        subjectEntryLookup.findEntriesByUsersAndTeams(subjectsByUserId.keySet(), allTeamIds);
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : subjectEntries) {
      if (AclResolveCore.isGrant(entry)) {
        grantRoleIds.add(entry.getRoleId());
      }
    }
    Map<String, List<String>> ancestorsByPrimaryTeamId = new HashMap<>();
    if (grantRoleIds.isEmpty()) {

      for (Map.Entry<String, DirectorySubject> e : subjectsByUserId.entrySet()) {
        ancestorsOf(e.getKey(), e.getValue().primaryTeamId(), ancestorsByPrimaryTeamId);
      }
      if (log.isDebugEnabled()) {
        log.debug(
            "[acl-directory] users={} subjectEntries={} → 无授权行，isAdmin 与有效权限码全空",
            subjectsByUserId.size(),
            subjectEntries.size());
      }
      return new DirectoryAcl(Set.of(), emptyCodes(subjectsByUserId.keySet()));
    }
    AclResolveCore.Snapshot snapshot = buildSnapshot(subjectEntries);
    ChainNode rootNode =
        ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId());
    Set<String> superUserIds =
        superUserIdsOf(
            snapshot.entriesByNode().getOrDefault(rootNode, List.of()),
            snapshot.superRoleIds(),
            subjectsByUserId);

    Map<String, List<IamAclEntry>> entriesByUser = new HashMap<>();
    Map<String, List<IamAclEntry>> entriesByTeam = new HashMap<>();
    for (IamAclEntry entry : subjectEntries) {
      if (entry.getSubjectType() == SubjectType.USER) {
        entriesByUser.computeIfAbsent(entry.getSubjectId(), k -> new ArrayList<>()).add(entry);
      } else if (entry.getSubjectType() == SubjectType.TEAM) {
        entriesByTeam.computeIfAbsent(entry.getSubjectId(), k -> new ArrayList<>()).add(entry);
      }
    }

    BatchData data = new BatchData(snapshot, rootNode.resourceId(), entriesByUser, entriesByTeam);
    Map<String, Set<PermissionCode>> codesByUserId = new HashMap<>(subjectsByUserId.size());
    for (Map.Entry<String, DirectorySubject> e : subjectsByUserId.entrySet()) {
      String userId = e.getKey();
      DirectorySubject subject = e.getValue();
      if (superUserIds.contains(userId)) {
        codesByUserId.put(userId, PermissionCode.ALL_CODES);
        continue;
      }
      List<String> ancestors =
          ancestorsOf(userId, subject.primaryTeamId(), ancestorsByPrimaryTeamId);
      codesByUserId.put(
          userId, effectiveCodesOf(AclSubject.user(userId, subject.teamIds()), ancestors, data));
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-directory] users={} subjectEntries={} isAdmin={} → completed",
          subjectsByUserId.size(),
          subjectEntries.size(),
          superUserIds.size());
    }
    return new DirectoryAcl(superUserIds, codesByUserId);
  }

  private static Set<String> superUserIdsOf(
      List<IamAclEntry> rootEntries,
      Set<String> superRoleIds,
      Map<String, DirectorySubject> subjectsByUserId) {
    Set<String> superUserIds = new HashSet<>();
    for (IamAclEntry entry : rootEntries) {
      if (!isSuperGrant(entry, superRoleIds)) {
        continue;
      }
      for (Map.Entry<String, DirectorySubject> user : subjectsByUserId.entrySet()) {
        if (hitsUser(entry, user.getKey(), user.getValue().teamIds())) {
          superUserIds.add(user.getKey());
        }
      }
    }
    return superUserIds;
  }

  private static boolean hitsUser(IamAclEntry entry, String userId, Set<String> teamIds) {
    if (entry.getSubjectType() == SubjectType.USER) {
      return userId.equals(entry.getSubjectId());
    }
    return entry.getSubjectType() == SubjectType.TEAM && teamIds.contains(entry.getSubjectId());
  }

  private static Set<PermissionCode> effectiveCodesOf(
      AclSubject caller, List<String> ancestorTeamIds, BatchData data) {
    Set<PermissionCode> codes = EnumSet.noneOf(PermissionCode.class);
    for (ResourceType type : ResourceType.values()) {
      List<ChainNode> chain = AnchorChain.of(ancestorTeamIds, data.rootTeamId(), type.name());
      codes.addAll(AclResolveCore.resolve(caller, chain, null, data.snapshot()));
    }
    List<IamAclEntry> ownEntries = new ArrayList<>();
    ownEntries.addAll(data.entriesByUser().getOrDefault(caller.subjectId(), List.of()));
    for (String teamId : caller.teamIds()) {
      ownEntries.addAll(data.entriesByTeam().getOrDefault(teamId, List.of()));
    }
    codes.addAll(
        AclResolveCore.unionCodesOfRoles(
            AclResolveCore.directAnchorRoleIds(ownEntries), data.snapshot().roleCodes()));
    return codes;
  }

  private List<String> ancestorsOf(
      String userId, String primaryTeamId, Map<String, List<String>> cacheByPrimaryTeamId) {
    List<String> cached = cacheByPrimaryTeamId.get(primaryTeamId);
    if (cached != null) {
      return cached;
    }

    List<String> ancestorTeamIds =
        AnchorChain.requireAncestorTeamIds(teamChainApi, primaryTeamId, "userId=" + userId);
    cacheByPrimaryTeamId.put(primaryTeamId, ancestorTeamIds);
    return ancestorTeamIds;
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private static Map<String, Set<PermissionCode>> emptyCodes(Set<String> userIds) {
    Map<String, Set<PermissionCode>> codes = new HashMap<>(userIds.size());
    for (String userId : userIds) {
      codes.put(userId, Set.of());
    }
    return codes;
  }

  private record BatchData(
      AclResolveCore.Snapshot snapshot,
      String rootTeamId,
      Map<String, List<IamAclEntry>> entriesByUser,
      Map<String, List<IamAclEntry>> entriesByTeam) {}

  public List<Set<String>> resolveViews(AclSubject currentUser, List<KbCategoryAclView> views) {
    List<OwnedChain> chains = new ArrayList<>(views.size());
    for (KbCategoryAclView view : views) {
      chains.add(
          new OwnedChain(KbCategoryChainAssembler.build(view, teamChainApi), view.ownerUserId()));
    }

    return resolve(currentUser, chains);
  }
}
