/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.framework.iam.event;

import com.wxcount.framework.tenant.TenantContext;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class TenantPublishScope {

  private TenantPublishScope() {}

  public static void withTenant(
      TenantContext tenantContext, String tenantCode, Runnable publishAction) {
    tenantContext.setCurrentTenantCode(tenantCode);
    boolean clearDeferred = false;
    try {
      publishAction.run();
      if (TransactionSynchronizationManager.isActualTransactionActive()) {

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
              @Override
              public void afterCompletion(int status) {
                tenantContext.clear();
              }
            });
        clearDeferred = true;
      }
    } finally {
      if (!clearDeferred) {
        tenantContext.clear();
      }
    }
  }
}
