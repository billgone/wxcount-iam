/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.sdk.api;

import com.wxcount.iam.sdk.dto.SyncRequestRequest;

public interface SyncRequestApi {

  void requestSync(SyncRequestRequest request);
}
