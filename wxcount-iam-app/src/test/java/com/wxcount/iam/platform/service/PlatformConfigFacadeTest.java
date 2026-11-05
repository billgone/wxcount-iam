/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.sdk.dto.system.PlatformConfigResponse;
import com.wxcount.iam.sdk.dto.system.PlatformConfigUpdateRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ConditionalOnTenantRouting
class PlatformConfigFacadeTest {

  @Mock private PlatformConfigService platformConfigService;

  private PlatformConfigFacade facade;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    facade = new PlatformConfigFacade(platformConfigService);
  }

  @Test
  @DisplayName("list: 返回配置列表")
  void list_returnsConfigs() {
    PlatformConfigResponse resp = mock(PlatformConfigResponse.class);
    when(platformConfigService.getPlatformConfigs()).thenReturn(List.of(resp));

    List<PlatformConfigResponse> result = facade.list();

    assertEquals(1, result.size());
    verify(platformConfigService).getPlatformConfigs();
  }

  @Test
  @DisplayName("list: 空列表 → 返回空")
  void list_empty() {
    when(platformConfigService.getPlatformConfigs()).thenReturn(List.of());

    List<PlatformConfigResponse> result = facade.list();

    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("update: 成功 → 返回更新后的配置")
  void update_success() {
    PlatformConfigResponse resp = mock(PlatformConfigResponse.class);
    PlatformConfigUpdateRequest request = new PlatformConfigUpdateRequest("{}", "desc");
    when(platformConfigService.updatePlatformConfig("llm_provider", request)).thenReturn(resp);

    PlatformConfigResponse result = facade.update("llm_provider", request);

    assertSame(resp, result);
    verify(platformConfigService).updatePlatformConfig("llm_provider", request);
  }
}
