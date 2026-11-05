/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2;

import com.wxcount.iam.sdk.api.iam.Oauth2ClientApi;
import com.wxcount.iam.sdk.dto.iam.client.ClientListResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ClientController implements Oauth2ClientApi {

  private static final String ROOT_CLIENT_VIEW =
      "@aclAuthz.hasOnRoot('OAUTH2_CLIENT_VIEW', T(com.wxcount.iam.core.acl.ResourceType).OAUTH2_CLIENT)";

  private final Oauth2ClientApi oauth2ClientApi;

  public ClientController(Oauth2ClientApi oauth2ClientApi) {
    this.oauth2ClientApi = oauth2ClientApi;
  }

  @Override
  public List<ClientListResponse> listClients() {
    return oauth2ClientApi.listClients();
  }

  @Operation(operationId = "listOauth2Clients")
  @GetMapping(value = "/api/iam/oauth2-clients", produces = MediaType.APPLICATION_JSON_VALUE)
  @PreAuthorize(ROOT_CLIENT_VIEW)
  public List<ClientListResponse> listClientsEndpoint() {
    return listClients();
  }
}
