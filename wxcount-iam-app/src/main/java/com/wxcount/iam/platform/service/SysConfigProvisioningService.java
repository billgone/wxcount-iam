/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.platform.entity.PltConfig;
import com.wxcount.iam.platform.repository.PltConfigRepository;
import com.wxcount.iam.platform.system.entity.SysConfig;
import com.wxcount.iam.platform.system.error.SysConfigErrorCode;
import com.wxcount.iam.platform.system.repository.SysConfigRepository;
import com.wxcount.iam.platform.system.service.ConfigSource;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnTenantRouting
public class SysConfigProvisioningService {

  private final PltConfigRepository pltConfigRepository;
  private final SysConfigRepository sysConfigRepository;

  public SysConfigProvisioningService(
      PltConfigRepository pltConfigRepository, SysConfigRepository sysConfigRepository) {
    this.pltConfigRepository = pltConfigRepository;
    this.sysConfigRepository = sysConfigRepository;
  }

  public void initFromPlatformDefault() {

    List<PltConfig> platformConfigs = pltConfigRepository.findAll();
    if (platformConfigs.isEmpty()) {
      throw new SystemException(
          SysConfigErrorCode.PROVISIONING_PLT_CONFIG_EMPTY,
          "plt_config is empty, platform default config not seeded");
    }

    for (PltConfig pltConfig : platformConfigs) {
      if (!sysConfigRepository.existsByConfigKey(pltConfig.getConfigKey())) {
        SysConfig sysConfig = new SysConfig();
        sysConfig.setConfigKey(pltConfig.getConfigKey());
        sysConfig.setConfigValue(pltConfig.getConfigValue());
        sysConfig.setSource(ConfigSource.PLATFORM_DEFAULT);
        sysConfig.setDescription(pltConfig.getDescription());
        sysConfigRepository.save(sysConfig);
      }
    }
  }
}
