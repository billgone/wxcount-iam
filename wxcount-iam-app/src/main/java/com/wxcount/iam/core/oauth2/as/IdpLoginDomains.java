/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

public final class IdpLoginDomains {

  public static final String PLATFORM_TENANT_CODE = "__platform__";

  public static final String PLATFORM_USERNAME_PREFIX =
      PLATFORM_TENANT_CODE + IamUserDetailsService.TENANT_SEPARATOR;

  public static final String PLATFORM_PRINCIPAL_PREFIX = "platform:";

  public static final String PLATFORM_ADMIN_ROLE = "PLATFORM_ADMIN";

  public static final String ADMIN_ID_CLAIM = "admin_id";

  public static boolean isPlatformPrincipal(String principalName) {
    return principalName != null && principalName.startsWith(PLATFORM_PRINCIPAL_PREFIX);
  }

  public static String platformAdminUsername(String principalName) {
    return principalName.substring(PLATFORM_PRINCIPAL_PREFIX.length());
  }

  private IdpLoginDomains() {}
}
