/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.facade;

import com.wxcount.iam.platform.service.OAuth2ClientManagementService;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OAuth2ClientManagementFacade {

  private final OAuth2ClientManagementService managementService;

  public OAuth2ClientManagementFacade(OAuth2ClientManagementService managementService) {
    this.managementService = managementService;
  }

  @Transactional("iamTransactionManager")
  public OAuth2ClientManagementService.UpsertOutcome upsert(
      String tenantCode,
      String clientId,
      String clientSecret,
      List<String> scopes,
      List<String> grantTypes,
      Long accessTokenTtlSeconds) {
    return managementService.upsert(
        tenantCode, clientId, clientSecret, scopes, grantTypes, accessTokenTtlSeconds);
  }
}
