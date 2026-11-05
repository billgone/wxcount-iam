/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web;

import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.web.FrameworkExceptionProperties;
import com.wxcount.framework.web.GlobalExceptionHandler;
import com.wxcount.iam.platform.auth.PltAdminJwtSupport;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.service.ProvisioningFacade;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProvisioningController additional tests")
class ProvisioningControllerAdditionalTest {

  private MockMvc mockMvc;

  @Mock private ProvisioningFacade provisioningFacade;
  @Mock private TenantContext tenantContext;

  private ProvisioningController controller;

  @BeforeEach
  void setUp() {
    controller = new ProvisioningController(provisioningFacade, new PltAdminJwtSupport());
    FrameworkExceptionProperties props = new FrameworkExceptionProperties();
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)

            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .setControllerAdvice(
                new GlobalExceptionHandler(JacksonHelper.DEFAULT, props, tenantContext, null))
            .build();
  }

  private static RequestPostProcessor authentication(
      org.springframework.security.core.Authentication authentication) {
    return request -> {
      SecurityContextHolder.getContext().setAuthentication(authentication);
      return request;
    };
  }

  @org.junit.jupiter.api.AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  private static JwtAuthenticationToken platformToken(Long adminId, String role) {
    Jwt.Builder builder =
        Jwt.withTokenValue("test-token")
            .header("alg", "RS256")
            .subject("platform:it-admin")
            .claim("tenant", "")
            .claim("roles", List.of("PLATFORM_ADMIN", role));
    if (adminId != null) {
      builder.claim("admin_id", adminId);
    }
    return new JwtAuthenticationToken(builder.build(), AuthorityUtils.NO_AUTHORITIES);
  }

  @Test
  @DisplayName("GET /{id} → 200 + 单个 request")
  void get_success() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setTenantCode("guolian");
    request.setRequestType(RequestType.CREATE_TENANT);
    request.setStatus(Status.PENDING);
    when(provisioningFacade.getProvisioningRequest(1L)).thenReturn(request);

    mockMvc
        .perform(get("/api/platform/provisioning/requests/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tenantCode").value("guolian"))
        .andExpect(jsonPath("$.status").value("pending"));
  }

  @Test
  @DisplayName("GET / → 200 + 列表（无过滤）")
  void list_noFilter() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setTenantCode("guolian");
    request.setRequestType(RequestType.CREATE_TENANT);
    request.setStatus(Status.PENDING);
    when(provisioningFacade.listProvisioningRequests(null, null)).thenReturn(List.of(request));

    mockMvc
        .perform(get("/api/platform/provisioning/requests"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].tenantCode").value("guolian"));
  }

  @Test
  @DisplayName("GET /?status=PENDING → 200 + 按状态过滤")
  void list_byStatus() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setStatus(Status.PENDING);
    when(provisioningFacade.listProvisioningRequests(Status.PENDING, null))
        .thenReturn(List.of(request));

    mockMvc
        .perform(get("/api/platform/provisioning/requests").param("status", "PENDING"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  @DisplayName("PUT /{id}/approve → 200 + approved request（署名从 token admin_id 取，非请求体自报）")
  void approve_success() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setTenantCode("guolian");
    request.setStatus(Status.APPROVED);
    request.setProcessedByAdminId(2L);
    when(provisioningFacade.approveProvisioningRequest(1L, 2L)).thenReturn(request);

    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/approve")
                .with(authentication(platformToken(2L, "ADMIN"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("approved"))
        .andExpect(jsonPath("$.processedByAdminId").value(2));
  }

  @Test
  @DisplayName("PUT /{id}/approve → SUPER_ADMIN 角色可审批")
  void approve_superAdminRole_ok() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setStatus(Status.APPROVED);
    request.setProcessedByAdminId(2L);
    when(provisioningFacade.approveProvisioningRequest(1L, 2L)).thenReturn(request);

    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/approve")
                .with(authentication(platformToken(2L, "SUPER_ADMIN"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("approved"));
  }

  @Test
  @DisplayName("PUT /{id}/approve → OPERATOR 角色（仅可建单）→ 403 PLT-5036")
  void approve_operatorRole_forbidden() throws Exception {
    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/approve")
                .with(authentication(platformToken(7L, "OPERATOR"))))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("PLT-5036"));
    verify(provisioningFacade, never()).approveProvisioningRequest(any(), anyLong());
  }

  @Test
  @DisplayName("PUT /{id}/approve → token 缺 admin_id claim（存量 token）→ 401 PLT-5037")
  void approve_adminIdClaimMissing_returns401() throws Exception {
    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/approve")
                .with(authentication(platformToken(null, "ADMIN"))))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("PLT-5037"));
    verify(provisioningFacade, never()).approveProvisioningRequest(any(), anyLong());
  }

  @Test
  @DisplayName("PUT /{id}/reject → 200 + rejected request（署名从 token admin_id 取，非请求体自报）")
  void reject_success() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setStatus(Status.REJECTED);
    request.setProcessedByAdminId(2L);
    when(provisioningFacade.rejectProvisioningRequest(1L, 2L, "不满足条件")).thenReturn(request);

    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/reject")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"不满足条件\"}")
                .with(authentication(platformToken(2L, "ADMIN"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("rejected"));
  }

  @Test
  @DisplayName("PUT /{id}/reject → 无请求体（reason=null）+ 署名从 token admin_id 取")
  void reject_noBody_noReason() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setStatus(Status.REJECTED);
    when(provisioningFacade.rejectProvisioningRequest(1L, 2L, null)).thenReturn(request);

    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/reject")
                .with(authentication(platformToken(2L, "ADMIN"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("rejected"));
  }

  @Test
  @DisplayName("PUT /{id}/reject → OPERATOR 角色（仅可建单）→ 403 PLT-5036")
  void reject_operatorRole_forbidden() throws Exception {
    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/reject")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"不满足条件\"}")
                .with(authentication(platformToken(7L, "OPERATOR"))))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("PLT-5036"));
    verify(provisioningFacade, never()).rejectProvisioningRequest(any(), anyLong(), any());
  }

  @Test
  @DisplayName("PUT /{id}/reject → token 缺 admin_id claim（存量 token）→ 401 PLT-5037")
  void reject_adminIdClaimMissing_returns401() throws Exception {
    mockMvc
        .perform(
            put("/api/platform/provisioning/requests/1/reject")
                .with(authentication(platformToken(null, "ADMIN"))))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("PLT-5037"));
    verify(provisioningFacade, never()).rejectProvisioningRequest(any(), anyLong(), any());
  }
}
