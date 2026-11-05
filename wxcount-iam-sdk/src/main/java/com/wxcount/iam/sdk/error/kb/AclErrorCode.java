/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.error.kb;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.common.error.StandardErrorCode;

public enum AclErrorCode implements StandardErrorCode {

  ACL_FORBIDDEN("KB", 2027, "kb.acl.forbidden", 403),

  ACL_SUBJECT_NOT_FOUND("KB", 2028, "kb.acl.subject_not_found", 400),

  ACL_ROLE_INVALID("KB", 2029, "kb.acl.role_invalid", 400),

  ACL_ROLE_CODE_CONFLICT("KB", 2030, "kb.acl.role_code_conflict", 409),

  ACL_ROLE_NAME_CONFLICT("KB", 2031, "kb.acl.role_name_conflict", 409),

  ACL_RESOURCE_NOT_FOUND("KB", 2032, "kb.acl.resource_not_found", 404);

  private final String modulePrefix;

  private final int sequence;

  private final String messageKey;

  private final int httpStatus;

  AclErrorCode(String modulePrefix, int sequence, String messageKey, int httpStatus) {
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
    for (AclErrorCode c : values()) {
      ErrorCodeRegistry.register(c);
    }
  }
}
