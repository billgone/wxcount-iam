/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.system.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.common.error.StandardErrorCode;

public enum SysConfigErrorCode implements StandardErrorCode {

  CONFIG_KEY_NOT_FOUND("SYSCFG", 1001, "sysconfig.config_key.not_found", 404),

  INVALID_CONFIG_VALUE("SYSCFG", 1002, "sysconfig.config_value.invalid", 400),

  CONFIG_VALUE_PARSE_ERROR("SYSCFG", 1003, "sysconfig.config_value.parse_error", 500),

  PROVISIONING_PLT_CONFIG_EMPTY("SYSCFG", 1004, "sysconfig.provisioning.plt_config_empty", 500);

  private final String modulePrefix;
  private final int sequence;
  private final String messageKey;
  private final int httpStatus;

  SysConfigErrorCode(String modulePrefix, int sequence, String messageKey, int httpStatus) {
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
    for (SysConfigErrorCode c : values()) {
      ErrorCodeRegistry.register(c);
    }
  }
}
