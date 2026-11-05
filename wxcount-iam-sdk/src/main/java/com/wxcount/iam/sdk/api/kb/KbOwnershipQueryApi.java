/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.kb;

public interface KbOwnershipQueryApi {

  boolean hasOwnedCategory(String teamId);
}
