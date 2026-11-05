/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.framework.iam.event;

import com.wxcount.framework.event.hub.DomainEvent;
import com.wxcount.framework.event.hub.EventCast;
import com.wxcount.framework.event.hub.EventScope;

@DomainEvent(
    key = "user.registered",
    scope = EventScope.CROSS_PROCESS,
    cast = EventCast.MULTICAST,
    durable = false,
    afterCommit = true)
public record UserRegisteredEvent(
    String tenantCode, String userId, String email, String username) {}
