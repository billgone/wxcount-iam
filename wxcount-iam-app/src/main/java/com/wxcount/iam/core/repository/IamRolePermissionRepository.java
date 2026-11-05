/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamRolePermission;
import com.wxcount.iam.core.entity.IamRolePermissionId;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface IamRolePermissionRepository
    extends JpaRepository<IamRolePermission, IamRolePermissionId> {

  @Query(
      "SELECT rp FROM IamRolePermission rp WHERE rp.id.roleId = :roleId "
          + "AND rp.tenantId = :tenantId")
  List<IamRolePermission> findByRoleId(
      @Param("tenantId") String tenantId, @Param("roleId") String roleId);

  @Transactional
  @Modifying
  @Query(
      "DELETE FROM IamRolePermission rp WHERE rp.id.roleId = :roleId "
          + "AND rp.tenantId = :tenantId")
  int deleteByRoleId(@Param("tenantId") String tenantId, @Param("roleId") String roleId);

  @Query(
      "SELECT rp FROM IamRolePermission rp WHERE rp.id.roleId IN :roleIds "
          + "AND rp.tenantId = :tenantId")
  List<IamRolePermission> findByRoleIdIn(
      @Param("tenantId") String tenantId, @Param("roleIds") Collection<String> roleIds);
}
