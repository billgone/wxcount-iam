/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

public interface PlatformAdminClaimsSource {

  PlatformAdminClaimValues claimValues(String adminUsername);

  record PlatformAdminClaimValues(String roleName, long adminId) {}
}
