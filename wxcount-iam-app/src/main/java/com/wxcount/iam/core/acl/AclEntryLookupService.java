/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamRolePermission;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamRolePermissionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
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
public class AclEntryLookupService implements AclEntryLookup {

  private final IamAclEntryRepository aclEntryRepository;
  private final IamRolePermissionRepository rolePermissionRepository;
  private final IamRoleRepository roleRepository;
  private final AclCacheService cacheService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public AclEntryLookupService(
      IamAclEntryRepository aclEntryRepository,
      IamRolePermissionRepository rolePermissionRepository,
      IamRoleRepository roleRepository,
      AclCacheService cacheService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.aclEntryRepository = aclEntryRepository;
    this.rolePermissionRepository = rolePermissionRepository;
    this.roleRepository = roleRepository;
    this.cacheService = cacheService;
    this.tenantContext = tenantContext;
  }

  @Override
  @SuppressWarnings("PMD.UseConcurrentHashMap")
  public List<IamAclEntry> findEntriesByNodes(Collection<ChainNode> nodes) {
    if (nodes == null || nodes.isEmpty()) {
      return List.of();
    }

    List<IamAclEntry> result = new ArrayList<>();
    List<ChainNode> missed = new ArrayList<>();
    Map<ChainNode, List<IamAclEntry>> cachedByNode = new HashMap<>();
    for (ChainNode node : nodes) {

      List<IamAclEntry> cached = cacheService.getNodeEntriesIfCached(node);
      if (cached != null) {
        cachedByNode.put(node, cached);
        result.addAll(cached);
      } else {
        missed.add(node);
      }
    }
    if (!missed.isEmpty()) {
      Map<ChainNode, List<IamAclEntry>> loadedByNode = loadEntriesByNodesGrouped(missed);
      for (ChainNode node : missed) {
        List<IamAclEntry> entries = loadedByNode.getOrDefault(node, List.of());

        cacheService.putNodeEntries(node, entries);
        result.addAll(entries);
      }
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-lookup] findEntriesByNodes nodes={} cached={} missed={} → entries={}",
          nodes.size(),
          cachedByNode.size(),
          missed.size(),
          result.size());
    }
    return result;
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private Map<ChainNode, List<IamAclEntry>> loadEntriesByNodesGrouped(List<ChainNode> missed) {

    Map<ResourceType, Set<String>> instanceIdsByType = new EnumMap<>(ResourceType.class);
    Map<ResourceType, Set<String>> scopeTeamIdsByType = new EnumMap<>(ResourceType.class);
    for (ChainNode node : missed) {
      if (ChainNode.TYPE_ANCHOR_ID.equals(node.resourceId())) {
        scopeTeamIdsByType
            .computeIfAbsent(ResourceType.fromString(node.resourceType()), k -> new HashSet<>())
            .add(node.scopeResourceId());
      } else {
        instanceIdsByType
            .computeIfAbsent(ResourceType.fromString(node.resourceType()), k -> new HashSet<>())
            .add(node.resourceId());
      }
    }
    List<IamAclEntry> loaded = new ArrayList<>();
    String tenantId = tenantContext.getCurrentTenantCode();
    for (Map.Entry<ResourceType, Set<String>> e : instanceIdsByType.entrySet()) {
      loaded.addAll(aclEntryRepository.findInstanceEntries(tenantId, e.getKey(), e.getValue()));
    }
    for (Map.Entry<ResourceType, Set<String>> e : scopeTeamIdsByType.entrySet()) {
      loaded.addAll(aclEntryRepository.findScopedEntries(tenantId, e.getKey(), e.getValue()));
    }

    Map<ChainNode, List<IamAclEntry>> grouped = new HashMap<>();
    for (IamAclEntry entry : loaded) {
      ChainNode nodeKey =
          new ChainNode(
              entry.getScopeResourceType(),
              entry.getScopeResourceId(),
              entry.getResourceType().name(),
              entry.getResourceId());
      grouped.computeIfAbsent(nodeKey, k -> new ArrayList<>()).add(entry);
    }
    return grouped;
  }

  @Override
  @SuppressWarnings("PMD.UseConcurrentHashMap")
  public Map<String, Set<PermissionCode>> findRoleCodes(Collection<String> roleIds) {
    if (roleIds == null || roleIds.isEmpty()) {
      return Map.of();
    }

    Map<String, Set<PermissionCode>> result = new HashMap<>();
    for (String roleId : roleIds) {
      result.put(roleId, cacheService.getRolePerms(roleId, () -> loadRoleCodes(roleId)));
    }
    if (log.isDebugEnabled()) {
      log.debug("[acl-lookup] findRoleCodes roleIds={}", roleIds.size());
    }
    return result;
  }

  private Set<PermissionCode> loadRoleCodes(String roleId) {
    List<IamRolePermission> relations =
        rolePermissionRepository.findByRoleId(tenantContext.getCurrentTenantCode(), roleId);
    Set<PermissionCode> codes = EnumSet.noneOf(PermissionCode.class);
    for (IamRolePermission relation : relations) {

      codes.add(PermissionCode.fromString(relation.getId().getPermissionCode()));
    }
    if (log.isDebugEnabled()) {
      log.debug("[acl-lookup] loadRoleCodes cache miss roleId={} → codes={}", roleId, codes.size());
    }
    return codes;
  }

  @Override
  public Set<String> findSuperRoleIds(Collection<String> roleIds) {
    if (roleIds == null || roleIds.isEmpty()) {
      return Set.of();
    }

    Set<String> result =
        roleRepository.findSuperRoleIds(tenantContext.getCurrentTenantCode(), roleIds);
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-lookup] findSuperRoleIds roleIds={} → super={}", roleIds.size(), result.size());
    }
    return result;
  }
}
