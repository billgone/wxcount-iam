/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PltProvisioningRequestRepository
    extends JpaRepository<PltProvisioningRequest, Long> {

  List<PltProvisioningRequest> findByTenantCode(String tenantCode);

  List<PltProvisioningRequest> findByStatus(PltProvisioningRequest.Status status);

  List<PltProvisioningRequest> findByRequestedByAdminId(Long adminId);

  List<PltProvisioningRequest> findByRequestType(PltProvisioningRequest.RequestType requestType);

  List<PltProvisioningRequest> findByStatusAndRequestType(
      PltProvisioningRequest.Status status, PltProvisioningRequest.RequestType requestType);

  boolean existsByTenantCodeAndStatusIn(
      String tenantCode, Collection<PltProvisioningRequest.Status> statuses);
}
