/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from PltProvisioningRequest r where r.id = :id")
  Optional<PltProvisioningRequest> findForUpdate(@Param("id") Long id);

  boolean existsByTenantCodeAndStatusIn(
      String tenantCode, Collection<PltProvisioningRequest.Status> statuses);

  @Modifying
  @Query(
      """
      update PltProvisioningRequest r
      set r.status = :triggered, r.updatedAt = :now
      where r.id = :id
        and r.requestType = :createTenant
        and r.status in :triggerable
        and r.deletedAt is null
      """)
  int claimTriggered(
      @Param("id") Long id,
      @Param("triggered") PltProvisioningRequest.Status triggered,
      @Param("createTenant") PltProvisioningRequest.RequestType createTenant,
      @Param("triggerable") Collection<PltProvisioningRequest.Status> triggerable,
      @Param("now") OffsetDateTime now);

  @Modifying
  @Query(
      """
      update PltProvisioningRequest r
      set r.status = :inProgress, r.updatedAt = :now
      where r.id = :id
        and r.status = :triggered
        and r.deletedAt is null
      """)
  int resetTriggeredToInProgress(
      @Param("id") Long id,
      @Param("triggered") PltProvisioningRequest.Status triggered,
      @Param("inProgress") PltProvisioningRequest.Status inProgress,
      @Param("now") OffsetDateTime now);
}
