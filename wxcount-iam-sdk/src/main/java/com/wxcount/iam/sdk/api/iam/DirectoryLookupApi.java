/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.dto.iam.tenant.TenantView;
import com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse;
import java.util.List;

public interface DirectoryLookupApi {

  List<TenantView> listTenants(String bearerToken);

  TenantView findTenant(String bearerToken, String code);

  List<UserDirectoryResponse> findUsers(String bearerToken, String tenantCode, List<String> ids);

  List<UserDirectoryResponse> listUsers(String bearerToken, String tenantCode);
}
