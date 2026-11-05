/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.enums;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.sdk.error.IamErrorCode;

public enum AccountType {
  EMAIL("email"),
  PHONE("phone"),
  OIDC("oidc");

  private final String dbValue;

  AccountType(String dbValue) {
    this.dbValue = dbValue;
  }

  public String getDbValue() {
    return dbValue;
  }

  public static AccountType fromDbValue(String dbValue) {
    if (dbValue == null) {
      return null;
    }
    for (AccountType t : values()) {
      if (t.dbValue.equals(dbValue)) {
        return t;
      }
    }
    throw new SystemException(
        IamErrorCode.FIELD_DRIFT_DETECTED, "Unknown iam_account.account_type value: " + dbValue);
  }
}
