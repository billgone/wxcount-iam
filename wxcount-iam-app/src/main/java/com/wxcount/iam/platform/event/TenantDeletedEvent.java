/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.event;

import com.wxcount.framework.event.hub.DomainEvent;
import com.wxcount.framework.event.hub.EventCast;
import com.wxcount.framework.event.hub.EventScope;
import com.wxcount.iam.sdk.event.EventTypes;

@DomainEvent(
    key = EventTypes.TENANT_DELETED,
    scope = EventScope.CROSS_PROCESS,
    cast = EventCast.MULTICAST,
    durable = false,
    afterCommit = true)
public record TenantDeletedEvent(String tenantCode, Long deprovisionRequestId) {}
