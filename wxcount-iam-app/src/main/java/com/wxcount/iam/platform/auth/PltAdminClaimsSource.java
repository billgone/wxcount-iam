/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.core.oauth2.as.PlatformAdminClaimsSource;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import com.wxcount.iam.sdk.error.IamErrorCode;
import org.springframework.stereotype.Component;

@Component
public class PltAdminClaimsSource implements PlatformAdminClaimsSource {

  private static final String ACTIVE_STATUS = "active";

  private final PltAdminRepository pltAdminRepository;

  public PltAdminClaimsSource(PltAdminRepository pltAdminRepository) {
    this.pltAdminRepository = pltAdminRepository;
  }

  @Override
  public PlatformAdminClaimValues claimValues(String adminUsername) {
    PltAdmin admin =
        pltAdminRepository
            .findByUsername(adminUsername)
            .orElseThrow(
                () ->
                    new UnauthorizedException(
                        IamErrorCode.TOKEN_INVALID,
                        "platform admin is unavailable for token issuance: " + adminUsername));
    if (!ACTIVE_STATUS.equals(admin.getStatus())) {
      throw new UnauthorizedException(
          IamErrorCode.TOKEN_INVALID,
          "platform admin is not active for token issuance: " + adminUsername);
    }
    return new PlatformAdminClaimValues(admin.getPltAdminRole().name(), admin.getId());
  }
}
