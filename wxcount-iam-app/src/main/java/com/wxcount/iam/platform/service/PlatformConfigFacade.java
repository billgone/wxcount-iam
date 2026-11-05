/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.iam.sdk.api.system.PlatformConfigApi;
import com.wxcount.iam.sdk.dto.system.PlatformConfigResponse;
import com.wxcount.iam.sdk.dto.system.PlatformConfigUpdateRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformConfigFacade implements PlatformConfigApi {

  private final PlatformConfigService platformConfigService;

  public PlatformConfigFacade(PlatformConfigService platformConfigService) {
    this.platformConfigService = platformConfigService;
  }

  @Override
  @Transactional(value = "sharedTxManager", readOnly = true)
  public List<PlatformConfigResponse> list() {
    return platformConfigService.getPlatformConfigs();
  }

  @Override
  @Transactional("sharedTxManager")
  public PlatformConfigResponse update(String configKey, PlatformConfigUpdateRequest request) {
    return platformConfigService.updatePlatformConfig(configKey, request);
  }
}
