/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.framework.web;

@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod")
public abstract class UserContext {

  static final ThreadLocal<UserContext> STORE = new ThreadLocal<>();

  private final String tenantCode;
  private final String userId;

  public UserContext(String tenantCode, String userId) {
    this.tenantCode = tenantCode;
    this.userId = userId;
  }

  public String getTenantCode() {
    return tenantCode;
  }

  public String getUserId() {
    return userId;
  }

  @SuppressWarnings("unchecked")
  public static <T extends UserContext> T get() {
    return (T) STORE.get();
  }

  public static void set(UserContext context) {
    STORE.set(context);
  }

  public static void clear() {
    STORE.remove();
  }
}
