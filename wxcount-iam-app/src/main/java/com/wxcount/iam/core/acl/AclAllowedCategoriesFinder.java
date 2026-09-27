package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

@Service

@ConditionalOnBean(KbCategoryAclViewApi.class)
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class AclAllowedCategoriesFinder {

  private final KbCategoryAclViewApi categoryViewApi;
  private final AclSubjectEntryLookup subjectEntryLookup;
  private final AclEntryLookup entryLookup;
  private final IamTeamChainApi teamChainApi;
  private final AclCacheService cacheService;

  public AclAllowedCategoriesFinder(
      KbCategoryAclViewApi categoryViewApi,
      AclSubjectEntryLookup subjectEntryLookup,
      AclEntryLookup entryLookup,
      IamTeamChainApi teamChainApi,
      AclCacheService cacheService) {
    this.categoryViewApi = categoryViewApi;
    this.subjectEntryLookup = subjectEntryLookup;
    this.entryLookup = entryLookup;
    this.teamChainApi = teamChainApi;
    this.cacheService = cacheService;
  }

  @SuppressWarnings("PMD.ReturnEmptyCollectionRatherThanNull")
  public Set<Long> findAllowedCategories(AclSubject currentUser) {
    if (isSuper(currentUser)) {
      log.info(
          "[acl-find-allowed] is_super 短路 subject={}:{} → 不过滤（全量可见集不物化）",
          currentUser.subjectType(),
          currentUser.subjectId());
      return null;
    }
    return computeAllowedCategories(currentUser);
  }

  public boolean isSuper(AclSubject currentUser) {
    String rootTeamId = teamChainApi.getRootTeamId();
    List<IamAclEntry> rootEntries = subjectEntryLookup.findEntriesOnTeamInstance(rootTeamId);
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : rootEntries) {
      if (!Boolean.TRUE.equals(entry.getIsDenied())
          && entry.getRoleId() != null
          && subjectMatches(currentUser, entry)) {
        grantRoleIds.add(entry.getRoleId());
      }
    }
    if (grantRoleIds.isEmpty()) {
      return false;
    }
    Set<String> superRoleIds = entryLookup.findSuperRoleIds(grantRoleIds);
    return !superRoleIds.isEmpty();
  }

  public Set<Long> computeAllowedCategories(AclSubject currentUser) {

    Set<String> teamIds =
        AclSubject.TYPE_USER.equals(currentUser.subjectType()) ? currentUser.teamIds() : Set.of();
    List<IamAclEntry> subjectEntries =
        subjectEntryLookup.findEntriesBySubjects(currentUser.subjectId(), teamIds);
    AclResolveCore.Snapshot snapshot = buildSnapshot(subjectEntries);

    List<KbCategoryAclView> categories =
        cacheService.getCategoryAclView(categoryViewApi::listAllForAcl);
    Set<Long> allowed = new HashSet<>();
    for (KbCategoryAclView category : categories) {
      if (isVisible(currentUser, category, snapshot)) {
        allowed.add(category.id());
      }
    }
    log.debug(
        "[acl-find-allowed] 反查完成 subject={}:{} 条目={} 候选={} 可见={}",
        currentUser.subjectType(),
        currentUser.subjectId(),
        subjectEntries.size(),
        categories.size(),
        allowed.size());
    return Set.copyOf(allowed);
  }

  private boolean isVisible(
      AclSubject currentUser, KbCategoryAclView category, AclResolveCore.Snapshot snapshot) {

    if (AclSubject.TYPE_USER.equals(currentUser.subjectType())
        && category.ownerUserId() != null
        && category.ownerUserId().equals(currentUser.subjectId())) {
      return true;
    }

    List<ChainNode> chain = buildChain(category);
    Set<PermissionCode> resolved =
        AclResolveCore.resolve(currentUser, chain, category.ownerUserId(), snapshot);
    return resolved.contains(PermissionCode.KB_CATEGORY_READ);
  }

  private List<ChainNode> buildChain(KbCategoryAclView category) {
    List<ChainNode> chain = new ArrayList<>();

    String[] labels = category.path().split("\\.");
    for (int i = labels.length - 1; i >= 0; i--) {

      chain.add(ChainNode.instance(ResourceType.KB_CATEGORY.name(), labels[i]));
    }

    if (category.effectiveOwnerTeamId() != null) {
      List<String> teamAncestorIds =
          teamChainApi.getAncestorTeamIds(category.effectiveOwnerTeamId());
      for (String teamId : teamAncestorIds) {
        chain.add(ChainNode.scoped(teamId, ResourceType.KB_CATEGORY.name()));
      }
    }

    chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
    return chain;
  }

  private boolean subjectMatches(AclSubject currentUser, IamAclEntry entry) {
    return entry.getSubjectType().name().equals(currentUser.subjectType())
            && entry.getSubjectId().equals(currentUser.subjectId())
        || AclSubject.TYPE_USER.equals(currentUser.subjectType())
            && entry.getSubjectType() == SubjectType.TEAM
            && currentUser.teamIds().contains(entry.getSubjectId());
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
}
