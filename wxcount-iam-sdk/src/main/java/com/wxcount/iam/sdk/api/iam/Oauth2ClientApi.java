/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.dto.iam.client.ClientListResponse;
import java.util.List;

public interface Oauth2ClientApi {

  List<ClientListResponse> listClients();
}
