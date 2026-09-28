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
        "[acl-resolve-batch] 批量解析 subject={}:{} checks={} → 完成",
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
      ChainNode node =
          new ChainNode(
              entry.getScopeResourceType(),
              entry.getScopeResourceId(),
              entry.getResourceType().name(),
              entry.getResourceId());
      entriesByNode.computeIfAbsent(node, k -> new ArrayList<>()).add(entry);
      if (!Boolean.TRUE.equals(entry.getIsDenied()) && entry.getRoleId() != null) {
        grantRoleIds.add(entry.getRoleId());
      }
    }
    Map<String, Set<PermissionCode>> roleCodes =
        grantRoleIds.isEmpty() ? Map.of() : entryLookup.findRoleCodes(grantRoleIds);
    Set<String> superRoleIds =
        grantRoleIds.isEmpty() ? Set.of() : entryLookup.findSuperRoleIds(grantRoleIds);
    return new AclResolveCore.Snapshot(entriesByNode, roleCodes, superRoleIds);
  }

  public record OwnedChain(List<ChainNode> chain, String ownerUserId) {}

  public VisibleCategoriesResponse visibleCategories(
      AclSubject currentUser, List<KbCategoryAclView> views) {

    AclResolveCore.Snapshot snapshot = snapshotOf(currentUser);
    if (isSuper(snapshot)) {
      log.info(
          "[acl-visible] is_super 短路 subject={}:{} → 不过滤（推送视图不参与计算）",
          currentUser.subjectType(),
          currentUser.subjectId());
      return VisibleCategoriesResponse.notFiltered();
    }
    List<OwnedChain> chains = new ArrayList<>(views.size());
    for (KbCategoryAclView view : views) {
      chains.add(new OwnedChain(buildKbCategoryChain(view), view.ownerUserId()));
    }
    List<Long> visibleIds = filterVisibleIds(views, resolve(currentUser, chains, snapshot));
    log.debug(
        "[acl-visible] 可见集完成 subject={}:{} views={} visible={}",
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
      chains.add(new OwnedChain(buildKbCategoryChain(view), view.ownerUserId()));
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
      if (!Boolean.TRUE.equals(entry.getIsDenied())
          && entry.getRoleId() != null
          && snapshot.superRoleIds().contains(entry.getRoleId())) {
        return true;
      }
    }
    return false;
  }

  private List<ChainNode> buildKbCategoryChain(KbCategoryAclView view) {
    List<ChainNode> chain = new ArrayList<>();

    String[] labels = view.path().split("\\.");
    for (int i = labels.length - 1; i >= 0; i--) {

      chain.add(ChainNode.instance(ResourceType.KB_CATEGORY.name(), labels[i]));
    }

    if (view.effectiveOwnerTeamId() != null) {
      List<String> teamAncestorIds = teamChainApi.getAncestorTeamIds(view.effectiveOwnerTeamId());
      for (String teamId : teamAncestorIds) {
        chain.add(ChainNode.scoped(teamId, ResourceType.KB_CATEGORY.name()));
      }
    }

    chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
    return chain;
  }
}
