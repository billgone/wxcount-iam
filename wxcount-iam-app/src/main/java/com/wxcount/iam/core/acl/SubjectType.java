/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.error.IamErrorCode;

public enum SubjectType {
  USER,
  TEAM,
  CLIENT;

  public static SubjectType fromString(String code) {
    for (SubjectType t : values()) {
      if (t.name().equals(code)) {
        return t;
      }
    }
    throw new SystemException(
        IamErrorCode.FIELD_DRIFT_DETECTED, "Unknown subject_type value: " + code);
  }
}
