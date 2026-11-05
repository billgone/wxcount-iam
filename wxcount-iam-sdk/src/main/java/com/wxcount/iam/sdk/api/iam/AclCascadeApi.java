/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

public interface AclCascadeApi {

  int softDeleteByResource(String resourceType, String resourceId);

  int restoreByResource(String resourceType, String resourceId);
}
