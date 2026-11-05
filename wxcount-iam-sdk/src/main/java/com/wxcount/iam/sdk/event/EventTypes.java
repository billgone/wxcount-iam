/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.event;

public final class EventTypes {

  public static final String TENANT_PROVISIONED = "tenant.provisioned";

  public static final String TENANT_DISABLED = "tenant.disabled";

  public static final String TENANT_DELETED = "tenant.deleted";

  public static final String ACL_CHANGED = "acl.changed";

  public static final String USER_REGISTERED = "user.registered";

  public static final String USER_DISABLED = "user.disabled";

  public static final String USER_DELETED = "user.deleted";

  public static final String SYNC_REQUESTED = "sync.requested";

  private EventTypes() {}
}
