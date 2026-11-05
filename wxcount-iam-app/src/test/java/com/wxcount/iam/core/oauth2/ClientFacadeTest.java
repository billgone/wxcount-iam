/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2;

import com.wxcount.iam.sdk.dto.iam.client.ClientListResponse;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientFacadeTest {

  @Mock ClientAdminService clientAdminService;

  @InjectMocks ClientFacade facade;

  @Test
  @DisplayName("listClients：委托给 ClientAdminService")
  void listClients_delegates() {
    ClientListResponse client =
        new ClientListResponse(
            "1", "client1", "Client 1", com.wxcount.iam.sdk.enums.AccountStatus.ACTIVE);
    when(clientAdminService.listClients()).thenReturn(List.of(client));

    var result = facade.listClients();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).clientId()).isEqualTo("client1");
    verify(clientAdminService).listClients();
  }
}
