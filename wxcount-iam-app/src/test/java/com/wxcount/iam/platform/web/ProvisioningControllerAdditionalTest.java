/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.web;

import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.web.FrameworkExceptionProperties;
import com.wxcount.framework.web.GlobalExceptionHandler;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.service.ProvisioningFacade;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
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

  @InjectMocks private ProvisioningController controller;

  @BeforeEach
  void setUp() {
    FrameworkExceptionProperties props = new FrameworkExceptionProperties();
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(
                new GlobalExceptionHandler(JacksonHelper.DEFAULT, props, tenantContext, null))
            .build();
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
  @DisplayName("PUT /{id}/approve → 200 + approved request")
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
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"processedByAdminId\":2}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("approved"))
        .andExpect(jsonPath("$.processedByAdminId").value(2));
  }

  @Test
  @DisplayName("PUT /{id}/approve → adminId=0 时记录警告")
  void approve_adminIdZero() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setStatus(Status.APPROVED);
    when(provisioningFacade.approveProvisioningRequest(1L, 0L)).thenReturn(request);

    mockMvc
        .perform(put("/api/platform/provisioning/requests/1/approve"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("approved"));
  }

  @Test
  @DisplayName("PUT /{id}/reject → 200 + rejected request")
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
                .content("{\"processedByAdminId\":2,\"reason\":\"不满足条件\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("rejected"));
  }

  @Test
  @DisplayName("PUT /{id}/reject → adminId=0 + reason=null")
  void reject_noAdminIdNoReason() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setStatus(Status.REJECTED);
    when(provisioningFacade.rejectProvisioningRequest(1L, 0L, null)).thenReturn(request);

    mockMvc
        .perform(put("/api/platform/provisioning/requests/1/reject"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("rejected"));
  }
}
