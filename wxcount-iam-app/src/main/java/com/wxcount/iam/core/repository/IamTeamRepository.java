/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamTeam;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface IamTeamRepository extends JpaRepository<IamTeam, String> {

  Optional<IamTeam> findByTenantIdAndCode(String tenantId, String code);

  @Query(
      value =
          "SELECT EXISTS(SELECT 1 FROM iam_team WHERE "
              + "((:parentId IS NULL AND parent_id IS NULL) OR parent_id = :parentId) "
              + "AND name = :name AND tenant_id = :tenantId AND deleted_at IS NULL)",
      nativeQuery = true)
  boolean existsByParentIdAndName(
      @Param("tenantId") String tenantId,
      @Param("parentId") String parentId,
      @Param("name") String name);

  @Query(
      value =
          "SELECT * FROM iam_team WHERE tenant_id = :tenantId AND deleted_at IS NULL"
              + " ORDER BY created_at, id",
      nativeQuery = true)
  List<IamTeam> findAllActive(@Param("tenantId") String tenantId);

  @Query(
      value =
          "SELECT * FROM iam_team WHERE path <@ CAST(:root AS public.ltree) "
              + "AND tenant_id = :tenantId AND deleted_at IS NULL ORDER BY created_at, id",
      nativeQuery = true)
  List<IamTeam> findDescendantsByPath(
      @Param("tenantId") String tenantId, @Param("root") String rootPath);

  @Query(
      value =
          "SELECT * FROM iam_team WHERE parent_id IS NULL AND tenant_id = :tenantId"
              + " ORDER BY created_at, id",
      nativeQuery = true)
  List<IamTeam> findRoots(@Param("tenantId") String tenantId);

  @Query(
      value =
          "SELECT * FROM iam_team WHERE parent_id = :parentId AND tenant_id = :tenantId"
              + " ORDER BY created_at, id",
      nativeQuery = true)
  List<IamTeam> findChildren(
      @Param("tenantId") String tenantId, @Param("parentId") String parentId);

  @Transactional
  @Modifying
  @Query(
      value =
          "UPDATE iam_team SET path = CAST(:newPrefix AS public.ltree) || "
              + "CASE WHEN path = CAST(:oldPrefix AS public.ltree) THEN ''::public.ltree "
              + "ELSE subpath(path, nlevel(CAST(:oldPrefix AS public.ltree))) END "
              + "WHERE path <@ CAST(:oldPrefix AS public.ltree) "
              + "AND tenant_id = :tenantId AND deleted_at IS NULL",
      nativeQuery = true)
  int moveSubtree(
      @Param("tenantId") String tenantId,
      @Param("oldPrefix") String oldPrefix,
      @Param("newPrefix") String newPrefix);
}
