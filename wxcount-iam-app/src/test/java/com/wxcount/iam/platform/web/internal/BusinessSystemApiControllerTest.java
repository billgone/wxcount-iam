/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web.internal;

import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.web.FrameworkExceptionProperties;
import com.wxcount.framework.web.GlobalExceptionHandler;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.facade.BusinessSystemApiFacade;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("BusinessSystemApiController status 过滤解析测试")
class BusinessSystemApiControllerTest {

  private MockMvc mockMvc;

  @Mock private BusinessSystemApiFacade businessSystemApiFacade;
  @Mock private TenantContext tenantContext;

  @BeforeEach
  void setUp() {
    BusinessSystemApiController controller =
        new BusinessSystemApiController(businessSystemApiFacade);
    FrameworkExceptionProperties props = new FrameworkExceptionProperties();
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(
                new GlobalExceptionHandler(JacksonHelper.DEFAULT, props, tenantContext, null))
            .build();
  }

  @Test
  @DisplayName("GET /internal/provisioning/requests?status=triggered → 七态全集接受 triggered 档")
  void listProvisioningRequests_statusTriggered_accepted() throws Exception {
    PltProvisioningRequest request = new PltProvisioningRequest();
    request.setId(1L);
    request.setTenantCode("t1");
    request.setRequestType(RequestType.CREATE_TENANT);
    request.setStatus(Status.TRIGGERED);
    when(businessSystemApiFacade.listProvisioningRequestsByTenant("t1", Status.TRIGGERED))
        .thenReturn(List.of(request));

    mockMvc
        .perform(
            get("/internal/provisioning/requests")
                .param("tenantCode", "t1")
                .param("status", "triggered"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].status").value("triggered"));

    verify(businessSystemApiFacade).listProvisioningRequestsByTenant("t1", Status.TRIGGERED);
  }

  @Test
  @DisplayName(
      "GET /internal/provisioning/requests?status=不识值 → 400 SYS-3007，消息列七态合法值清单（含 triggered）")
  void listProvisioningRequests_statusUnknown_400ListsLegalValues() throws Exception {
    mockMvc
        .perform(
            get("/internal/provisioning/requests")
                .param("tenantCode", "t1")
                .param("status", "bogus"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("SYS-3007"))
        .andExpect(
            jsonPath("$.message")
                .value(
                    "unknown provisioning request status filter: bogus (expected one of"
                        + " pending/approved/rejected/in_progress/triggered/completed/failed)"));
    verify(businessSystemApiFacade, never()).listProvisioningRequestsByTenant(any(), any());
  }
}
