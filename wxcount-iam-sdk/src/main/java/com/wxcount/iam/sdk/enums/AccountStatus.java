/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.enums;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.error.IamErrorCode;

public enum AccountStatus {
  ACTIVE("active"),
  INACTIVE("inactive");

  private final String dbValue;

  AccountStatus(String dbValue) {
    this.dbValue = dbValue;
  }

  public String getDbValue() {
    return dbValue;
  }

  public static AccountStatus fromDbValue(String dbValue) {
    if (dbValue == null) {
      return null;
    }
    for (AccountStatus s : values()) {
      if (s.dbValue.equals(dbValue)) {
        return s;
      }
    }
    throw new SystemException(IamErrorCode.FIELD_DRIFT_DETECTED);
  }
}
