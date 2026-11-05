/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltConfigRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TenantDirectoryService {

  private final PltTenantRepository tenantRepository;
  private final PltConfigRepository configRepository;

  public TenantDirectoryService(
      PltTenantRepository tenantRepository, PltConfigRepository configRepository) {
    this.tenantRepository = tenantRepository;
    this.configRepository = configRepository;
  }

  public PltTenant getTenant(String tenantCode) {
    return tenantRepository
        .findByCode(tenantCode)
        .orElseThrow(
            () ->
                new NotFoundException(
                    PlatformErrorCode.TENANT_NOT_FOUND, "tenant not found: code=" + tenantCode));
  }

  public List<PltTenant> listTenants(String status) {
    if (status == null) {
      return tenantRepository.findAll();
    }
    return tenantRepository.findByStatus(status);
  }

  public List<PltConfig> listPlatformConfigs() {
    return configRepository.findAll();
  }
}
