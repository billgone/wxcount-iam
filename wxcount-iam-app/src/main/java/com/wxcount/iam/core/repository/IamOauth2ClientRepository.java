/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamOauth2Client;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IamOauth2ClientRepository extends JpaRepository<IamOauth2Client, String> {

  Optional<IamOauth2Client> findByTenantIdAndClientId(String tenantId, String clientId);

  boolean existsByTenantIdAndClientId(String tenantId, String clientId);

  List<IamOauth2Client> findByTenantId(String tenantId, Sort sort);

  @Query(
      value =
          "SELECT EXISTS(SELECT 1 FROM iam_oauth2_client WHERE owner_team_id = :ownerTeamId "
              + "AND tenant_id = :tenantId AND deleted_at IS NULL)",
      nativeQuery = true)
  boolean existsByOwnerTeamId(
      @Param("tenantId") String tenantId, @Param("ownerTeamId") String ownerTeamId);
}
