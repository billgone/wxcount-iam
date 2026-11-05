/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.event;

import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.sdk.dto.SyncRequestRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SyncRequestService {

  private final EventHub eventHub;

  private final TenantContext tenantContext;

  public SyncRequestService(EventHub eventHub, TenantContext tenantContext) {
    this.eventHub = eventHub;
    this.tenantContext = tenantContext;
  }

  public void requestSync(SyncRequestRequest request) {
    String scope = request.scope();
    if (!SyncRequestRequest.SCOPE_ALL.equals(scope)
        && !SyncRequestRequest.SCOPE_TENANT.equals(scope)) {
      throw new IllegalArgumentException("scope must be all or tenant");
    }
    boolean tenantScoped = SyncRequestRequest.SCOPE_TENANT.equals(scope);
    if (tenantScoped && !StringUtils.hasText(request.tenantCode())) {
      throw new IllegalArgumentException("tenantCode is required when scope=tenant");
    }
    String tenantCode = tenantScoped ? request.tenantCode() : null;

    tenantContext.setCurrentTenantCode(
        tenantScoped ? tenantCode : SyncRequestedEvent.TENANT_PLATFORM);
    try {
      eventHub.publish(new SyncRequestedEvent(scope, tenantCode));
    } finally {
      tenantContext.clear();
    }
  }
}
