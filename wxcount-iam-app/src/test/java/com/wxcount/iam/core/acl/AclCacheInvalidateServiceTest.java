/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclCacheInvalidateServiceTest {

  @Mock IamAclEntryRepository aclEntryRepository;
  @Mock IamUserTeamRepository userTeamRepository;
  @Mock AclCacheService cacheService;
  @Mock IamTeamChainApi teamChainApi;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private AclCacheInvalidateService service;

  @BeforeEach
  void setUp() {
    lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service =
        new AclCacheInvalidateService(
            aclEntryRepository, userTeamRepository, cacheService, teamChainApi, tenantContext);
  }

  @Test
  @DisplayName("onResourceDeleted：失效实例节点条目 + 涉及主体可见集（USER subject）")
  void onResourceDeleted_userSubject() {
    IamAclEntry entry = new IamAclEntry();
    entry.setScopeResourceType("NONE");
    entry.setScopeResourceId("0");
    entry.setResourceType(ResourceType.KB_CATEGORY);
    entry.setResourceId("10");
    entry.setSubjectType(SubjectType.USER);
    entry.setSubjectId("100");

    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "10"))
        .thenReturn(List.of(entry));

    service.onResourceDeleted(ResourceType.KB_CATEGORY.name(), "10");

    verify(cacheService)
        .invalidateNodeEntries(ChainNode.instance(ResourceType.KB_CATEGORY.name(), "10"));
    verify(cacheService).invalidateAllowedCategories("100");
  }

  @Test
  @DisplayName("onResourceDeleted：TEAM subject 展开为成员 user 可见集失效")
  void onResourceDeleted_teamSubject() {
    IamAclEntry entry = new IamAclEntry();
    entry.setScopeResourceType("NONE");
    entry.setScopeResourceId("0");
    entry.setResourceType(ResourceType.KB_CATEGORY);
    entry.setResourceId("10");
    entry.setSubjectType(SubjectType.TEAM);
    entry.setSubjectId("30");

    IamUserTeam member1 = new IamUserTeam();
    IamUser u1 = new IamUser();
    u1.setId("200");
    member1.setUser(u1);

    IamUserTeam member2 = new IamUserTeam();
    IamUser u2 = new IamUser();
    u2.setId("201");
    member2.setUser(u2);

    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "10"))
        .thenReturn(List.of(entry));
    when(userTeamRepository.findByTenantIdAndTeamId("t", "30"))
        .thenReturn(List.of(member1, member2));

    service.onResourceDeleted(ResourceType.KB_CATEGORY.name(), "10");

    verify(cacheService)
        .invalidateNodeEntries(ChainNode.instance(ResourceType.KB_CATEGORY.name(), "10"));
    verify(cacheService).invalidateAllowedCategories("200");
    verify(cacheService).invalidateAllowedCategories("201");
  }

  @Test
  @DisplayName("onResourceDeleted：CLIENT subject 跳过可见集失效")
  void onResourceDeleted_clientSubject() {
    IamAclEntry entry = new IamAclEntry();
    entry.setScopeResourceType("NONE");
    entry.setScopeResourceId("0");
    entry.setResourceType(ResourceType.KB_CATEGORY);
    entry.setResourceId("10");
    entry.setSubjectType(SubjectType.CLIENT);
    entry.setSubjectId("1");

    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "10"))
        .thenReturn(List.of(entry));

    service.onResourceDeleted(ResourceType.KB_CATEGORY.name(), "10");

    verify(cacheService)
        .invalidateNodeEntries(ChainNode.instance(ResourceType.KB_CATEGORY.name(), "10"));

  }

  @Test
  @DisplayName("onResourceRestored：同删除逻辑（action 标签不同）")
  void onResourceRestored() {
    IamAclEntry entry = new IamAclEntry();
    entry.setSubjectType(SubjectType.USER);
    entry.setSubjectId("100");

    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "5"))
        .thenReturn(List.of(entry));

    service.onResourceRestored(ResourceType.KB_CATEGORY.name(), "5");

    verify(cacheService)
        .invalidateNodeEntries(ChainNode.instance(ResourceType.KB_CATEGORY.name(), "5"));
    verify(cacheService).invalidateAllowedCategories("100");
  }

  @Test
  @DisplayName("onResourceOwnerChainChanged：新旧链范围段团队条目 subject 可见集失效")
  void onResourceOwnerChainChanged() {
    IamAclEntry entry1 = new IamAclEntry();
    entry1.setScopeResourceType(ResourceType.IAM_TEAM.name());
    entry1.setScopeResourceId("5");
    entry1.setResourceType(ResourceType.IAM_USER);
    entry1.setResourceId("0");
    entry1.setSubjectType(SubjectType.USER);
    entry1.setSubjectId("100");

    when(teamChainApi.getAncestorTeamIds("5")).thenReturn(List.of("5", "1"));
    when(teamChainApi.getAncestorTeamIds("10")).thenReturn(List.of("10", "1"));
    when(aclEntryRepository.findByTenantIdAndScopeResourceTypeAndScopeResourceId(
            "t", ResourceType.IAM_TEAM.name(), "5"))
        .thenReturn(List.of(entry1));
    when(aclEntryRepository.findByTenantIdAndScopeResourceTypeAndScopeResourceId(
            "t", ResourceType.IAM_TEAM.name(), "1"))
        .thenReturn(List.of());
    when(aclEntryRepository.findByTenantIdAndScopeResourceTypeAndScopeResourceId(
            "t", ResourceType.IAM_TEAM.name(), "10"))
        .thenReturn(List.of());

    service.onResourceOwnerChainChanged(ResourceType.IAM_USER.name(), "42", "5", "10");

    verify(cacheService).invalidateAllowedCategories("100");
  }

  @Test
  @DisplayName("onResourceOwnerChainChanged：oldEffectiveTeamId 为 null")
  void onResourceOwnerChainChanged_nullOld() {
    IamAclEntry entry = new IamAclEntry();
    entry.setScopeResourceType(ResourceType.IAM_TEAM.name());
    entry.setScopeResourceId("5");
    entry.setResourceType(ResourceType.IAM_USER);
    entry.setResourceId("0");
    entry.setSubjectType(SubjectType.USER);
    entry.setSubjectId("100");

    when(teamChainApi.getAncestorTeamIds("5")).thenReturn(List.of("5"));
    when(aclEntryRepository.findByTenantIdAndScopeResourceTypeAndScopeResourceId(
            "t", ResourceType.IAM_TEAM.name(), "5"))
        .thenReturn(List.of(entry));

    service.onResourceOwnerChainChanged(ResourceType.IAM_USER.name(), "42", null, "5");

    verify(cacheService).invalidateAllowedCategories("100");
  }

  @Test
  @DisplayName("onCategoryAclViewChanged：失效 category ACL 视图缓存")
  void onCategoryAclViewChanged() {
    service.onCategoryAclViewChanged();

    verify(cacheService).invalidateCategoryAclView();
  }

  @Test
  @DisplayName("onResourceInstanceChainChanged：新旧祖先实例条目 subject 可见集失效")
  void onResourceInstanceChainChanged() {
    IamAclEntry entry1 = new IamAclEntry();
    entry1.setResourceType(ResourceType.KB_CATEGORY);
    entry1.setResourceId("5");
    entry1.setSubjectType(SubjectType.USER);
    entry1.setSubjectId("100");

    IamAclEntry entry2 = new IamAclEntry();
    entry2.setResourceType(ResourceType.KB_CATEGORY);
    entry2.setResourceId("10");
    entry2.setSubjectType(SubjectType.USER);
    entry2.setSubjectId("200");

    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "5"))
        .thenReturn(List.of(entry1));
    when(aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.KB_CATEGORY, "10"))
        .thenReturn(List.of(entry2));

    service.onResourceInstanceChainChanged(
        ResourceType.KB_CATEGORY.name(), java.util.Set.of("5"), java.util.Set.of("10"));

    verify(cacheService).invalidateAllowedCategories("100");
    verify(cacheService).invalidateAllowedCategories("200");
  }

  @Test
  @DisplayName("onResourceInstanceChainChanged：null 祖先集合")
  void onResourceInstanceChainChanged_nullSets() {
    service.onResourceInstanceChainChanged(ResourceType.KB_CATEGORY.name(), null, null);

  }
}
