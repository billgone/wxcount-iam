/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamUser;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface IamUserRepository extends JpaRepository<IamUser, String> {

  Optional<IamUser> findByTenantIdAndUsername(String tenantId, String username);

  Optional<IamUser> findByTenantIdAndPrimaryEmail(String tenantId, String primaryEmail);

  List<IamUser> findByTenantIdAndIdIn(String tenantId, List<String> ids);

  List<IamUser> findByTenantId(String tenantId);

  boolean existsByTenantIdAndUsername(String tenantId, String username);

  @Query(value = "SELECT * FROM iam_user WHERE id = :id", nativeQuery = true)
  Optional<IamUser> findIncludingDeletedById(@Param("id") String id);

  @Transactional
  @Modifying
  @Query(
      value = "UPDATE iam_user SET deleted_at = NULL WHERE id = :id AND deleted_at IS NOT NULL",
      nativeQuery = true)
  int restoreById(@Param("id") String id);

  @Query(
      value =
          "SELECT EXISTS(SELECT 1 FROM iam_user WHERE owner_team_id = :ownerTeamId "
              + "AND tenant_id = :tenantId AND deleted_at IS NULL)",
      nativeQuery = true)
  boolean existsByOwnerTeamId(
      @Param("tenantId") String tenantId, @Param("ownerTeamId") String ownerTeamId);

  @Query(
      value =
          "SELECT u.* FROM iam_user u "
              + "WHERE u.deleted_at IS NULL "
              + "AND (COALESCE(:keyword, '') = '' "
              + "  OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) "
              + "  OR LOWER(COALESCE(u.primary_email, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
              + "AND (:status IS NULL OR u.status = :status) "
              + "AND u.tenant_id = :tenantId "
              + "ORDER BY u.id COLLATE \"C\"",
      countQuery =
          "SELECT count(*) FROM iam_user u "
              + "WHERE u.deleted_at IS NULL "
              + "AND (COALESCE(:keyword, '') = '' "
              + "  OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) "
              + "  OR LOWER(COALESCE(u.primary_email, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
              + "AND (:status IS NULL OR u.status = :status) "
              + "AND u.tenant_id = :tenantId",
      nativeQuery = true)
  Page<IamUser> search(
      @Param("tenantId") String tenantId,
      @Param("keyword") String keyword,
      @Param("status") String status,
      Pageable pageable);
}
