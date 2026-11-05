/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.common.error.StandardErrorCode;

public enum PositionErrorCode implements StandardErrorCode {
  NOT_FOUND("POS", 4001, "position.not_found", 404),
  CODE_CONFLICT("POS", 4002, "position.code_conflict", 409),
  IN_USE("POS", 4003, "position.in_use", 409),
  NAME_CONFLICT("POS", 4004, "position.name_conflict", 409);

  private final String modulePrefix;

  private final int sequence;

  private final String messageKey;

  private final int httpStatus;

  PositionErrorCode(String modulePrefix, int sequence, String messageKey, int httpStatus) {
    this.modulePrefix = modulePrefix;
    this.sequence = sequence;
    this.messageKey = messageKey;
    this.httpStatus = httpStatus;
  }

  @Override
  public String modulePrefix() {
    return modulePrefix;
  }

  @Override
  public int sequence() {
    return sequence;
  }

  @Override
  public String messageKey() {
    return messageKey;
  }

  @Override
  public int httpStatus() {
    return httpStatus;
  }

  static {
    for (PositionErrorCode c : values()) {
      ErrorCodeRegistry.register(c);
    }
  }
}
