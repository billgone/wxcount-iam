/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.wxcount.framework.event.hub.DomainEvent;
import com.wxcount.framework.event.hub.EventScope;
import com.wxcount.iam.sdk.event.EventTypes;

@DomainEvent(key = EventTypes.SYNC_REQUESTED, scope = EventScope.CROSS_PROCESS)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SyncRequestedEvent(String scope, String tenantCode) {

  public static final String TENANT_PLATFORM = "platform";
}
