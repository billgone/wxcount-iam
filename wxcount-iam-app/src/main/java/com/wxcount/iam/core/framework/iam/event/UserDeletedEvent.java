/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.core.framework.iam.event;

import com.wxcount.framework.event.hub.DomainEvent;
import com.wxcount.framework.event.hub.EventCast;
import com.wxcount.framework.event.hub.EventScope;
import com.wxcount.iam.sdk.event.EventTypes;

@DomainEvent(
    key = EventTypes.USER_DELETED,
    scope = EventScope.CROSS_PROCESS,
    cast = EventCast.MULTICAST,
    durable = false,
    afterCommit = true)
public record UserDeletedEvent(String tenantCode, String userId) {}
