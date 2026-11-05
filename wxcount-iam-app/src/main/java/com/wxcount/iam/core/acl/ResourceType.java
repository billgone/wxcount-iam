/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.error.IamErrorCode;

public enum ResourceType {
  IAM_USER,
  IAM_TEAM,
  IAM_POSITION,
  IAM_ROLE,
  KB_CATEGORY,
  SYS_CONFIG,
  OAUTH2_CLIENT;

  public static ResourceType fromString(String code) {
    for (ResourceType t : values()) {
      if (t.name().equals(code)) {
        return t;
      }
    }
    throw new SystemException(
        IamErrorCode.FIELD_DRIFT_DETECTED, "Unknown resource_type value: " + code);
  }
}
