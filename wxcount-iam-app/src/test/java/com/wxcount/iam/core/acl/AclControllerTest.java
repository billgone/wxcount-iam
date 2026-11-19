/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.web.FrameworkExceptionProperties;
import com.wxcount.framework.web.GlobalExceptionHandler;
import com.wxcount.iam.sdk.dto.iam.acl.AclBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclDenyRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclGrantRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclResolveResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleCreateRequest;
import com.wxcount.iam.sdk.dto.iam.role.RoleResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleUpdatePermissionsRequest;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AclControllerTest {

  private static final String NANO_ID = "x".repeat(21);

  @Mock AclFacade aclFacade;
  @Mock AclCacheService aclCacheService;
  @Mock TenantContext tenantContext;

  @InjectMocks AclController controller;

  private MockMvc mockMvc;

  @BeforeEach
  void setUpMockMvc() {

    FrameworkExceptionProperties props = new FrameworkExceptionProperties();
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(
                new GlobalExceptionHandler(JacksonHelper.DEFAULT, props, tenantContext, null))
            .build();
  }

  @Test
  @DisplayName("grant：委托给 facade")
  void grant_delegates() {
    AclGrantRequest request =
        new AclGrantRequest(
            "NONE",
            "0",
            ResourceType.KB_CATEGORY.name(),
            "1",
            SubjectType.USER.name(),
            "100",
            "200");

    controller.grant(request);

    verify(aclFacade).grant(request);
  }

  @Test
  @DisplayName("deny：委托给 facade")
  void deny_delegates() {
    AclDenyRequest request =
        new AclDenyRequest(
            "NONE", "0", ResourceType.KB_CATEGORY.name(), "1", SubjectType.USER.name(), "100");

    controller.deny(request);

    verify(aclFacade).deny(request);
  }

  @Test
  @DisplayName("clear：委托给 facade")
  void clear_delegates() {
    controller.clear(
        "NONE", "0", ResourceType.KB_CATEGORY.name(), "1", SubjectType.USER.name(), "100");

    verify(aclFacade)
        .clear("NONE", "0", ResourceType.KB_CATEGORY.name(), "1", SubjectType.USER.name(), "100");
  }

  @Test
  @DisplayName("listEntries：委托给 facade")
  void listEntries_delegates() {
    when(aclFacade.listEntries("NONE", "0", ResourceType.KB_CATEGORY.name(), "1"))
        .thenReturn(List.of());

    var result = controller.listEntries("NONE", "0", ResourceType.KB_CATEGORY.name(), "1");

    assertThat(result).isEmpty();
    verify(aclFacade).listEntries("NONE", "0", ResourceType.KB_CATEGORY.name(), "1");
  }

  @Test
  @DisplayName("resolve：委托给 facade")
  void resolve_delegates() {
    AclResolveResponse expected =
        new AclResolveResponse(
            SubjectType.USER.name(),
            "100",
            ResourceType.KB_CATEGORY.name(),
            "1",
            Set.of(PermissionCode.KB_CATEGORY_READ.name()));
    when(aclFacade.resolve(ResourceType.KB_CATEGORY.name(), "1", SubjectType.USER.name(), "100"))
        .thenReturn(expected);

    var result =
        controller.resolve(ResourceType.KB_CATEGORY.name(), "1", SubjectType.USER.name(), "100");

    assertThat(result.permissions()).contains(PermissionCode.KB_CATEGORY_READ.name());
    verify(aclFacade).resolve(ResourceType.KB_CATEGORY.name(), "1", SubjectType.USER.name(), "100");
  }

  @Test
  @DisplayName("batch：委托给 facade")
  void batch_delegates() {
    AclBatchRequest request = new AclBatchRequest(List.of());

    controller.batch(request);

    verify(aclFacade).batch(request);
  }

  @Test
  @DisplayName("createRole：委托给 facade")
  void createRole_delegates() {
    RoleCreateRequest request =
        new RoleCreateRequest("admin", "Admin role", "30", null, null, null);
    RoleResponse expected =
        new RoleResponse("1", "admin", "Admin role", "30", false, false, null, Set.of());
    when(aclFacade.createRole(request)).thenReturn(expected);

    var result = controller.createRole(request);

    assertThat(result.id()).isEqualTo("1");
    assertThat(result.code()).isEqualTo("admin");
    verify(aclFacade).createRole(request);
  }

  @Test
  @DisplayName("updateRolePermissions：委托给 facade")
  void updateRolePermissions_delegates() {
    RoleUpdatePermissionsRequest request =
        new RoleUpdatePermissionsRequest(Set.of(PermissionCode.KB_CATEGORY_READ.name()));

    controller.updateRolePermissions("1", request);

    verify(aclFacade).updateRolePermissions("1", request);
  }

  @Test
  @DisplayName("deleteRole：委托给 facade")
  void deleteRole_delegates() {
    controller.deleteRole("1");

    verify(aclFacade).deleteRole("1");
  }

  @Test
  @DisplayName("listRoles：委托给 facade")
  void listRoles_delegates() {
    RoleResponse role =
        new RoleResponse("1", "admin", "Admin role", "30", false, false, null, Set.of());
    when(aclFacade.listRoles()).thenReturn(List.of(role));

    var result = controller.listRoles();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).id()).isEqualTo("1");
    verify(aclFacade).listRoles();
  }

  @Test
  @DisplayName("evictAllCacheEndpoint：调用缓存服务")
  void evictAllCacheEndpoint_delegates() {
    controller.evictAllCacheEndpoint();

    verify(aclCacheService).evictAllForCurrentTenant();
  }

  @Test
  @DisplayName("POST /api/acl/grant - subjectId 旧 Long 数字串 → 400 (Bean Validation)")
  void grant_subjectIdLegacyNumberString_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/grant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"100","roleId":"%s"}
                    """
                        .formatted(NANO_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/grant - subjectId 长度 20（差一位）→ 400 (Bean Validation)")
  void grant_subjectIdWrongLength_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/grant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}
                    """
                        .formatted("x".repeat(20), NANO_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/grant - subjectId 含非法字符 → 400 (Bean Validation)")
  void grant_subjectIdIllegalChar_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/grant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s$","roleId":"%s"}
                    """
                        .formatted("x".repeat(20), NANO_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/grant - scopeResourceId 非 0 且非 21 位 → 400 (Bean Validation)")
  void grant_scopeResourceIdInvalid_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/grant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"IAM_TEAM","scopeResourceId":"abc",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}
                    """
                        .formatted(NANO_ID, NANO_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/grant - roleId 长度 22 → 400 (Bean Validation)")
  void grant_roleIdWrongLength_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/grant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}
                    """
                        .formatted(NANO_ID, "x".repeat(22))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/grant - resourceId 长度 22（超 {1,21} 上界）→ 400 (Bean Validation)")
  void grant_resourceIdTooLong_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/grant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"%s",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}
                    """
                        .formatted("x".repeat(22), NANO_ID, NANO_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/grant - 全合法 nanoID → 204（校验不误杀）")
  void grant_validNanoIds_returns204() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/grant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"IAM_TEAM","scopeResourceId":"%s",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}
                    """
                        .formatted(NANO_ID, NANO_ID, NANO_ID)))
        .andExpect(status().isNoContent());

    ArgumentCaptor<AclGrantRequest> grantCaptor = ArgumentCaptor.forClass(AclGrantRequest.class);
    verify(aclFacade).grant(grantCaptor.capture());
    AclGrantRequest granted = grantCaptor.getValue();
    assertThat(granted.scopeResourceType()).isEqualTo("IAM_TEAM");
    assertThat(granted.scopeResourceId()).isEqualTo(NANO_ID);
    assertThat(granted.resourceType()).isEqualTo("KB_CATEGORY");
    assertThat(granted.resourceId()).isEqualTo("1");
    assertThat(granted.subjectType()).isEqualTo("USER");
    assertThat(granted.subjectId()).isEqualTo(NANO_ID);
    assertThat(granted.roleId()).isEqualTo(NANO_ID);
  }

  @Test
  @DisplayName("POST /api/acl/deny - subjectId 旧 Long 数字串 → 400 (Bean Validation)")
  void deny_subjectIdLegacyNumberString_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/deny")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"100"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/deny - subjectId 长度 20（差一位）→ 400 (Bean Validation)")
  void deny_subjectIdWrongLength_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/deny")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s"}
                    """
                        .formatted("x".repeat(20))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/deny - 全合法 nanoID → 204（校验不误杀）")
  void deny_validNanoIds_returns204() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/deny")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s"}
                    """
                        .formatted(NANO_ID)))
        .andExpect(status().isNoContent());

    ArgumentCaptor<AclDenyRequest> denyCaptor = ArgumentCaptor.forClass(AclDenyRequest.class);
    verify(aclFacade).deny(denyCaptor.capture());
    AclDenyRequest denied = denyCaptor.getValue();
    assertThat(denied.scopeResourceType()).isEqualTo("NONE");
    assertThat(denied.scopeResourceId()).isEqualTo("0");
    assertThat(denied.resourceType()).isEqualTo("KB_CATEGORY");
    assertThat(denied.resourceId()).isEqualTo("1");
    assertThat(denied.subjectType()).isEqualTo("USER");
    assertThat(denied.subjectId()).isEqualTo(NANO_ID);
  }

  @Test
  @DisplayName("POST /api/acl/batch - 操作项 subjectId 旧 Long 数字串 → 400 (级联 @Valid)")
  void batch_operationItemLegacyNumberString_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"operations":[{"operation":"grant",
                     "scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"100","roleId":"%s"}]}
                    """
                        .formatted(NANO_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/batch - 操作项 subjectId 长度 20（差一位）→ 400 (级联 @Valid)")
  void batch_operationItemSubjectIdWrongLength_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"operations":[{"operation":"grant",
                     "scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}]}
                    """
                        .formatted("x".repeat(20), NANO_ID)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/batch - 操作项 roleId 长度 22（超上界）→ 400 (级联 @Valid)")
  void batch_operationItemRoleIdWrongLength_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"operations":[{"operation":"grant",
                     "scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}]}
                    """
                        .formatted(NANO_ID, "x".repeat(22))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/acl/batch - 全合法 nanoID → 204（校验不误杀）")
  void batch_validNanoIds_returns204() throws Exception {
    mockMvc
        .perform(
            post("/api/acl/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"operations":[{"operation":"grant",
                     "scopeResourceType":"NONE","scopeResourceId":"0",
                     "resourceType":"KB_CATEGORY","resourceId":"1",
                     "subjectType":"USER","subjectId":"%s","roleId":"%s"}]}
                    """
                        .formatted(NANO_ID, NANO_ID)))
        .andExpect(status().isNoContent());

    ArgumentCaptor<AclBatchRequest> batchCaptor = ArgumentCaptor.forClass(AclBatchRequest.class);
    verify(aclFacade).batch(batchCaptor.capture());
    assertThat(batchCaptor.getValue().operations()).hasSize(1);
    var op = batchCaptor.getValue().operations().get(0);
    assertThat(op.operation()).isEqualTo("grant");
    assertThat(op.scopeResourceType()).isEqualTo("NONE");
    assertThat(op.scopeResourceId()).isEqualTo("0");
    assertThat(op.resourceType()).isEqualTo("KB_CATEGORY");
    assertThat(op.resourceId()).isEqualTo("1");
    assertThat(op.subjectType()).isEqualTo("USER");
    assertThat(op.subjectId()).isEqualTo(NANO_ID);
    assertThat(op.roleId()).isEqualTo(NANO_ID);
  }
}
