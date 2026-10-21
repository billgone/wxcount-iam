/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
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

  Optional<PltProvisioningRequest> findTopByTenantCodeAndStatusInOrderByIdDesc(
      String tenantCode, Collection<PltProvisioningRequest.Status> statuses);

  boolean existsByTenantCodeAndStatusIn(
      String tenantCode, Collection<PltProvisioningRequest.Status> statuses);

  @Query(
      value =
          """
          SELECT * FROM plt_provisioning_request
          WHERE status = 'in_progress'
            AND payload ->> 'currentStep' = '3'
            AND updated_at AT TIME ZONE 'UTC' < CURRENT_TIMESTAMP - make_interval(secs => :stuckThresholdSeconds)
            AND deleted_at IS NULL
          ORDER BY id
          """,
      nativeQuery = true)
  List<PltProvisioningRequest> findStuckAtIdentityComplete(
      @Param("stuckThresholdSeconds") long stuckThresholdSeconds);

  @Modifying
  @Query(
      value =
          """
          UPDATE plt_provisioning_request
          SET payload = jsonb_set(payload, '{businessTriggerClaimed}', 'true'::jsonb, true),
              version = version + 1,
              updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'
          WHERE id = :requestId
            AND status = 'in_progress'
            AND payload IS NOT NULL
            AND payload ->> 'currentStep' = '3'
            AND COALESCE(payload ->> 'businessTriggerClaimed', 'false') <> 'true'
            AND deleted_at IS NULL
          """,
      nativeQuery = true)
  int claimBusinessTrigger(@Param("requestId") Long requestId);

  @Modifying
  @Query(
      value =
          """
          UPDATE plt_provisioning_request
          SET payload = payload - 'businessTriggerClaimed',
              version = version + 1,
              updated_at = CURRENT_TIMESTAMP AT TIME ZONE 'UTC'
          WHERE id = :requestId
          """,
      nativeQuery = true)
  int releaseBusinessTriggerClaim(@Param("requestId") Long requestId);
}
