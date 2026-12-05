/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.team.MemberSummary;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface IamUserTeamRepository extends JpaRepository<IamUserTeam, String> {

  List<IamUserTeam> findByTenantIdAndUserId(String tenantId, String userId);

  @Query(
      "SELECT ut FROM IamUserTeam ut "
          + "JOIN FETCH ut.team "
          + "LEFT JOIN FETCH ut.position "
          + "WHERE ut.tenantId = :tenantId AND ut.user.id IN :userIds")
  List<IamUserTeam> findMembersOfUsers(
      @Param("tenantId") String tenantId, @Param("userIds") Collection<String> userIds);

  List<IamUserTeam> findByTenantIdAndTeamId(String tenantId, String teamId);

  List<IamUserTeam> findByTenantIdAndUserIdAndIsPrimary(
      String tenantId, String userId, Boolean isPrimary);

  Optional<IamUserTeam> findByTenantIdAndUserIdAndTeamId(
      String tenantId, String userId, String teamId);

  @Transactional
  @Modifying
  @Query(
      "UPDATE IamUserTeam ut SET ut.deletedAt = :now "
          + "WHERE ut.team.id = :teamId AND ut.tenantId = :tenantId AND ut.deletedAt IS NULL")
  int softDeleteByTeamId(
      @Param("tenantId") String tenantId,
      @Param("teamId") String teamId,
      @Param("now") OffsetDateTime now);

  @Query(
      value =
          "SELECT u.id AS user_id, u.username AS username, u.display_name AS display_name, "
              + "t.id AS team_id, t.code AS team_code, "
              + "p.id AS position_id, p.code AS position_code, "
              + "ut.is_primary AS is_primary "
              + "FROM iam_user_team ut "
              + "JOIN iam_team t ON ut.team_id = t.id "
              + "JOIN iam_user u ON ut.user_id = u.id AND u.deleted_at IS NULL "
              + "LEFT JOIN iam_position p ON ut.position_id = p.id AND p.deleted_at IS NULL "
              + "WHERE ut.deleted_at IS NULL "
              + "AND ut.tenant_id = :tenantId "
              + "AND t.deleted_at IS NULL "
              + "AND t.path <@ CAST(:rootPath AS public.ltree) "
              + "ORDER BY u.id, t.id",
      nativeQuery = true)
  List<MemberSummary> findMembersByTeamSubtreeByPath(
      @Param("tenantId") String tenantId, @Param("rootPath") String rootPath);

  @Deprecated
  @Query(
      value =
          "WITH RECURSIVE subtree AS ("
              + "SELECT id, code FROM iam_team WHERE id = :rootId AND deleted_at IS NULL "
              + "UNION ALL "
              + "SELECT c.id, c.code FROM iam_team c "
              + "JOIN subtree s ON c.parent_id = s.id WHERE c.deleted_at IS NULL"
              + ") "
              + "SELECT u.id AS user_id, u.username AS username, u.display_name AS display_name, "
              + "t.id AS team_id, t.code AS team_code, "
              + "p.id AS position_id, p.code AS position_code, "
              + "ut.is_primary AS is_primary "
              + "FROM iam_user_team ut "
              + "JOIN subtree t ON ut.team_id = t.id "
              + "JOIN iam_user u ON ut.user_id = u.id AND u.deleted_at IS NULL "
              + "LEFT JOIN iam_position p ON ut.position_id = p.id AND p.deleted_at IS NULL "
              + "WHERE ut.deleted_at IS NULL "
              + "AND ut.tenant_id = :tenantId "
              + "ORDER BY u.id, t.id",
      nativeQuery = true)
  List<MemberSummary> findMembersByTeamSubtree(
      @Param("tenantId") String tenantId, @Param("rootId") String rootId);
}
