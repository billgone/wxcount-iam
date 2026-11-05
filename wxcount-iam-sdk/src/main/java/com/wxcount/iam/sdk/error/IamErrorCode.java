/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.common.error.StandardErrorCode;

public enum IamErrorCode implements StandardErrorCode {
  USER_NOT_FOUND("IAM", 1001, "iam.user.not_found", 404),
  INVALID_CREDENTIALS("IAM", 1002, "iam.credentials.invalid", 401),
  ACCOUNT_LOCKED("IAM", 1003, "iam.account.locked", 403),
  TOKEN_EXPIRED("IAM", 1004, "iam.token.expired", 401),
  TOKEN_INVALID("IAM", 1005, "iam.token.invalid", 401),
  REFRESH_TOKEN_REVOKED("IAM", 1006, "iam.refresh_token.revoked", 401),
  CLIENT_NOT_FOUND("IAM", 1007, "iam.client.not_found", 401),
  CLIENT_SECRET_INVALID("IAM", 1008, "iam.client.secret.invalid", 401),
  EMAIL_CONFLICT("IAM", 1009, "iam.email.conflict", 409),
  TENANT_CODE_MISMATCH("IAM", 1010, "iam.tenant_code.mismatch", 400),
  INVALID_CLIENT_ID_FORMAT("IAM", 1011, "iam.client_id.invalid_format", 400),
  REFRESH_TOKEN_NOT_OWNED("IAM", 1012, "iam.refresh_token.not_owned", 403),
  INVALID_GRANT_TYPE("IAM", 1013, "iam.grant_type.invalid", 400),
  UNSUPPORTED_GRANT_TYPE("IAM", 1014, "iam.grant_type.unsupported", 400),
  REFRESH_TOKEN_NOT_FOUND("IAM", 1015, "iam.refresh_token.not_found", 401),
  REFRESH_TOKEN_EXPIRED("IAM", 1016, "iam.refresh_token.expired", 401),
  REFRESH_TOKEN_REPLAYED("IAM", 1017, "iam.refresh_token.replayed", 401),
  INVITE_TOKEN_INVALID("IAM", 1018, "iam.invite_token.invalid", 401),
  USER_INACTIVE("IAM", 1019, "iam.user.inactive", 403),
  RESET_NOT_ALLOWED("IAM", 1020, "iam.reset.not_allowed", 403),
  INVITE_EMAIL_CONFLICT("IAM", 1021, "iam.invite_email.conflict", 409),
  ACCESS_DENIED("IAM", 1022, "iam.access_denied", 403),
  FIELD_DRIFT_DETECTED("IAM", 1023, "iam.field.drift_detected", 503),
  USER_CONTEXT_TYPE_MISMATCH("IAM", 1024, "iam.user_context.type_mismatch", 500),

  ROLE_REFERENCED("IAM", 1025, "iam.role.referenced", 409),

  USER_IS_BUILTIN("IAM", 1026, "iam.user.is_builtin", 403),

  ROLE_NOT_FOUND("IAM", 1027, "iam.role.not_found", 404),

  OAUTH2_CLIENT_NOT_FOUND("IAM", 1028, "iam.oauth2_client.not_found", 404),

  USERNAME_CONFLICT("IAM", 1029, "iam.username.conflict", 409),

  INVALID_REFRESH_TOKEN_FORMAT("IAM", 1030, "iam.refresh_token.invalid_format", 400),

  TENANT_NOT_FOUND("IAM", 1031, "iam.tenant.not_found", 404);

  private final String modulePrefix;

  private final int sequence;

  private final String messageKey;

  private final int httpStatus;

  IamErrorCode(String modulePrefix, int sequence, String messageKey, int httpStatus) {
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
    for (IamErrorCode c : values()) {
      ErrorCodeRegistry.register(c);
    }
  }
}
