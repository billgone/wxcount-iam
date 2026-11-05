/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2;

import com.wxcount.iam.sdk.api.iam.Oauth2ClientApi;
import com.wxcount.iam.sdk.dto.iam.client.ClientListResponse;
import com.wxcount.iam.sdk.enums.AccountStatus;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClientController 单元测试")
class ClientControllerTest {

  private MockMvc mockMvc;

  @Mock private Oauth2ClientApi oauth2ClientApi;

  @InjectMocks private ClientController controller;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  @DisplayName("GET /api/iam/oauth2/clients → 200 返回客户端列表")
  void listClients_200() throws Exception {
    ClientListResponse response =
        new ClientListResponse("1", "client1", "My Client", AccountStatus.ACTIVE);
    when(oauth2ClientApi.listClients()).thenReturn(List.of(response));

    mockMvc
        .perform(get("/api/iam/oauth2-clients"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].clientId").value("client1"));
  }

  @Test
  @DisplayName("listClients：委托给 Oauth2ClientApi")
  void listClients_delegates() {
    List<ClientListResponse> expected =
        List.of(new ClientListResponse("1", "c1", "Client 1", AccountStatus.ACTIVE));
    when(oauth2ClientApi.listClients()).thenReturn(expected);

    List<ClientListResponse> result = controller.listClients();

    org.assertj.core.api.Assertions.assertThat(result).hasSize(1);
    org.mockito.Mockito.verify(oauth2ClientApi).listClients();
  }
}
