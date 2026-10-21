/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.service;

import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProvisioningTriggerGuardService {

  private final PltProvisioningRequestRepository requestRepository;

  public ProvisioningTriggerGuardService(PltProvisioningRequestRepository requestRepository) {
    this.requestRepository = requestRepository;
  }

  @Transactional(value = "sharedTxManager", propagation = Propagation.REQUIRES_NEW, readOnly = true)
  public List<PltProvisioningRequest> findStuckAtIdentityComplete(long stuckThresholdSeconds) {
    return requestRepository.findStuckAtIdentityComplete(stuckThresholdSeconds);
  }

  @Transactional(value = "sharedTxManager", propagation = Propagation.REQUIRES_NEW)
  public boolean claimBusinessTrigger(Long requestId) {
    return requestRepository.claimBusinessTrigger(requestId) > 0;
  }

  @Transactional(value = "sharedTxManager", propagation = Propagation.REQUIRES_NEW)
  public void releaseBusinessTriggerClaim(Long requestId) {
    requestRepository.releaseBusinessTriggerClaim(requestId);
  }
}
