/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamRole;
import com.wxcount.iam.core.entity.IamRolePermission;
import com.wxcount.iam.core.repository.IamRolePermissionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.role.RoleAdminService;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.dto.iam.acl.AclBatchOperation;
import com.wxcount.iam.sdk.dto.iam.acl.AclBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclDenyRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclEntryResponse;
import com.wxcount.iam.sdk.dto.iam.acl.AclGrantRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclResolveResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleCreateRequest;
import com.wxcount.iam.sdk.dto.iam.role.RoleResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleUpdatePermissionsRequest;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclFacadeTest {

  @Mock AclService aclService;
  @Mock RoleAdminService roleAdminService;
  @Mock AclResolver aclResolver;
  @Mock AclEntryLookup entryLookup;
  @Mock AclCallerResolver callerResolver;
  @Mock UserTeamLookup userTeamLookup;
  @Mock IamRoleRepository roleRepository;
  @Mock IamRolePermissionRepository rolePermissionRepository;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;
  @Mock AclChangedPublisher aclChangedPublisher;

  private AclFacade facade;

  @BeforeEach
  void setUp() {
    lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    facade =
        new AclFacade(
            aclService,
            roleAdminService,
            aclResolver,
            entryLookup,
            callerResolver,
            userTeamLookup,
            roleRepository,
            rolePermissionRepository,
            tenantContext,
            aclChangedPublisher);
  }

  @Test
  @DisplayName("grant：正常授权")
  void grant_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclGrantRequest request =
        new AclGrantRequest(
            "NONE",
            "0",
            ResourceType.KB_CATEGORY.name(),
            "10",
            SubjectType.USER.name(),
            "20",
            "100");

    facade.grant(request);

    verify(aclService)
        .grant(eq(caller), any(ChainNode.class), eq(SubjectType.USER), eq("20"), eq("100"));

    verify(aclChangedPublisher).publishSubjectAffected("t", SubjectType.USER, "20");
  }

  @Test
  @DisplayName("deny：正常拒绝")
  void deny_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclDenyRequest request =
        new AclDenyRequest(
            "NONE", "0", ResourceType.KB_CATEGORY.name(), "10", SubjectType.USER.name(), "20");

    facade.deny(request);

    verify(aclService).deny(eq(caller), any(ChainNode.class), eq(SubjectType.USER), eq("20"));
    verify(aclChangedPublisher).publishSubjectAffected("t", SubjectType.USER, "20");
  }

  @Test
  @DisplayName("clear：正常清除")
  void clear_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);

    facade.clear("NONE", "0", ResourceType.KB_CATEGORY.name(), "10", SubjectType.USER.name(), "20");

    verify(aclService).clear(eq(caller), any(ChainNode.class), eq(SubjectType.USER), eq("20"));
    verify(aclChangedPublisher).publishSubjectAffected("t", SubjectType.USER, "20");
  }

  @Test
  @DisplayName("listEntries：正常返回条目列表")
  void listEntries_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.KB_CATEGORY.name(), "10")));
    IamAclEntry entry = new IamAclEntry();
    entry.setScopeResourceType("NONE");
    entry.setScopeResourceId("0");
    entry.setResourceType(ResourceType.KB_CATEGORY);
    entry.setResourceId("10");
    entry.setSubjectType(SubjectType.USER);
    entry.setSubjectId("20");
    entry.setRoleId("100");
    entry.setIsDenied(Boolean.FALSE);
    when(entryLookup.findEntriesByNodes(any())).thenReturn(List.of(entry));
    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setCode("admin");
    role.setName("Admin");
    when(roleRepository.findAllById(any())).thenReturn(List.of(role));

    List<AclEntryResponse> result =
        facade.listEntries("NONE", "0", ResourceType.KB_CATEGORY.name(), "10");

    assertThat(result).hasSize(1);
    assertThat(result.get(0).subjectType()).isEqualTo(SubjectType.USER.name());
    assertThat(result.get(0).roleCode()).isEqualTo("admin");
  }

  @Test
  @DisplayName("listEntries：非 admin → 抛异常")
  void listEntries_notAdmin() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    org.mockito.Mockito.doThrow(
            new com.wxcount.common.exception.ForbiddenException(IamErrorCode.ACCESS_DENIED))
        .when(aclService)
        .requireAdmin(any(), any());
    org.junit.jupiter.api.Assertions.assertThrows(
        com.wxcount.common.exception.ForbiddenException.class,
        () -> facade.listEntries("NONE", "0", ResourceType.KB_CATEGORY.name(), "10"));
  }

  @Test
  @DisplayName("resolve：本人查询 → 无需 admin")
  void resolve_self() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(userTeamLookup.findTeamIdsOfUser("1")).thenReturn(Set.of());
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.KB_CATEGORY.name(), "10")));
    when(aclService.ownerUserIdOf(ResourceType.KB_CATEGORY.name(), "10")).thenReturn("1");
    when(aclResolver.resolve(any(), any(), eq("1")))
        .thenReturn(Set.of(PermissionCode.KB_CATEGORY_READ.name()));

    AclResolveResponse response =
        facade.resolve(ResourceType.KB_CATEGORY.name(), "10", SubjectType.USER.name(), "1");

    assertThat(response.permissions()).containsExactly(PermissionCode.KB_CATEGORY_READ.name());
  }

  @Test
  @DisplayName("resolve：查他人 → 需要 admin")
  void resolve_other_user_requiresAdmin() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(userTeamLookup.findTeamIdsOfUser("2")).thenReturn(Set.of());
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.KB_CATEGORY.name(), "10")));
    when(aclService.ownerUserIdOf(ResourceType.KB_CATEGORY.name(), "10")).thenReturn(null);
    when(aclResolver.resolve(any(), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.KB_CATEGORY_READ.name()));

    AclResolveResponse response =
        facade.resolve(ResourceType.KB_CATEGORY.name(), "10", SubjectType.USER.name(), "2");

    assertThat(response.subjectId()).isEqualTo("2");
  }

  @Test
  @DisplayName("resolve：TEAM subject → BadRequest")
  void resolve_teamSubject() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);

    org.junit.jupiter.api.Assertions.assertThrows(
        BadRequestException.class,
        () -> facade.resolve(ResourceType.KB_CATEGORY.name(), "10", SubjectType.TEAM.name(), "30"));
  }

  @Test
  @DisplayName("batch：grant 操作成功")
  void batch_grant() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclBatchRequest request =
        new AclBatchRequest(
            List.of(
                new AclBatchOperation(
                    "grant",
                    "NONE",
                    "0",
                    ResourceType.KB_CATEGORY.name(),
                    "10",
                    SubjectType.USER.name(),
                    "20",
                    "100")));

    facade.batch(request);

    verify(aclService)
        .grant(eq(caller), any(ChainNode.class), eq(SubjectType.USER), eq("20"), eq("100"));

    verify(aclChangedPublisher).publishSubjectAffected("t", SubjectType.USER, "20");
  }

  @Test
  @DisplayName("batch：grant 缺 roleId → BadRequest")
  void batch_grantMissingRoleId() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclBatchRequest request =
        new AclBatchRequest(
            List.of(
                new AclBatchOperation(
                    "grant",
                    "NONE",
                    "0",
                    ResourceType.KB_CATEGORY.name(),
                    "10",
                    SubjectType.USER.name(),
                    "20",
                    null)));

    org.junit.jupiter.api.Assertions.assertThrows(
        BadRequestException.class, () -> facade.batch(request));

    verifyNoInteractions(aclChangedPublisher);
  }

  @Test
  @DisplayName("batch：非法 operation → BadRequest")
  void batch_illegalOperation() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclBatchRequest request =
        new AclBatchRequest(
            List.of(
                new AclBatchOperation(
                    "illegal",
                    "NONE",
                    "0",
                    ResourceType.KB_CATEGORY.name(),
                    "10",
                    SubjectType.USER.name(),
                    "20",
                    "100")));

    org.junit.jupiter.api.Assertions.assertThrows(
        BadRequestException.class, () -> facade.batch(request));
  }

  @Test
  @DisplayName("batch：deny 操作成功")
  void batch_deny() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclBatchRequest request =
        new AclBatchRequest(
            List.of(
                new AclBatchOperation(
                    "deny",
                    "NONE",
                    "0",
                    ResourceType.KB_CATEGORY.name(),
                    "10",
                    SubjectType.USER.name(),
                    "20",
                    null)));

    facade.batch(request);

    verify(aclService).deny(eq(caller), any(ChainNode.class), eq(SubjectType.USER), eq("20"));
  }

  @Test
  @DisplayName("batch：clear 操作成功")
  void batch_clear() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclBatchRequest request =
        new AclBatchRequest(
            List.of(
                new AclBatchOperation(
                    "clear",
                    "NONE",
                    "0",
                    ResourceType.KB_CATEGORY.name(),
                    "10",
                    SubjectType.USER.name(),
                    "20",
                    null)));

    facade.batch(request);

    verify(aclService).clear(eq(caller), any(ChainNode.class), eq(SubjectType.USER), eq("20"));
  }

  @Test
  @DisplayName("createRole：成功创建角色")
  void createRole_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    IamRole role = new IamRole();
    role.setId("100");
    role.setTenantId("t");
    role.setCode("admin");
    role.setName("Admin");
    when(aclService.createRole(
            eq(caller), eq("admin"), eq("Admin"), eq("30"), any(), eq("desc"), eq(false)))
        .thenReturn(role);
    when(rolePermissionRepository.findByRoleId("t", "100")).thenReturn(List.of());

    RoleCreateRequest request =
        new RoleCreateRequest(
            "admin", "Admin", "30", Set.of(PermissionCode.KB_CATEGORY_READ.name()), "desc", false);
    RoleResponse response = facade.createRole(request);

    assertThat(response.id()).isEqualTo("100");
    assertThat(response.code()).isEqualTo("admin");
  }

  @Test
  @DisplayName("createRole：非法权限码 → 400 BadRequestException（客户端输入错误，非 503 服务端故障）")
  void createRole_invalidPermissionCode_badRequest() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);

    RoleCreateRequest request =
        new RoleCreateRequest("admin", "Admin", "30", Set.of("NOT_A_PERMISSION"), "desc", false);

    org.junit.jupiter.api.Assertions.assertThrows(
        BadRequestException.class, () -> facade.createRole(request));
  }

  @Test
  @DisplayName("grant：非法 subjectType → 400 BadRequestException（客户端输入错误，非 503 服务端故障）")
  void grant_invalidSubjectType_badRequest() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    AclGrantRequest request =
        new AclGrantRequest(
            "NONE", "0", ResourceType.KB_CATEGORY.name(), "10", "BOGUS", "20", "100");

    org.junit.jupiter.api.Assertions.assertThrows(
        BadRequestException.class, () -> facade.grant(request));
  }

  @Test
  @DisplayName("updateRolePermissions：更新角色权限")
  void updateRolePermissions_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    RoleUpdatePermissionsRequest request =
        new RoleUpdatePermissionsRequest(Set.of(PermissionCode.IAM_USER_MANAGE.name()));

    facade.updateRolePermissions("100", request);

    verify(aclService)
        .updateRolePerms(eq(caller), eq("100"), eq(Set.of(PermissionCode.IAM_USER_MANAGE)));
  }

  @Test
  @DisplayName("deleteRole：成功删除角色")
  void deleteRole_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);

    facade.deleteRole("100");

    verify(aclService).requireRoleManage(eq(caller), eq("100"));
    verify(roleAdminService).deleteRole("100");
  }

  @Test
  @DisplayName("listRoles：返回所有角色")
  void listRoles_success() {
    IamRole role = new IamRole();
    role.setId("100");
    role.setCode("admin");
    role.setName("Admin");
    role.setOwnerTeamId("30");
    role.setIsSuper(false);
    role.setIsBuiltin(false);
    role.setDescription("desc");
    when(roleRepository.findByTenantId("t")).thenReturn(List.of(role));
    IamRolePermission relation = new IamRolePermission();
    relation.setId(new com.wxcount.iam.core.entity.IamRolePermissionId("100", "IAM_USER_MANAGE"));
    when(rolePermissionRepository.findByRoleIdIn(any(), any())).thenReturn(List.of(relation));

    List<RoleResponse> result = facade.listRoles();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).id()).isEqualTo("100");
    assertThat(result.get(0).permissionCodes())
        .containsExactly(PermissionCode.IAM_USER_MANAGE.name());
  }

  @Test
  @DisplayName("listRoles：无角色 → 返回空列表")
  void listRoles_empty() {
    when(roleRepository.findByTenantId("t")).thenReturn(List.of());

    List<RoleResponse> result = facade.listRoles();

    assertThat(result).isEmpty();
  }
}
