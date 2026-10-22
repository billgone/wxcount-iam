/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.iam.core.oauth2.as.PlatformAdminClaimsSource;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import org.springframework.stereotype.Component;

@Component
public class PltAdminClaimsSource implements PlatformAdminClaimsSource {

  private final PltAdminRepository pltAdminRepository;

  public PltAdminClaimsSource(PltAdminRepository pltAdminRepository) {
    this.pltAdminRepository = pltAdminRepository;
  }

  @Override
  public PlatformAdminClaimValues claimValues(String adminUsername) {
    return pltAdminRepository
        .findByUsername(adminUsername)
        .map(admin -> new PlatformAdminClaimValues(admin.getPltAdminRole().name(), admin.getId()))
        .orElse(null);
  }
}
