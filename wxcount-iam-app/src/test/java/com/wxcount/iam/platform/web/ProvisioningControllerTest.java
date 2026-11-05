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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProvisioningController validation 测试")
class ProvisioningControllerTest {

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
  @DisplayName("POST /api/platform/provisioning/requests - tenantCode 为空 → 400 (Bean Validation)")
  void create_blankTenantCode_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(5L, "ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"","tenantName":"Guolian","requestType":"CREATE_TENANT"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/platform/provisioning/requests - tenantCode 格式非法(大写开头) → 400 (@Pattern)")
  void create_invalidTenantCodePattern_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(5L, "ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"Guolian","tenantName":"Guolian","requestType":"CREATE_TENANT"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/platform/provisioning/requests - tenantCode 格式合法(小写+数字+下划线) → 201")
  void create_validTenantCodePattern_returns201() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(2L);
    request.setTenantCode("abc_123");
    request.setTenantName("ABC");
    request.setRequestType(RequestType.CREATE_TENANT);
    request.setStatus(Status.PENDING);
    request.setRequestedByAdminId(5L);
    when(provisioningFacade.createProvisioningRequest(any(), any(), any(), any(), any()))
        .thenReturn(request);

    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(5L, "ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"abc_123","tenantName":"ABC","requestType":"CREATE_TENANT"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.tenantCode").value("abc_123"))
        .andExpect(jsonPath("$.tenantName").value("ABC"));
  }

  @Test
  @DisplayName("POST /api/platform/provisioning/requests - tenantName 为空 → 400 (Bean Validation)")
  void create_blankTenantName_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(5L, "ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"guolian","tenantName":"","requestType":"CREATE_TENANT"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/platform/provisioning/requests - requestType 为空 → 400 (Bean Validation)")
  void create_nullRequestType_returns400() throws Exception {
    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(5L, "ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"guolian","tenantName":"Guolian"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("WXCOUNT-4000"));
  }

  @Test
  @DisplayName("POST /api/platform/provisioning/requests - 成功创建 → 201 Created")
  void create_success_returns201() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setTenantCode("guolian");
    request.setRequestType(RequestType.CREATE_TENANT);
    request.setStatus(Status.PENDING);
    request.setRequestedByAdminId(5L);

    when(provisioningFacade.createProvisioningRequest(any(), any(), any(), any(), any()))
        .thenReturn(request);

    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(5L, "ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"guolian","tenantName":"Guolian","requestType":"CREATE_TENANT"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1));
  }

  @Test
  @DisplayName(
      "POST /api/platform/provisioning/requests - token 缺 admin_id claim（存量 token）→ 401 PLT-5037")
  void create_adminIdClaimMissing_returns401() throws Exception {
    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(null, "ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"guolian","tenantName":"Guolian","requestType":"CREATE_TENANT"}
                    """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("PLT-5037"));
  }

  @Test
  @DisplayName("POST /api/platform/provisioning/requests - OPERATOR 角色可建单（建单不限角色；审批才限 ADMIN+）")
  void create_operatorRoleAllowed_returns201() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(3L);
    request.setTenantCode("ops_created");
    request.setRequestType(RequestType.CREATE_TENANT);
    request.setStatus(Status.PENDING);
    request.setRequestedByAdminId(42L);
    when(provisioningFacade.createProvisioningRequest(any(), any(), any(), any(), any()))
        .thenReturn(request);

    mockMvc
        .perform(
            post("/api/platform/provisioning/requests")
                .with(authentication(platformToken(42L, "OPERATOR")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"tenantCode":"ops_created","tenantName":"Ops Created","requestType":"CREATE_TENANT"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(3));
  }
}
