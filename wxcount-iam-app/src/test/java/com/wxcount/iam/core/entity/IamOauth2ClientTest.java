/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IamOauth2ClientTest {

  @Test
  @DisplayName(
      "字段 accessors 往返（tenantId/clientId/clientSecretHash/clientName/scopes/status/ownerTeamId）")
  void accessorsRoundTrip() {
    IamOauth2Client client = new IamOauth2Client();
    client.setTenantId("guolian");
    client.setClientId("guolian.random123");
    client.setClientSecretHash("{noop}secret");
    client.setClientName("it client");
    client.setScopes(List.of("openid", "profile"));
    client.setOwnerTeamId("1");

    assertEquals("guolian", client.getTenantId());
    assertEquals("guolian.random123", client.getClientId());
    assertEquals("{noop}secret", client.getClientSecretHash());
    assertEquals("it client", client.getClientName());
    assertEquals(List.of("openid", "profile"), client.getScopes());
    assertEquals("1", client.getOwnerTeamId());
    assertTrue(client.getScopes().contains("openid"));
  }
}
