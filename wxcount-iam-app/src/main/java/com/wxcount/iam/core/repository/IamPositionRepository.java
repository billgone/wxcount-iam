/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamPosition;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IamPositionRepository extends JpaRepository<IamPosition, String> {

  Optional<IamPosition> findByTenantIdAndCode(String tenantId, String code);

  boolean existsByTenantIdAndCode(String tenantId, String code);

  boolean existsByTenantIdAndOwnerTeamIdAndName(String tenantId, String ownerTeamId, String name);

  @Query(
      "SELECT p FROM IamPosition p "
          + "WHERE (COALESCE(:keyword, '') = '' "
          + "OR LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%')) "
          + "OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
          + "AND p.tenantId = :tenantId")

  Page<IamPosition> search(
      @Param("tenantId") String tenantId, @Param("keyword") String keyword, Pageable pageable);

  @Query(
      "SELECT COUNT(ut) > 0 FROM IamUserTeam ut "
          + "WHERE ut.position.id = :positionId AND ut.tenantId = :tenantId "
          + "AND ut.deletedAt IS NULL")
  boolean isInUse(@Param("tenantId") String tenantId, @Param("positionId") String positionId);

  boolean existsByTenantIdAndOwnerTeamId(String tenantId, String ownerTeamId);
}
