/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.event;

import com.wxcount.framework.event.hub.DomainEvent;
import com.wxcount.framework.event.hub.EventCast;
import com.wxcount.framework.event.hub.EventScope;
import java.util.Map;
import tools.jackson.databind.JsonNode;

@DomainEvent(
    key = "tenant.provisioned",
    scope = EventScope.CROSS_PROCESS,
    cast = EventCast.MULTICAST,
    durable = false,
    afterCommit = true)
public record TenantProvisionedEvent(
    String tenantCode, Long requestId, Map<String, String> quotaDefaults, JsonNode brandConfig) {}
