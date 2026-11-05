/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.enums;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.error.IamErrorCode;

public enum MfaType {
  NONE("none"),
  TOTP("totp");

  private final String dbValue;

  MfaType(String dbValue) {
    this.dbValue = dbValue;
  }

  public String getDbValue() {
    return dbValue;
  }

  public static MfaType fromDbValue(String dbValue) {
    if (dbValue == null) {
      return null;
    }
    for (MfaType t : values()) {
      if (t.dbValue.equals(dbValue)) {
        return t;
      }
    }
    throw new SystemException(IamErrorCode.FIELD_DRIFT_DETECTED);
  }
}
