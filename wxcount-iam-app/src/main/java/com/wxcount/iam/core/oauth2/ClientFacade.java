/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2;

import com.wxcount.iam.sdk.api.iam.Oauth2ClientApi;
import com.wxcount.iam.sdk.dto.iam.client.ClientListResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientFacade implements Oauth2ClientApi {

  private final ClientAdminService clientAdminService;

  public ClientFacade(ClientAdminService clientAdminService) {
    this.clientAdminService = clientAdminService;
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<ClientListResponse> listClients() {
    return clientAdminService.listClients();
  }
}
