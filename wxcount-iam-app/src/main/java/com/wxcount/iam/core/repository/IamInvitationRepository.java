/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamInvitation;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IamInvitationRepository extends JpaRepository<IamInvitation, String> {

  Optional<IamInvitation> findByTenantIdAndTokenHash(String tenantId, String tokenHash);

  List<IamInvitation> findByTenantIdAndEmail(String tenantId, String email);

  @Query(
      "SELECT i FROM IamInvitation i WHERE i.email = :email "
          + "AND i.tenantId = :tenantId "
          + "AND i.acceptedAt IS NULL AND i.expiresAt > :now")
  List<IamInvitation> findActiveByEmail(
      @Param("tenantId") String tenantId,
      @Param("email") String email,
      @Param("now") OffsetDateTime now);
}
