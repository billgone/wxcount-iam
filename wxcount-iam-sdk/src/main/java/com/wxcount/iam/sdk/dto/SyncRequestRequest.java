/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.dto;

public record SyncRequestRequest(String scope, String tenantCode) {

  public static final String SCOPE_ALL = "all";

  public static final String SCOPE_TENANT = "tenant";
}
