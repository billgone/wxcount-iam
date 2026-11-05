/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web;

import com.wxcount.iam.sdk.dto.system.PlatformConfigResponse;
import com.wxcount.iam.sdk.dto.system.PlatformConfigUpdateRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PlatformConfigControllerTest {

  @Mock private com.wxcount.iam.sdk.api.system.PlatformConfigApi platformConfigApi;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    PlatformConfigController controller = new PlatformConfigController(platformConfigApi);
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  @DisplayName("GET /api/system/config/platform → 200 + 列表")
  void listEndpoint_success() throws Exception {
    PlatformConfigResponse response =
        new PlatformConfigResponse(1L, "llm_provider", null, "desc", "2024-01-01T00:00:00Z");
    when(platformConfigApi.list()).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/system/config/platform"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].configKey").value("llm_provider"));
  }

  @Test
  @DisplayName("GET /api/system/config/platform → 空列表")
  void listEndpoint_empty() throws Exception {
    when(platformConfigApi.list()).thenReturn(List.of());

    mockMvc
        .perform(get("/api/system/config/platform"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  @DisplayName("PUT /api/system/config/platform/{key} → 200 + 更新结果")
  void updateEndpoint_success() throws Exception {
    PlatformConfigResponse response =
        new PlatformConfigResponse(1L, "llm_provider", null, "desc", "2024-01-01T00:00:00Z");
    when(platformConfigApi.update("llm_provider", new PlatformConfigUpdateRequest("{}", "desc")))
        .thenReturn(response);

    mockMvc
        .perform(
            put("/api/system/config/platform/llm_provider")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"configValue\":\"{}\",\"description\":\"desc\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.configKey").value("llm_provider"));
  }

  @Test
  @DisplayName("list() 接口方法委托给 api")
  void list_delegates() {
    PlatformConfigResponse response = mock(PlatformConfigResponse.class);
    when(platformConfigApi.list()).thenReturn(List.of(response));

    PlatformConfigController controller = new PlatformConfigController(platformConfigApi);
    List<PlatformConfigResponse> result = controller.list();

    assertEquals(1, result.size());
    verify(platformConfigApi).list();
  }

  @Test
  @DisplayName("update() 接口方法委托给 api")
  void update_delegates() {
    PlatformConfigResponse response = mock(PlatformConfigResponse.class);
    PlatformConfigUpdateRequest request = new PlatformConfigUpdateRequest("{}", "desc");
    when(platformConfigApi.update("llm_provider", request)).thenReturn(response);

    PlatformConfigController controller = new PlatformConfigController(platformConfigApi);
    PlatformConfigResponse result = controller.update("llm_provider", request);

    assertSame(response, result);
    verify(platformConfigApi).update("llm_provider", request);
  }
}
