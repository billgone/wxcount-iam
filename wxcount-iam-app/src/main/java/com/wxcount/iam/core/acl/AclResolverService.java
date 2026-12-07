/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.api.iam.AclResolveTracer;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@SuppressWarnings({"PMD.CouplingBetweenObjects", "PMD.GodClass"})
@Service
@Slf4j
public class AclResolverService implements AclResolver {

  private final AclEntryLookup entryLookup;
  private final AclAllowedCategoriesFinder finder;
  private final AclCacheService cacheService;

  @Autowired
  public AclResolverService(
      AclEntryLookup entryLookup,
      ObjectProvider<AclAllowedCategoriesFinder> finderProvider,
      AclCacheService cacheService) {
    this.entryLookup = entryLookup;
    this.finder = finderProvider.getIfAvailable();
    this.cacheService = cacheService;
  }

  public AclResolverService(AclEntryLookup entryLookup) {
    this.entryLookup = entryLookup;
    this.finder = null;
    this.cacheService = null;
  }

  @Override
  public Set<String> resolve(AclSubject currentUser, List<ChainNode> chain, String ownerUserId) {
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve] resolve subject={}:{} chainSize={} ownerUserId={}",
          currentUser.subjectType(),
          currentUser.subjectId(),
          chain.size(),
          ownerUserId);
    }

    AclResolveCore.Snapshot snapshot =
        chain.isEmpty() ? AclResolveCore.Snapshot.empty() : prefetch(List.of(chain));
    Set<PermissionCode> result = AclResolveCore.resolve(currentUser, chain, ownerUserId, snapshot);
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve] resolve completed subject={}:{} → {} codes",
          currentUser.subjectType(),
          currentUser.subjectId(),
          result.size());
    }
    return AclResolveCore.codeNames(result);
  }

  public Set<PermissionCode> resolveWithTrace(
      AclSubject currentUser, List<ChainNode> chain, String ownerUserId, AclResolveTracer tracer) {
    AclResolveCore.Snapshot snapshot =
        chain.isEmpty() ? AclResolveCore.Snapshot.empty() : prefetch(List.of(chain));
    return AclResolveCore.resolve(currentUser, chain, ownerUserId, snapshot, tracer);
  }

  @Override
  @SuppressWarnings("PMD.UseConcurrentHashMap")
  public Map<Long, Set<String>> resolveBatch(
      AclSubject currentUser, Map<Long, List<ChainNode>> chains, Map<Long, String> ownerUserIds) {
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve] resolveBatch subject={}:{} resourceCount={}",
          currentUser.subjectType(),
          currentUser.subjectId(),
          chains.size());
    }

    AclResolveCore.Snapshot snapshot = prefetch(chains.values());

    Map<Long, Set<String>> result = new LinkedHashMap<>();
    for (Map.Entry<Long, List<ChainNode>> e : chains.entrySet()) {
      Long resourceKey = e.getKey();
      result.put(
          resourceKey,
          AclResolveCore.codeNames(
              AclResolveCore.resolve(
                  currentUser, e.getValue(), ownerUserIds.get(resourceKey), snapshot)));
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve] resolveBatch completed subject={}:{} resourceCount={}",
          currentUser.subjectType(),
          currentUser.subjectId(),
          result.size());
    }
    return result;
  }

  @SuppressWarnings("PMD.ReturnEmptyCollectionRatherThanNull")
  @Override
  public Set<Long> findAllowedCategories(AclSubject currentUser) {

    Objects.requireNonNull(
        finder, "AclAllowedCategoriesFinder not wired (resolve-only constructor)");
    Objects.requireNonNull(cacheService, "AclCacheService not wired (resolve-only constructor)");

    if (finder.isSuper(currentUser)) {
      log.info(
          "[acl-resolve] findAllowedCategories is_super short-circuit subject={}:{} → no filtering (not materialized)",
          currentUser.subjectType(),
          currentUser.subjectId());
      return null;
    }
    return cacheService.getAllowedCategories(
        currentUser.subjectId(), () -> finder.computeAllowedCategories(currentUser));
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private AclResolveCore.Snapshot prefetch(Iterable<List<ChainNode>> chains) {
    Set<ChainNode> allNodes = new HashSet<>();
    for (List<ChainNode> chain : chains) {
      allNodes.addAll(chain);
    }
    if (allNodes.isEmpty()) {
      return AclResolveCore.Snapshot.empty();
    }

    List<IamAclEntry> allEntries = entryLookup.findEntriesByNodes(allNodes);
    Map<ChainNode, List<IamAclEntry>> entriesByNode = new HashMap<>();
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : allEntries) {
      entriesByNode.computeIfAbsent(nodeKeyOf(entry), k -> new ArrayList<>()).add(entry);
      if (!Boolean.TRUE.equals(entry.getIsDenied()) && entry.getRoleId() != null) {
        grantRoleIds.add(entry.getRoleId());
      }
    }

    Map<String, Set<PermissionCode>> roleCodes =
        grantRoleIds.isEmpty() ? Map.of() : entryLookup.findRoleCodes(grantRoleIds);
    Set<String> superRoleIds =
        grantRoleIds.isEmpty() ? Set.of() : entryLookup.findSuperRoleIds(grantRoleIds);

    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve] prefetch nodes={} entries={} grantRoles={}",
          allNodes.size(),
          allEntries.size(),
          grantRoleIds.size());
    }
    return new AclResolveCore.Snapshot(entriesByNode, roleCodes, superRoleIds);
  }

  private ChainNode nodeKeyOf(IamAclEntry entry) {
    return new ChainNode(
        entry.getScopeResourceType(),
        entry.getScopeResourceId(),
        entry.getResourceType().name(),
        entry.getResourceId());
  }
}
