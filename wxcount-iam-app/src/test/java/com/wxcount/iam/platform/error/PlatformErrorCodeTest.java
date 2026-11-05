/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.error;

import com.wxcount.common.error.ErrorCodeRegistry;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.common.exception.UnauthorizedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatformErrorCodeTest {

  @Test
  @DisplayName("PLT-5002 TENANT_CODE_ALREADY_EXISTS：409 Conflict")
  void tenantCodeAlreadyExists() {
    assertEquals("PLT", PlatformErrorCode.TENANT_CODE_ALREADY_EXISTS.modulePrefix());
    assertEquals("PLT-5002", PlatformErrorCode.TENANT_CODE_ALREADY_EXISTS.code());
    assertEquals(409, PlatformErrorCode.TENANT_CODE_ALREADY_EXISTS.httpStatus());
    assertEquals(
        "plt.tenant_code.already_exists",
        PlatformErrorCode.TENANT_CODE_ALREADY_EXISTS.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5002"), "PLT-5002 必须在 ErrorCodeRegistry 注册");
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.TENANT_CODE_ALREADY_EXISTS));
  }

  @Test
  @DisplayName("PLT-5003 PROVISIONING_REQUEST_NOT_FOUND：404 Not Found")
  void provisioningRequestNotFound() {
    assertEquals("PLT-5003", PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND.code());
    assertEquals(404, PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND.httpStatus());
    assertEquals(
        "plt.provisioning_request.not_found",
        PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5003"));
    assertDoesNotThrow(
        () -> new BusinessException(PlatformErrorCode.PROVISIONING_REQUEST_NOT_FOUND));
  }

  @Test
  @DisplayName("PLT-5004 PROVISIONING_REQUEST_INVALID_STATUS：400 Bad Request")
  void provisioningRequestInvalidStatus() {
    assertEquals("PLT-5004", PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS.code());
    assertEquals(400, PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS.httpStatus());
    assertEquals(
        "plt.provisioning_request.invalid_status",
        PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5004"));
    assertDoesNotThrow(
        () -> new BusinessException(PlatformErrorCode.PROVISIONING_REQUEST_INVALID_STATUS));
  }

  @Test
  @DisplayName("PLT-5005 ES_INDEX_CREATE_FAILED：500 + 可承载 SystemException")
  void esIndexCreateFailed() {
    assertEquals("PLT-5005", PlatformErrorCode.ES_INDEX_CREATE_FAILED.code());
    assertEquals(500, PlatformErrorCode.ES_INDEX_CREATE_FAILED.httpStatus());
    assertEquals(
        "plt.es_index.create_failed", PlatformErrorCode.ES_INDEX_CREATE_FAILED.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5005"));
    assertDoesNotThrow(() -> new SystemException(PlatformErrorCode.ES_INDEX_CREATE_FAILED));
  }

  @Test
  @DisplayName("PLT-5006 HATCHET_TENANT_CREATE_FAILED：500 + 可承载 SystemException")
  void hatchetTenantCreateFailed() {
    assertEquals("PLT-5006", PlatformErrorCode.HATCHET_TENANT_CREATE_FAILED.code());
    assertEquals(500, PlatformErrorCode.HATCHET_TENANT_CREATE_FAILED.httpStatus());
    assertEquals(
        "plt.hatchet_tenant.create_failed",
        PlatformErrorCode.HATCHET_TENANT_CREATE_FAILED.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5006"));
    assertDoesNotThrow(() -> new SystemException(PlatformErrorCode.HATCHET_TENANT_CREATE_FAILED));
  }

  @Test
  @DisplayName("PLT-5007 MINIO_BUCKET_CREATE_FAILED：500 + 可承载 SystemException")
  void minioBucketCreateFailed() {
    assertEquals("PLT-5007", PlatformErrorCode.MINIO_BUCKET_CREATE_FAILED.code());
    assertEquals(500, PlatformErrorCode.MINIO_BUCKET_CREATE_FAILED.httpStatus());
    assertEquals(
        "plt.minio_bucket.create_failed",
        PlatformErrorCode.MINIO_BUCKET_CREATE_FAILED.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5007"));
    assertDoesNotThrow(() -> new SystemException(PlatformErrorCode.MINIO_BUCKET_CREATE_FAILED));
  }

  @Test
  @DisplayName("PLT-5001 漂移检测保留：503 Service Unavailable")
  void driftDetectedRetained() {
    assertEquals("PLT-5001", PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED.code());
    assertEquals(503, PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED.httpStatus());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5001"));
  }

  @Test
  @DisplayName("PLT-5012 ADMIN_NOT_FOUND：401 Unauthorized")
  void adminNotFound() {
    assertEquals("PLT-5012", PlatformErrorCode.ADMIN_NOT_FOUND.code());
    assertEquals(401, PlatformErrorCode.ADMIN_NOT_FOUND.httpStatus());
    assertEquals("plt.admin.not_found", PlatformErrorCode.ADMIN_NOT_FOUND.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5012"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.ADMIN_NOT_FOUND));
  }

  @Test
  @DisplayName("PLT-5013 INVALID_PASSWORD：401 Unauthorized")
  void invalidPassword() {
    assertEquals("PLT-5013", PlatformErrorCode.INVALID_PASSWORD.code());
    assertEquals(401, PlatformErrorCode.INVALID_PASSWORD.httpStatus());
    assertEquals("plt.admin.invalid_password", PlatformErrorCode.INVALID_PASSWORD.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5013"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.INVALID_PASSWORD));
  }

  @Test
  @DisplayName("PLT-5014 MFA_REQUIRED：401 Unauthorized")
  void mfaRequired() {
    assertEquals("PLT-5014", PlatformErrorCode.MFA_REQUIRED.code());
    assertEquals(401, PlatformErrorCode.MFA_REQUIRED.httpStatus());
    assertEquals("plt.admin.mfa_required", PlatformErrorCode.MFA_REQUIRED.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5014"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.MFA_REQUIRED));
  }

  @Test
  @DisplayName("PLT-5015 INVALID_TOTP_CODE：401 Unauthorized")
  void invalidTotpCode() {
    assertEquals("PLT-5015", PlatformErrorCode.INVALID_TOTP_CODE.code());
    assertEquals(401, PlatformErrorCode.INVALID_TOTP_CODE.httpStatus());
    assertEquals("plt.admin.invalid_totp_code", PlatformErrorCode.INVALID_TOTP_CODE.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5015"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.INVALID_TOTP_CODE));
  }

  @Test
  @DisplayName("PLT-5016 ADMIN_DISABLED 已删除：不再注册（停用拒绝收编进 IdP 登录链 401 防枚举话术）")
  void adminDisabledRemoved() {
    assertTrue(
        !ErrorCodeRegistry.isRegistered("PLT-5016"), "PLT-5016 已随旧登录链删除（M1-P5 Task 3），不得再注册");
  }

  @Test
  @DisplayName("PLT-5018 PASSWORD_WEAK：400 Bad Request")
  void passwordWeak() {
    assertEquals("PLT-5018", PlatformErrorCode.PASSWORD_WEAK.code());
    assertEquals(400, PlatformErrorCode.PASSWORD_WEAK.httpStatus());
    assertEquals("plt.admin.password_weak", PlatformErrorCode.PASSWORD_WEAK.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5018"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.PASSWORD_WEAK));
  }

  @Test
  @DisplayName("PLT-5019 RECOVERY_CODE_INVALID：401 Unauthorized")
  void recoveryCodeInvalid() {
    assertEquals("PLT-5019", PlatformErrorCode.RECOVERY_CODE_INVALID.code());
    assertEquals(401, PlatformErrorCode.RECOVERY_CODE_INVALID.httpStatus());
    assertEquals(
        "plt.admin.recovery_code_invalid", PlatformErrorCode.RECOVERY_CODE_INVALID.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5019"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.RECOVERY_CODE_INVALID));
  }

  @Test
  @DisplayName("PLT-5020 TOTP_ALREADY_BOUND：409 Conflict")
  void totpAlreadyBound() {
    assertEquals("PLT-5020", PlatformErrorCode.TOTP_ALREADY_BOUND.code());
    assertEquals(409, PlatformErrorCode.TOTP_ALREADY_BOUND.httpStatus());
    assertEquals("plt.admin.totp_already_bound", PlatformErrorCode.TOTP_ALREADY_BOUND.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5020"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.TOTP_ALREADY_BOUND));
  }

  @Test
  @DisplayName("PLT-5008 PROVISIONING_REQUEST_OPEN_EXISTS：409 Conflict")
  void provisioningRequestOpenExists() {
    assertEquals("PLT-5008", PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS.code());
    assertEquals(409, PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS.httpStatus());
    assertEquals(
        "plt.provisioning_request.open_exists",
        PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5008"));
    assertDoesNotThrow(
        () -> new BusinessException(PlatformErrorCode.PROVISIONING_REQUEST_OPEN_EXISTS));
  }

  @Test
  @DisplayName("PLT-5030 ADMIN_USERNAME_CONFLICT：409 Conflict")
  void adminUsernameConflict() {
    assertEquals("PLT-5030", PlatformErrorCode.ADMIN_USERNAME_CONFLICT.code());
    assertEquals(409, PlatformErrorCode.ADMIN_USERNAME_CONFLICT.httpStatus());
    assertEquals(
        "plt.admin.username_conflict", PlatformErrorCode.ADMIN_USERNAME_CONFLICT.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5030"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.ADMIN_USERNAME_CONFLICT));
  }

  @Test
  @DisplayName("PLT-5031 ADMIN_EMAIL_CONFLICT：409 Conflict")
  void adminEmailConflict() {
    assertEquals("PLT-5031", PlatformErrorCode.ADMIN_EMAIL_CONFLICT.code());
    assertEquals(409, PlatformErrorCode.ADMIN_EMAIL_CONFLICT.httpStatus());
    assertEquals("plt.admin.email_conflict", PlatformErrorCode.ADMIN_EMAIL_CONFLICT.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5031"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.ADMIN_EMAIL_CONFLICT));
  }

  @Test
  @DisplayName(
      "PLT-5032 ADMIN_TARGET_NOT_FOUND：404 Not Found（与 PLT-5012 共用 plt.admin.not_found 译文）")
  void adminTargetNotFound() {
    assertEquals("PLT-5032", PlatformErrorCode.ADMIN_TARGET_NOT_FOUND.code());
    assertEquals(404, PlatformErrorCode.ADMIN_TARGET_NOT_FOUND.httpStatus());
    assertEquals("plt.admin.not_found", PlatformErrorCode.ADMIN_TARGET_NOT_FOUND.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5032"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.ADMIN_TARGET_NOT_FOUND));
  }

  @Test
  @DisplayName("PLT-5033 CANNOT_DISABLE_SELF：400 Bad Request")
  void cannotDisableSelf() {
    assertEquals("PLT-5033", PlatformErrorCode.CANNOT_DISABLE_SELF.code());
    assertEquals(400, PlatformErrorCode.CANNOT_DISABLE_SELF.httpStatus());
    assertEquals(
        "plt.admin.cannot_disable_self", PlatformErrorCode.CANNOT_DISABLE_SELF.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5033"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.CANNOT_DISABLE_SELF));
  }

  @Test
  @DisplayName("PLT-5034 ROLE_REQUIRED_SUPER：403 Forbidden")
  void roleRequiredSuper() {
    assertEquals("PLT-5034", PlatformErrorCode.ROLE_REQUIRED_SUPER.code());
    assertEquals(403, PlatformErrorCode.ROLE_REQUIRED_SUPER.httpStatus());
    assertEquals(
        "plt.admin.role_required_super", PlatformErrorCode.ROLE_REQUIRED_SUPER.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5034"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.ROLE_REQUIRED_SUPER));
  }

  @Test
  @DisplayName("Task 8 修复轮后共 30 个错误码，全部 PLT-\\d{4} 格式")
  void allCodesMatchFormat() {
    assertEquals(30, PlatformErrorCode.values().length);
    for (PlatformErrorCode c : PlatformErrorCode.values()) {
      assertTrue(c.code().matches("PLT-\\d{4}"), "code 必须匹配 PLT-\\d{4} 格式：" + c.code());
      assertEquals("PLT", c.modulePrefix(), "modulePrefix 必须为 PLT");
      assertTrue(c.messageKey().startsWith("plt."), "messageKey 必须以 plt. 开头：" + c.messageKey());
    }
  }

  @Test
  @DisplayName("PLT-5035 APPROVER_SAME_AS_REQUESTER：403 Forbidden（四眼原则）")
  void approverSameAsRequester() {
    assertEquals("PLT-5035", PlatformErrorCode.APPROVER_SAME_AS_REQUESTER.code());
    assertEquals(403, PlatformErrorCode.APPROVER_SAME_AS_REQUESTER.httpStatus());
    assertEquals(
        "plt.prov.approver_same_as_requester",
        PlatformErrorCode.APPROVER_SAME_AS_REQUESTER.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5035"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.APPROVER_SAME_AS_REQUESTER));
  }

  @Test
  @DisplayName("PLT-5036 ROLE_REQUIRED_ADMIN：403 Forbidden")
  void roleRequiredAdmin() {
    assertEquals("PLT-5036", PlatformErrorCode.ROLE_REQUIRED_ADMIN.code());
    assertEquals(403, PlatformErrorCode.ROLE_REQUIRED_ADMIN.httpStatus());
    assertEquals(
        "plt.admin.role_required_admin", PlatformErrorCode.ROLE_REQUIRED_ADMIN.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5036"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.ROLE_REQUIRED_ADMIN));
  }

  @Test
  @DisplayName("PLT-5037 ADMIN_ID_CLAIM_MISSING：401 Unauthorized")
  void adminIdClaimMissing() {
    assertEquals("PLT-5037", PlatformErrorCode.ADMIN_ID_CLAIM_MISSING.code());
    assertEquals(401, PlatformErrorCode.ADMIN_ID_CLAIM_MISSING.httpStatus());
    assertEquals(
        "plt.admin.admin_id_claim_missing", PlatformErrorCode.ADMIN_ID_CLAIM_MISSING.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5037"));
    assertDoesNotThrow(() -> new UnauthorizedException(PlatformErrorCode.ADMIN_ID_CLAIM_MISSING));
  }

  @Test
  @DisplayName("PLT-5038 TENANT_NOT_FOUND：404 Not Found")
  void tenantNotFound() {
    assertEquals("PLT-5038", PlatformErrorCode.TENANT_NOT_FOUND.code());
    assertEquals(404, PlatformErrorCode.TENANT_NOT_FOUND.httpStatus());
    assertEquals("plt.tenant.not_found", PlatformErrorCode.TENANT_NOT_FOUND.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5038"));
    assertDoesNotThrow(() -> new NotFoundException(PlatformErrorCode.TENANT_NOT_FOUND));
  }

  @Test
  @DisplayName("PLT-5039 TENANT_STATUS_INVALID：409 Conflict")
  void tenantStatusInvalid() {
    assertEquals("PLT-5039", PlatformErrorCode.TENANT_STATUS_INVALID.code());
    assertEquals(409, PlatformErrorCode.TENANT_STATUS_INVALID.httpStatus());
    assertEquals("plt.tenant.status_invalid", PlatformErrorCode.TENANT_STATUS_INVALID.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5039"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.TENANT_STATUS_INVALID));
  }

  @Test
  @DisplayName("PLT-5040 DEPROVISION_REPORT_INVALID：400 Bad Request")
  void deprovisionReportInvalid() {
    assertEquals("PLT-5040", PlatformErrorCode.DEPROVISION_REPORT_INVALID.code());
    assertEquals(400, PlatformErrorCode.DEPROVISION_REPORT_INVALID.httpStatus());
    assertEquals(
        "plt.deprovision.report_invalid",
        PlatformErrorCode.DEPROVISION_REPORT_INVALID.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5040"));
    assertDoesNotThrow(() -> new BusinessException(PlatformErrorCode.DEPROVISION_REPORT_INVALID));
  }

  @Test
  @DisplayName("PLT-5041 DEPROVISION_REQUEST_NOT_FOUND：404 Not Found")
  void deprovisionRequestNotFound() {
    assertEquals("PLT-5041", PlatformErrorCode.DEPROVISION_REQUEST_NOT_FOUND.code());
    assertEquals(404, PlatformErrorCode.DEPROVISION_REQUEST_NOT_FOUND.httpStatus());
    assertEquals(
        "plt.deprovision.request_not_found",
        PlatformErrorCode.DEPROVISION_REQUEST_NOT_FOUND.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5041"));
    assertDoesNotThrow(
        () -> new NotFoundException(PlatformErrorCode.DEPROVISION_REQUEST_NOT_FOUND));
  }

  @Test
  @DisplayName(
      "PLT-5042 PROVISIONING_BUSINESS_STATUS_INVALID：400 Bad Request（Task 8 业务段回报 status 值不识）")
  void provisioningBusinessStatusInvalid() {
    assertEquals("PLT-5042", PlatformErrorCode.PROVISIONING_BUSINESS_STATUS_INVALID.code());
    assertEquals(400, PlatformErrorCode.PROVISIONING_BUSINESS_STATUS_INVALID.httpStatus());
    assertEquals(
        "plt.provisioning.business_status_invalid",
        PlatformErrorCode.PROVISIONING_BUSINESS_STATUS_INVALID.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5042"));
    assertDoesNotThrow(
        () -> new BusinessException(PlatformErrorCode.PROVISIONING_BUSINESS_STATUS_INVALID));
  }

  @Test
  @DisplayName(
      "PLT-5043 PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID：400 Bad Request（Task 8 review 修复轮：业务段回报类型门，"
          + "与 Task 6 注销回报类型门对称）")
  void provisioningBusinessRequestTypeInvalid() {
    assertEquals("PLT-5043", PlatformErrorCode.PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID.code());
    assertEquals(400, PlatformErrorCode.PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID.httpStatus());
    assertEquals(
        "plt.provisioning.business_request_type_invalid",
        PlatformErrorCode.PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID.messageKey());
    assertTrue(ErrorCodeRegistry.isRegistered("PLT-5043"));
    assertDoesNotThrow(
        () -> new BusinessException(PlatformErrorCode.PROVISIONING_BUSINESS_REQUEST_TYPE_INVALID));
  }
}
