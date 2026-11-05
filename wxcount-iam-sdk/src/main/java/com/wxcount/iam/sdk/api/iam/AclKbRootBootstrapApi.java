/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

public interface AclKbRootBootstrapApi {

  String resolvePrimaryTeamId(String userId);

  void grantCreatorManager(String creatorUserId, String kbRootCategoryId);
}
