/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api;

import com.wxcount.iam.sdk.dto.EventSubscriptionRequest;
import com.wxcount.iam.sdk.dto.EventSubscriptionResponse;

public interface EventSubscriptionApi {

  EventSubscriptionResponse register(EventSubscriptionRequest request);

  void unregister(String callbackUrl);
}
