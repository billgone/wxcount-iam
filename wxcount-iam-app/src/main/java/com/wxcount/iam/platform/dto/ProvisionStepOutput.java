/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.dto;

public record ProvisionStepOutput(
    String tenantCode,
    String tenantName,
    int currentStep,
    String dbSchema,
    String esIndexPrefix,
    String minioBucket,
    String hatchetTenantKey,
    String hatchetTenantUuid,
    String hatchetToken) {

  public ProvisionStepOutput(
      String tenantCode,
      String tenantName,
      int currentStep,
      String dbSchema,
      String esIndexPrefix,
      String minioBucket,
      String hatchetTenantKey) {
    this(
        tenantCode,
        tenantName,
        currentStep,
        dbSchema,
        esIndexPrefix,
        minioBucket,
        hatchetTenantKey,
        null,
        null);
  }

  public ProvisionStepOutput(
      String tenantCode,
      String tenantName,
      int currentStep,
      String dbSchema,
      String esIndexPrefix,
      String minioBucket,
      String hatchetTenantKey,
      String hatchetTenantUuid) {
    this(
        tenantCode,
        tenantName,
        currentStep,
        dbSchema,
        esIndexPrefix,
        minioBucket,
        hatchetTenantKey,
        hatchetTenantUuid,
        null);
  }
}
