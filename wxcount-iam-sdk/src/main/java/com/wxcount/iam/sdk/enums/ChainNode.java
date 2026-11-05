/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.enums;

public record ChainNode(
    String scopeResourceType, String scopeResourceId, String resourceType, String resourceId) {

  public static final String SCOPE_NONE = "NONE";

  public static final String SCOPE_TEAM = "IAM_TEAM";

  public static final String TYPE_ANCHOR_ID = "0";

  public static ChainNode instance(String resourceType, String resourceId) {
    return new ChainNode(SCOPE_NONE, TYPE_ANCHOR_ID, resourceType, resourceId);
  }

  public static ChainNode scoped(String teamId, String resourceType) {
    return new ChainNode(SCOPE_TEAM, teamId, resourceType, TYPE_ANCHOR_ID);
  }
}
