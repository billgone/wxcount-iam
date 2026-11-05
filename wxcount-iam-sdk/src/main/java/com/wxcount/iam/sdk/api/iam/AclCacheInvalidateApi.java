/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

public interface AclCacheInvalidateApi {

  void onResourceDeleted(String resourceType, String resourceId);

  void onResourceRestored(String resourceType, String resourceId);

  void onResourceOwnerChainChanged(
      String resourceType, String resourceId, String oldEffectiveTeamId, String newEffectiveTeamId);

  void onResourceInstanceChainChanged(
      String resourceType,
      java.util.Set<String> oldAncestorIds,
      java.util.Set<String> newAncestorIds);

  void onCategoryAclViewChanged();
}
