/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

@Component
public class ProvisioningFacade {

  private final ProvisioningService provisioningService;

  public ProvisioningFacade(ProvisioningService provisioningService) {
    this.provisioningService = provisioningService;
  }

  @Transactional("sharedTxManager")
  public com.wxcount.iam.platform.entity.PltProvisioningRequest createProvisioningRequest(
      Long adminId,
      String tenantCode,
      String tenantName,
      com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType requestType,
      JsonNode payload) {
    return provisioningService.createProvisioningRequest(
        adminId, tenantCode, tenantName, requestType, payload);
  }

  @Transactional("sharedTxManager")
  public com.wxcount.iam.platform.entity.PltProvisioningRequest approveProvisioningRequest(
      Long requestId, long adminId) {
    return provisioningService.approveProvisioningRequest(requestId, adminId);
  }

  @Transactional("sharedTxManager")
  public com.wxcount.iam.platform.entity.PltProvisioningRequest rejectProvisioningRequest(
      Long requestId, long adminId, String reason) {
    return provisioningService.rejectProvisioningRequest(requestId, adminId, reason);
  }

  @Transactional("sharedTxManager")
  public com.wxcount.iam.platform.entity.PltProvisioningRequest updateProvisioningRequestStatus(
      Long requestId,
      com.wxcount.iam.platform.entity.PltProvisioningRequest.Status status,
      Integer currentStep,
      String errorMessage) {
    return provisioningService.updateProvisioningRequestStatus(
        requestId, status, currentStep, errorMessage);
  }

  @Transactional(value = "sharedTxManager", readOnly = true)
  public com.wxcount.iam.platform.entity.PltProvisioningRequest getProvisioningRequest(
      Long requestId) {
    return provisioningService.getProvisioningRequest(requestId);
  }

  @Transactional(value = "sharedTxManager", readOnly = true)
  public java.util.List<com.wxcount.iam.platform.entity.PltProvisioningRequest>
      listProvisioningRequests(
          com.wxcount.iam.platform.entity.PltProvisioningRequest.Status status,
          com.wxcount.iam.platform.entity.PltProvisioningRequest.RequestType requestType) {
    return provisioningService.listProvisioningRequests(status, requestType);
  }
}
