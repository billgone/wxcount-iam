/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamRolePermissionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclEntryLookupServiceTest {

  @Mock IamAclEntryRepository aclEntryRepository;
  @Mock IamRolePermissionRepository rolePermissionRepository;
  @Mock IamRoleRepository roleRepository;
  @Mock AclCacheService cacheService;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private AclEntryLookupService service;

  @BeforeEach
  void setUp() {
    lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service =
        new AclEntryLookupService(
            aclEntryRepository,
            rolePermissionRepository,
            roleRepository,
            cacheService,
            tenantContext);
  }

  @Test
  @DisplayName("findEntriesByNodes：空集合 → 返回空列表")
  void findEntriesByNodes_emptyCollection() {
    assertThat(service.findEntriesByNodes(null)).isEmpty();
    assertThat(service.findEntriesByNodes(Set.of())).isEmpty();
  }

  @Test
  @DisplayName("findEntriesByNodes：全部节点命中缓存")
  void findEntriesByNodes_allCached() {
    ChainNode node1 = new ChainNode("NONE", "0", ResourceType.KB_CATEGORY.name(), "10");
    ChainNode node2 = new ChainNode("NONE", "0", ResourceType.IAM_USER.name(), "20");

    IamAclEntry entry1 = new IamAclEntry();
    entry1.setScopeResourceType("NONE");
    entry1.setScopeResourceId("0");
    entry1.setResourceType(ResourceType.KB_CATEGORY);
    entry1.setResourceId("10");

    IamAclEntry entry2 = new IamAclEntry();
    entry2.setScopeResourceType("NONE");
    entry2.setScopeResourceId("0");
    entry2.setResourceType(ResourceType.IAM_USER);
    entry2.setResourceId("20");

    when(cacheService.getNodeEntriesIfCached(node1)).thenReturn(List.of(entry1));
    when(cacheService.getNodeEntriesIfCached(node2)).thenReturn(List.of(entry2));

    List<IamAclEntry> result = service.findEntriesByNodes(Set.of(node1, node2));

    assertThat(result).hasSize(2);
  }

  @Test
  @DisplayName("findEntriesByNodes：部分节点命中缓存，部分回源 DB")
  void findEntriesByNodes_partialCached() {
    ChainNode cachedNode = new ChainNode("NONE", "0", ResourceType.KB_CATEGORY.name(), "10");
    ChainNode missedNode = new ChainNode("NONE", "0", ResourceType.IAM_USER.name(), "20");

    IamAclEntry cachedEntry = new IamAclEntry();
    cachedEntry.setScopeResourceType("NONE");
    cachedEntry.setScopeResourceId("0");
    cachedEntry.setResourceType(ResourceType.KB_CATEGORY);
    cachedEntry.setResourceId("10");

    IamAclEntry missedEntry = new IamAclEntry();
    missedEntry.setScopeResourceType("NONE");
    missedEntry.setScopeResourceId("0");
    missedEntry.setResourceType(ResourceType.IAM_USER);
    missedEntry.setResourceId("20");

    when(cacheService.getNodeEntriesIfCached(cachedNode)).thenReturn(List.of(cachedEntry));
    when(cacheService.getNodeEntriesIfCached(missedNode)).thenReturn(null);

    when(aclEntryRepository.findInstanceEntries(any(), any(), any()))
        .thenReturn(List.of(missedEntry));

    List<IamAclEntry> result = service.findEntriesByNodes(Set.of(cachedNode, missedNode));

    assertThat(result).hasSize(2);
  }

  @Test
  @DisplayName("findEntriesByNodes：实例级节点回源 DB")
  void findEntriesByNodes_instanceNodesDbLoad() {
    ChainNode node1 = new ChainNode("NONE", "0", ResourceType.KB_CATEGORY.name(), "10");
    ChainNode node2 = new ChainNode("NONE", "0", ResourceType.IAM_USER.name(), "20");

    IamAclEntry entry1 = new IamAclEntry();
    entry1.setScopeResourceType("NONE");
    entry1.setScopeResourceId("0");
    entry1.setResourceType(ResourceType.KB_CATEGORY);
    entry1.setResourceId("10");

    IamAclEntry entry2 = new IamAclEntry();
    entry2.setScopeResourceType("NONE");
    entry2.setScopeResourceId("0");
    entry2.setResourceType(ResourceType.IAM_USER);
    entry2.setResourceId("20");

    when(cacheService.getNodeEntriesIfCached(node1)).thenReturn(null);
    when(cacheService.getNodeEntriesIfCached(node2)).thenReturn(null);

    when(aclEntryRepository.findInstanceEntries(eq("t"), eq(ResourceType.KB_CATEGORY), any()))
        .thenReturn(List.of(entry1));
    when(aclEntryRepository.findInstanceEntries(eq("t"), eq(ResourceType.IAM_USER), any()))
        .thenReturn(List.of(entry2));

    List<IamAclEntry> result = service.findEntriesByNodes(Set.of(node1, node2));

    assertThat(result).hasSize(2);
  }

  @Test
  @DisplayName("findEntriesByNodes：范围级节点回源 DB")
  void findEntriesByNodes_scopedNodesDbLoad() {
    ChainNode scopedNode = new ChainNode("IAM_TEAM", "30", ResourceType.IAM_USER.name(), "0");

    IamAclEntry entry = new IamAclEntry();
    entry.setScopeResourceType("IAM_TEAM");
    entry.setScopeResourceId("30");
    entry.setResourceType(ResourceType.IAM_USER);
    entry.setResourceId("0");

    when(cacheService.getNodeEntriesIfCached(scopedNode)).thenReturn(null);
    when(aclEntryRepository.findScopedEntries(any(), any(), any())).thenReturn(List.of(entry));

    List<IamAclEntry> result = service.findEntriesByNodes(Set.of(scopedNode));

    assertThat(result).hasSize(1);
  }

  @Test
  @DisplayName("findEntriesByNodes：混合实例级和范围级节点")
  void findEntriesByNodes_mixedInstanceAndScoped() {
    ChainNode instanceNode = new ChainNode("NONE", "0", ResourceType.KB_CATEGORY.name(), "10");
    ChainNode scopedNode = new ChainNode("IAM_TEAM", "30", ResourceType.IAM_USER.name(), "0");

    IamAclEntry instanceEntry = new IamAclEntry();
    instanceEntry.setScopeResourceType("NONE");
    instanceEntry.setScopeResourceId("0");
    instanceEntry.setResourceType(ResourceType.KB_CATEGORY);
    instanceEntry.setResourceId("10");

    IamAclEntry scopedEntry = new IamAclEntry();
    scopedEntry.setScopeResourceType("IAM_TEAM");
    scopedEntry.setScopeResourceId("30");
    scopedEntry.setResourceType(ResourceType.IAM_USER);
    scopedEntry.setResourceId("0");

    when(cacheService.getNodeEntriesIfCached(instanceNode)).thenReturn(null);
    when(cacheService.getNodeEntriesIfCached(scopedNode)).thenReturn(null);

    when(aclEntryRepository.findInstanceEntries(any(), any(), any()))
        .thenReturn(List.of(instanceEntry));
    when(aclEntryRepository.findScopedEntries(any(), any(), any()))
        .thenReturn(List.of(scopedEntry));

    List<IamAclEntry> result = service.findEntriesByNodes(Set.of(instanceNode, scopedNode));

    assertThat(result).hasSize(2);
  }

  @Test
  @DisplayName("findRoleCodes：空集合 → 返回空 map")
  void findRoleCodes_emptyCollection() {
    assertThat(service.findRoleCodes(null)).isEmpty();
    assertThat(service.findRoleCodes(Set.of())).isEmpty();
  }

  @Test
  @DisplayName("findRoleCodes：单 role 命中缓存")
  void findRoleCodes_singleRoleCached() {
    String roleId = "100";
    when(cacheService.getRolePerms(eq(roleId), any()))
        .thenReturn(Set.of(PermissionCode.KB_CATEGORY_READ));

    Map<String, Set<PermissionCode>> result = service.findRoleCodes(Set.of(roleId));

    assertThat(result).containsEntry(roleId, Set.of(PermissionCode.KB_CATEGORY_READ));
  }

  @Test
  @DisplayName("findRoleCodes：单 role 缓存 miss 回源 DB")
  void findRoleCodes_singleRoleDbLoad() {
    String roleId = "100";

    com.wxcount.iam.core.entity.IamRolePermission relation =
        new com.wxcount.iam.core.entity.IamRolePermission();
    relation.setId(new com.wxcount.iam.core.entity.IamRolePermissionId(roleId, "KB_CATEGORY_READ"));

    when(cacheService.getRolePerms(eq(roleId), any()))
        .thenAnswer(
            invocation -> {

              java.util.function.Supplier<java.util.Set<PermissionCode>> supplier =
                  invocation.getArgument(1);
              return supplier.get();
            });
    when(rolePermissionRepository.findByRoleId("t", roleId)).thenReturn(List.of(relation));

    Map<String, Set<PermissionCode>> result = service.findRoleCodes(Set.of(roleId));

    assertThat(result).containsEntry(roleId, Set.of(PermissionCode.KB_CATEGORY_READ));
  }

  @Test
  @DisplayName("findRoleCodes：多 role 混合缓存命中和 miss")
  void findRoleCodes_multipleRolesMixed() {
    String roleId1 = "100";
    String roleId2 = "200";

    when(cacheService.getRolePerms(eq(roleId1), any()))
        .thenReturn(Set.of(PermissionCode.KB_CATEGORY_READ));

    com.wxcount.iam.core.entity.IamRolePermission relation2 =
        new com.wxcount.iam.core.entity.IamRolePermission();
    relation2.setId(new com.wxcount.iam.core.entity.IamRolePermissionId(roleId2, "IAM_USER_VIEW"));

    when(cacheService.getRolePerms(eq(roleId2), any()))
        .thenAnswer(
            invocation -> {
              java.util.function.Supplier<java.util.Set<PermissionCode>> supplier =
                  invocation.getArgument(1);
              return supplier.get();
            });
    when(rolePermissionRepository.findByRoleId("t", roleId2)).thenReturn(List.of(relation2));

    Map<String, Set<PermissionCode>> result = service.findRoleCodes(Set.of(roleId1, roleId2));

    assertThat(result).hasSize(2);
    assertThat(result.get(roleId1)).contains(PermissionCode.KB_CATEGORY_READ);
    assertThat(result.get(roleId2)).contains(PermissionCode.IAM_USER_VIEW);
  }

  @Test
  @DisplayName("findSuperRoleIds：空集合 → 返回空集合")
  void findSuperRoleIds_emptyCollection() {
    assertThat(service.findSuperRoleIds(null)).isEmpty();
    assertThat(service.findSuperRoleIds(Set.of())).isEmpty();
  }

  @Test
  @DisplayName("findSuperRoleIds：返回 super role 集合")
  void findSuperRoleIds_returnsSuperRoles() {
    String superRoleId = "999";
    when(roleRepository.findSuperRoleIds("t", Set.of("100", "200")))
        .thenReturn(Set.of(superRoleId));

    Set<String> result = service.findSuperRoleIds(Set.of("100", "200"));

    assertThat(result).containsExactly(superRoleId);
  }

  @Test
  @DisplayName("findSuperRoleIds：无 super role → 返回空集合")
  void findSuperRoleIds_noSuperRoles() {
    when(roleRepository.findSuperRoleIds("t", Set.of("100"))).thenReturn(Set.of());

    Set<String> result = service.findSuperRoleIds(Set.of("100"));

    assertThat(result).isEmpty();
  }
}
