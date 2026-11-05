/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.framework.iam;

import com.wxcount.iam.core.framework.web.UserContext;

public class IamUserContext extends UserContext {

  public IamUserContext(String tenantCode, String userId) {
    super(tenantCode, userId);
  }
}
