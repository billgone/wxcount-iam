/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamRole;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IamRoleRepository extends JpaRepository<IamRole, String> {

  List<IamRole> findByTenantId(String tenantId);

  Optional<IamRole> findByTenantIdAndCode(String tenantId, String code);

  boolean existsByTenantIdAndCodeAndOwnerTeamId(String tenantId, String code, String ownerTeamId);

  boolean existsByTenantIdAndNameAndOwnerTeamId(String tenantId, String name, String ownerTeamId);

  @Query(
      value =
          "SELECT EXISTS(SELECT 1 FROM iam_role WHERE owner_team_id = :ownerTeamId "
              + "AND tenant_id = :tenantId AND deleted_at IS NULL)",
      nativeQuery = true)
  boolean existsByOwnerTeamId(
      @Param("tenantId") String tenantId, @Param("ownerTeamId") String ownerTeamId);

  @Query(
      "SELECT r.id FROM IamRole r WHERE r.id IN :roleIds AND r.tenantId = :tenantId "
          + "AND r.isSuper = TRUE "
          + "AND r.deletedAt IS NULL")
  Set<String> findSuperRoleIds(
      @Param("tenantId") String tenantId, @Param("roleIds") Collection<String> roleIds);
}
