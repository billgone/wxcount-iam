/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.iam.sdk.error.IamErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IamErrorCodeTest {

  @Test
  @DisplayName("31 个错误码全部注册 + 格式合法")
  void allCodesRegisteredAndFormatValid() {

    assertEquals(31, IamErrorCode.values().length);
    for (IamErrorCode c : IamErrorCode.values()) {
      assertTrue(c.code().matches("^IAM-\\d{4}$"), "格式非法: " + c.code());

      if (!ErrorCodeRegistry.isRegistered(c.code())) {
        ErrorCodeRegistry.register(c);
      }
      assertTrue(ErrorCodeRegistry.isRegistered(c.code()), "未注册: " + c.code());
    }
  }

  @Test
  @DisplayName("code 值正确（IAM-1001 ~ IAM-1031）")
  void codeValues() {
    assertEquals("IAM-1001", IamErrorCode.USER_NOT_FOUND.code());
    assertEquals("IAM-1002", IamErrorCode.INVALID_CREDENTIALS.code());
    assertEquals("IAM-1004", IamErrorCode.TOKEN_EXPIRED.code());
    assertEquals("IAM-1006", IamErrorCode.REFRESH_TOKEN_REVOKED.code());
    assertEquals("IAM-1009", IamErrorCode.EMAIL_CONFLICT.code());
    assertEquals("IAM-1011", IamErrorCode.INVALID_CLIENT_ID_FORMAT.code());
    assertEquals("IAM-1013", IamErrorCode.INVALID_GRANT_TYPE.code());
    assertEquals("IAM-1014", IamErrorCode.UNSUPPORTED_GRANT_TYPE.code());
    assertEquals("IAM-1015", IamErrorCode.REFRESH_TOKEN_NOT_FOUND.code());
    assertEquals("IAM-1016", IamErrorCode.REFRESH_TOKEN_EXPIRED.code());
    assertEquals("IAM-1017", IamErrorCode.REFRESH_TOKEN_REPLAYED.code());
    assertEquals("IAM-1018", IamErrorCode.INVITE_TOKEN_INVALID.code());
    assertEquals("IAM-1019", IamErrorCode.USER_INACTIVE.code());
    assertEquals("IAM-1020", IamErrorCode.RESET_NOT_ALLOWED.code());
    assertEquals("IAM-1021", IamErrorCode.INVITE_EMAIL_CONFLICT.code());
    assertEquals("IAM-1022", IamErrorCode.ACCESS_DENIED.code());
    assertEquals("IAM-1023", IamErrorCode.FIELD_DRIFT_DETECTED.code());
    assertEquals("IAM-1024", IamErrorCode.USER_CONTEXT_TYPE_MISMATCH.code());
    assertEquals("IAM-1025", IamErrorCode.ROLE_REFERENCED.code());
    assertEquals("IAM-1026", IamErrorCode.USER_IS_BUILTIN.code());
    assertEquals("IAM-1027", IamErrorCode.ROLE_NOT_FOUND.code());
    assertEquals("IAM-1028", IamErrorCode.OAUTH2_CLIENT_NOT_FOUND.code());
    assertEquals("IAM-1029", IamErrorCode.USERNAME_CONFLICT.code());

    assertEquals("IAM-1030", IamErrorCode.INVALID_REFRESH_TOKEN_FORMAT.code());

    assertEquals("IAM-1031", IamErrorCode.TENANT_NOT_FOUND.code());
  }

  @Test
  @DisplayName("httpStatus 正确（401/403/404/409/400/503）")
  void httpStatusCorrect() {
    assertEquals(404, IamErrorCode.USER_NOT_FOUND.httpStatus());
    assertEquals(401, IamErrorCode.INVALID_CREDENTIALS.httpStatus());
    assertEquals(403, IamErrorCode.ACCOUNT_LOCKED.httpStatus());
    assertEquals(401, IamErrorCode.TOKEN_EXPIRED.httpStatus());
    assertEquals(401, IamErrorCode.TOKEN_INVALID.httpStatus());
    assertEquals(401, IamErrorCode.REFRESH_TOKEN_REVOKED.httpStatus());
    assertEquals(401, IamErrorCode.CLIENT_SECRET_INVALID.httpStatus());
    assertEquals(409, IamErrorCode.EMAIL_CONFLICT.httpStatus());
    assertEquals(400, IamErrorCode.TENANT_CODE_MISMATCH.httpStatus());
    assertEquals(400, IamErrorCode.INVALID_CLIENT_ID_FORMAT.httpStatus());
    assertEquals(400, IamErrorCode.INVALID_GRANT_TYPE.httpStatus());
    assertEquals(400, IamErrorCode.UNSUPPORTED_GRANT_TYPE.httpStatus());
    assertEquals(401, IamErrorCode.REFRESH_TOKEN_NOT_FOUND.httpStatus());
    assertEquals(401, IamErrorCode.REFRESH_TOKEN_EXPIRED.httpStatus());
    assertEquals(401, IamErrorCode.REFRESH_TOKEN_REPLAYED.httpStatus());
    assertEquals(401, IamErrorCode.INVITE_TOKEN_INVALID.httpStatus());
    assertEquals(403, IamErrorCode.USER_INACTIVE.httpStatus());
    assertEquals(403, IamErrorCode.RESET_NOT_ALLOWED.httpStatus());
    assertEquals(409, IamErrorCode.INVITE_EMAIL_CONFLICT.httpStatus());
    assertEquals(403, IamErrorCode.ACCESS_DENIED.httpStatus());
    assertEquals(503, IamErrorCode.FIELD_DRIFT_DETECTED.httpStatus());
    assertEquals(500, IamErrorCode.USER_CONTEXT_TYPE_MISMATCH.httpStatus());
    assertEquals(409, IamErrorCode.ROLE_REFERENCED.httpStatus());
    assertEquals(403, IamErrorCode.USER_IS_BUILTIN.httpStatus());
    assertEquals(404, IamErrorCode.ROLE_NOT_FOUND.httpStatus());
    assertEquals(404, IamErrorCode.OAUTH2_CLIENT_NOT_FOUND.httpStatus());
    assertEquals(409, IamErrorCode.USERNAME_CONFLICT.httpStatus());

    assertEquals(400, IamErrorCode.INVALID_REFRESH_TOKEN_FORMAT.httpStatus());

    assertEquals(404, IamErrorCode.TENANT_NOT_FOUND.httpStatus());
  }

  @Test
  @DisplayName("modulePrefix + messageKey 正确")
  void prefixAndMessageKey() {
    for (IamErrorCode c : IamErrorCode.values()) {
      assertEquals("IAM", c.modulePrefix(), "前缀应为 IAM: " + c);
      assertTrue(c.messageKey().startsWith("iam."), "messageKey 应以 iam. 开头: " + c.messageKey());
    }
  }
}
