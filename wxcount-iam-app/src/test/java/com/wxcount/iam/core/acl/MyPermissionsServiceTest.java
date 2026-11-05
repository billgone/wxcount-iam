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
import java.util.EnumSet;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MyPermissionsServiceTest {

  @Mock IamUserRepository userRepository;
  @Mock IamAclEntryRepository aclEntryRepository;
  @Mock AclResolver aclResolver;
  @Mock AclEntryLookup entryLookup;
  @Mock UserTeamLookup userTeamLookup;
  @Mock IamTeamChainApi teamChainApi;
  @Mock AclService aclService;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private MyPermissionsService service;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    service =
        new MyPermissionsService(
            userRepository,
            aclEntryRepository,
            aclResolver,
            entryLookup,
            userTeamLookup,
            teamChainApi,
            aclService,
            tenantContext);
  }

  @Test
  @DisplayName("myPermissions：用户不存在 → 抛 NotFoundException")
  void myPermissions_userNotFound() {
    when(userRepository.findById("999")).thenReturn(java.util.Optional.empty());

    assertThatThrownBy(() -> service.myPermissions("999"))
        .isInstanceOf(NotFoundException.class)
        .hasMessageContaining("User not found: 999");
  }

  @Test
  @DisplayName("myPermissions：is_super 短路 → 返回全量 23 code")
  void myPermissions_isSuperShortCircuit() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setTenantId("t");
    user.setOwnerTeamId("30");
    when(userRepository.findById("1")).thenReturn(java.util.Optional.of(user));
    when(userTeamLookup.findTeamIdsOfUser("1")).thenReturn(Set.of());
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), "1");
    IamAclEntry superEntry = new IamAclEntry();
    superEntry.setScopeResourceType("NONE");
    superEntry.setScopeResourceId("0");
    superEntry.setResourceType(ResourceType.IAM_TEAM);
    superEntry.setResourceId("1");
    superEntry.setSubjectType(SubjectType.USER);
    superEntry.setSubjectId("1");
    superEntry.setRoleId("999");
    superEntry.setIsDenied(false);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(superEntry));
    when(entryLookup.findSuperRoleIds(any())).thenReturn(Set.of("999"));

    MyPermissionsService.MyPermissionsResult result = service.myPermissions("1");

    assertThat(result.codes()).containsExactlyInAnyOrder(PermissionCode.values());
    assertThat(result.rootTeamId()).isEqualTo("1");
  }

  @Test
  @DisplayName("myPermissions：非 is_super → 主团队锚点链 ×7 + 直配锚点反查")
  void myPermissions_normalFlow() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setTenantId("t");
    user.setOwnerTeamId("30");
    when(userRepository.findById("1")).thenReturn(java.util.Optional.of(user));
    when(userTeamLookup.findTeamIdsOfUser("1")).thenReturn(Set.of("30", "40"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of());

    when(aclService.buildChain(any()))
        .thenReturn(
            List.of(
                ChainNode.scoped("30", ResourceType.KB_CATEGORY.name()),
                ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(aclResolver.resolve(any(AclSubject.class), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.KB_CATEGORY_READ.name()));

    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.USER), eq("1")))
        .thenReturn(List.of());
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.TEAM), eq("30")))
        .thenReturn(List.of());
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.TEAM), eq("40")))
        .thenReturn(List.of());

    MyPermissionsService.MyPermissionsResult result = service.myPermissions("1");

    assertThat(result.codes()).contains(PermissionCode.KB_CATEGORY_READ);
  }

  @Test
  @DisplayName("myPermissions：直配锚点反查带额外权限码")
  void myPermissions_directAnchorCodes() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setTenantId("t");
    user.setOwnerTeamId("30");
    when(userRepository.findById("1")).thenReturn(java.util.Optional.of(user));
    when(userTeamLookup.findTeamIdsOfUser("1")).thenReturn(Set.of("30"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of());

    when(aclService.buildChain(any()))
        .thenReturn(
            List.of(
                ChainNode.scoped("30", ResourceType.KB_CATEGORY.name()),
                ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(aclResolver.resolve(any(AclSubject.class), any(), eq(null)))
        .thenReturn(java.util.Set.of());

    IamAclEntry anchorEntry = new IamAclEntry();
    anchorEntry.setScopeResourceType("IAM_TEAM");
    anchorEntry.setScopeResourceId("5");
    anchorEntry.setResourceType(ResourceType.KB_CATEGORY);
    anchorEntry.setResourceId("0");
    anchorEntry.setSubjectType(SubjectType.USER);
    anchorEntry.setSubjectId("1");
    anchorEntry.setRoleId("200");
    anchorEntry.setIsDenied(false);
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.USER), eq("1")))
        .thenReturn(List.of(anchorEntry));
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.TEAM), eq("30")))
        .thenReturn(List.of());
    when(entryLookup.findRoleCodes(eq(Set.of("200"))))
        .thenReturn(
            Map.of(
                "200",
                EnumSet.of(PermissionCode.KB_CATEGORY_READ, PermissionCode.SYS_CONFIG_VIEW)));

    MyPermissionsService.MyPermissionsResult result = service.myPermissions("1");

    assertThat(result.codes())
        .contains(PermissionCode.KB_CATEGORY_READ, PermissionCode.SYS_CONFIG_VIEW);
  }

  @Test
  @DisplayName("myPermissions：TEAM subject 直配锚点展开为成员 user 可见集")
  void myPermissions_teamSubjectAnchor() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setTenantId("t");
    user.setOwnerTeamId("30");
    when(userRepository.findById("1")).thenReturn(java.util.Optional.of(user));
    when(userTeamLookup.findTeamIdsOfUser("1")).thenReturn(Set.of("30", "40"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of());

    when(aclService.buildChain(any()))
        .thenReturn(
            List.of(
                ChainNode.scoped("30", ResourceType.IAM_TEAM.name()),
                ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(aclResolver.resolve(any(AclSubject.class), any(), eq(null)))
        .thenReturn(java.util.Set.of());

    IamAclEntry teamAnchorEntry = new IamAclEntry();
    teamAnchorEntry.setScopeResourceType("IAM_TEAM");
    teamAnchorEntry.setScopeResourceId("5");
    teamAnchorEntry.setResourceType(ResourceType.IAM_TEAM);
    teamAnchorEntry.setResourceId("0");
    teamAnchorEntry.setSubjectType(SubjectType.TEAM);
    teamAnchorEntry.setSubjectId("30");
    teamAnchorEntry.setRoleId("300");
    teamAnchorEntry.setIsDenied(false);
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.USER), eq("1")))
        .thenReturn(List.of());
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.TEAM), eq("30")))
        .thenReturn(List.of(teamAnchorEntry));
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.TEAM), eq("40")))
        .thenReturn(List.of());
    when(entryLookup.findRoleCodes(eq(Set.of("300"))))
        .thenReturn(Map.of("300", EnumSet.of(PermissionCode.IAM_USER_VIEW)));

    MyPermissionsService.MyPermissionsResult result = service.myPermissions("1");

    assertThat(result.codes()).contains(PermissionCode.IAM_USER_VIEW);
  }

  @Test
  @DisplayName("myPermissions：deny 条目不展开为授权")
  void myPermissions_denyEntryNotExpanded() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setTenantId("t");
    user.setOwnerTeamId("30");
    when(userRepository.findById("1")).thenReturn(java.util.Optional.of(user));
    when(userTeamLookup.findTeamIdsOfUser("1")).thenReturn(Set.of());
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of());

    when(aclService.buildChain(any()))
        .thenReturn(
            List.of(
                ChainNode.scoped("30", ResourceType.KB_CATEGORY.name()),
                ChainNode.instance(ResourceType.IAM_TEAM.name(), "1")));
    when(aclResolver.resolve(any(AclSubject.class), any(), eq(null)))
        .thenReturn(java.util.Set.of());

    IamAclEntry denyEntry = new IamAclEntry();
    denyEntry.setScopeResourceType("NONE");
    denyEntry.setScopeResourceId("0");
    denyEntry.setResourceType(ResourceType.KB_CATEGORY);
    denyEntry.setResourceId("0");
    denyEntry.setSubjectType(SubjectType.USER);
    denyEntry.setSubjectId("1");
    denyEntry.setRoleId("400");
    denyEntry.setIsDenied(true);
    when(aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            eq("t"), eq(SubjectType.USER), eq("1")))
        .thenReturn(List.of(denyEntry));

    MyPermissionsService.MyPermissionsResult result = service.myPermissions("1");

    assertThat(result.codes()).isEmpty();
  }

  @Test
  @DisplayName("myPermissions：is_super 短路 TEAM subject 命中")
  void myPermissions_isSuperTeamSubjectHit() {
    IamUser user = new IamUser();
    user.setId("1");
    user.setTenantId("t");
    user.setOwnerTeamId("30");
    when(userRepository.findById("1")).thenReturn(java.util.Optional.of(user));
    when(userTeamLookup.findTeamIdsOfUser("1")).thenReturn(Set.of("30", "50"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    ChainNode rootNode = ChainNode.instance(ResourceType.IAM_TEAM.name(), "1");
    IamAclEntry superEntry = new IamAclEntry();
    superEntry.setScopeResourceType("NONE");
    superEntry.setScopeResourceId("0");
    superEntry.setResourceType(ResourceType.IAM_TEAM);
    superEntry.setResourceId("1");
    superEntry.setSubjectType(SubjectType.TEAM);
    superEntry.setSubjectId("30");
    superEntry.setRoleId("888");
    superEntry.setIsDenied(false);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(superEntry));
    when(entryLookup.findSuperRoleIds(any())).thenReturn(Set.of("888"));

    MyPermissionsService.MyPermissionsResult result = service.myPermissions("1");

    assertThat(result.codes()).containsExactlyInAnyOrder(PermissionCode.values());
    assertThat(result.rootTeamId()).isEqualTo("1");
  }
}
