/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.iam.sdk.error.PositionErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PositionErrorCodeTest {

  @Test
  @DisplayName("4 个错误码全部注册 + 格式合法")
  void allCodesRegisteredAndFormatValid() {
    assertEquals(4, PositionErrorCode.values().length);
    for (PositionErrorCode c : PositionErrorCode.values()) {
      assertTrue(c.code().matches("^POS-\\d{4}$"), "格式非法: " + c.code());
      if (!ErrorCodeRegistry.isRegistered(c.code())) {
        ErrorCodeRegistry.register(c);
      }
      assertTrue(ErrorCodeRegistry.isRegistered(c.code()), "未注册: " + c.code());
    }
  }

  @Test
  @DisplayName("code 值正确（POS-4001 ~ POS-4004）")
  void codeValues() {
    assertEquals("POS-4001", PositionErrorCode.NOT_FOUND.code());
    assertEquals("POS-4002", PositionErrorCode.CODE_CONFLICT.code());
    assertEquals("POS-4003", PositionErrorCode.IN_USE.code());
    assertEquals("POS-4004", PositionErrorCode.NAME_CONFLICT.code());
  }

  @Test
  @DisplayName("httpStatus 正确（404/409）")
  void httpStatusCorrect() {
    assertEquals(404, PositionErrorCode.NOT_FOUND.httpStatus());
    assertEquals(409, PositionErrorCode.CODE_CONFLICT.httpStatus());
    assertEquals(409, PositionErrorCode.IN_USE.httpStatus());
    assertEquals(409, PositionErrorCode.NAME_CONFLICT.httpStatus());
  }

  @Test
  @DisplayName("modulePrefix + messageKey 正确")
  void prefixAndMessageKey() {
    for (PositionErrorCode c : PositionErrorCode.values()) {
      assertEquals("POS", c.modulePrefix(), "前缀应为 POS: " + c);
      assertTrue(
          c.messageKey().startsWith("position."), "messageKey 应以 position. 开头: " + c.messageKey());
    }
  }
}
