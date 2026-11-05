/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.common.error.StandardErrorCode;

public enum PlatformErrorCode implements StandardErrorCode {

  PROVISIONING_REQUEST_DRIFT_DETECTED("PLT", 5001, "plt.provisioning_request.drift_detected", 503),

  TENANT_CODE_ALREADY_EXISTS("PLT", 5002, "plt.tenant_code.already_exists", 409),

  PROVISIONING_REQUEST_NOT_FOUND("PLT", 5003, "plt.provisioning_request.not_found", 404),

  PROVISIONING_REQUEST_INVALID_STATUS("PLT", 5004, "plt.provisioning_request.invalid_status", 400),

  ES_INDEX_CREATE_FAILED("PLT", 5005, "plt.es_index.create_failed", 500),

  HATCHET_TENANT_CREATE_FAILED("PLT", 5006, "plt.hatchet_tenant.create_failed", 500),

  MINIO_BUCKET_CREATE_FAILED("PLT", 5007, "plt.minio_bucket.create_failed", 500),

  PROVISIONING_REQUEST_OPEN_EXISTS("PLT", 5008, "plt.provisioning_request.open_exists", 409),

  ADMIN_NOT_FOUND("PLT", 5012, "plt.admin.not_found", 401),

  INVALID_PASSWORD("PLT", 5013, "plt.admin.invalid_password", 401),

  MFA_REQUIRED("PLT", 5014, "plt.admin.mfa_required", 401),

  INVALID_TOTP_CODE("PLT", 5015, "plt.admin.invalid_totp_code", 401),

  PASSWORD_WEAK("PLT", 5018, "plt.admin.password_weak", 400),

  RECOVERY_CODE_INVALID("PLT", 5019, "plt.admin.recovery_code_invalid", 401),

  TOTP_ALREADY_BOUND("PLT", 5020, "plt.admin.totp_already_bound", 409),

  ADMIN_USERNAME_CONFLICT("PLT", 5030, "plt.admin.username_conflict", 409),

  ADMIN_EMAIL_CONFLICT("PLT", 5031, "plt.admin.email_conflict", 409),

  ADMIN_TARGET_NOT_FOUND("PLT", 5032, "plt.admin.not_found", 404),

  CANNOT_DISABLE_SELF("PLT", 5033, "plt.admin.cannot_disable_self", 400),

  ROLE_REQUIRED_SUPER("PLT", 5034, "plt.admin.role_required_super", 403),

  APPROVER_SAME_AS_REQUESTER("PLT", 5035, "plt.prov.approver_same_as_requester", 403),

  ROLE_REQUIRED_ADMIN("PLT", 5036, "plt.admin.role_required_admin", 403),

  ADMIN_ID_CLAIM_MISSING("PLT", 5037, "plt.admin.admin_id_claim_missing", 401),

  TENANT_NOT_FOUND("PLT", 5038, "plt.tenant.not_found", 404),

  TENANT_STATUS_INVALID("PLT", 5039, "plt.tenant.status_invalid", 409),

  DEPROVISION_REPORT_INVALID("PLT", 5040, "plt.deprovision.report_invalid", 400),

  DEPROVISION_REQUEST_NOT_FOUND("PLT", 5041, "plt.deprovision.request_not_found", 404),

  PROVISIONING_BUSINESS_STATUS_INVALID(
      "PLT", 5042, "plt.provisioning.business_status_invalid", 400),

  PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID(
      "PLT", 5043, "plt.provisioning.business_request_type_invalid", 400),

  OAUTH2_CLIENT_TENANT_MISMATCH("PLT", 5044, "plt.oauth2_client.tenant_mismatch", 409);

  private final String modulePrefix;
  private final int sequence;
  private final String messageKey;
  private final int httpStatus;

  PlatformErrorCode(String modulePrefix, int sequence, String messageKey, int httpStatus) {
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
    for (PlatformErrorCode c : values()) {
      ErrorCodeRegistry.register(c);
    }
  }
}
