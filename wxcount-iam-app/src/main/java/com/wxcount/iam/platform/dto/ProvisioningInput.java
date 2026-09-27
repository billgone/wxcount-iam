package com.wxcount.iam.platform.dto;

public record ProvisioningInput(
    String tenantCode, String tenantName, Long requestId, Long adminId) {}
