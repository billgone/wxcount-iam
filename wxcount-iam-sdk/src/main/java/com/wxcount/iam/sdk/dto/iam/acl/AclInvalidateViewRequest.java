package com.wxcount.iam.sdk.dto.iam.acl;

import jakarta.validation.constraints.NotBlank;

public record AclInvalidateViewRequest(
    @NotBlank(message = "tenantCode must not be blank") String tenantCode) {}
