/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.acl.ResourceType;
import com.wxcount.iam.core.acl.SubjectType;
import com.wxcount.iam.core.entity.IamAclEntry;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface IamAclEntryRepository extends JpaRepository<IamAclEntry, String> {

  List<IamAclEntry> findByTenantIdAndSubjectTypeAndSubjectId(
      String tenantId, SubjectType subjectType, String subjectId);

  @Query(
      "SELECT e FROM IamAclEntry e WHERE e.tenantId = :tenantId "
          + "AND e.subjectType IN :subjectTypes AND e.subjectId IN :subjectIds "
          + "AND e.deletedAt IS NULL")
  List<IamAclEntry> findByTenantIdAndSubjectTypesAndSubjectIds(
      @Param("tenantId") String tenantId,
      @Param("subjectTypes") Collection<SubjectType> subjectTypes,
      @Param("subjectIds") Collection<String> subjectIds);

  List<IamAclEntry> findByTenantIdAndResourceTypeAndResourceId(
      String tenantId, ResourceType resourceType, String resourceId);

  List<IamAclEntry> findByTenantIdAndScopeResourceTypeAndScopeResourceId(
      String tenantId, String scopeResourceType, String scopeResourceId);

  List<IamAclEntry> findByTenantIdAndRoleId(String tenantId, String roleId);

  @Transactional
  @Modifying
  @Query(
      "UPDATE IamAclEntry e SET e.deletedAt = :now "
          + "WHERE e.tenantId = :tenantId "
          + "AND e.resourceType = :resourceType AND e.resourceId = :resourceId "
          + "AND e.deletedAt IS NULL")
  int softDeleteByResource(
      @Param("tenantId") String tenantId,
      @Param("resourceType") ResourceType resourceType,
      @Param("resourceId") String resourceId,
      @Param("now") OffsetDateTime now);

  @Transactional
  @Modifying
  @Query(
      value =
          "UPDATE iam_acl_entry SET deleted_at = NULL "
              + "WHERE tenant_id = :tenantId "
              + "AND resource_type = :resourceType AND resource_id = :resourceId "
              + "AND deleted_at IS NOT NULL",
      nativeQuery = true)
  int restoreByResource(
      @Param("tenantId") String tenantId,
      @Param("resourceType") String resourceType,
      @Param("resourceId") String resourceId);

  @Transactional
  @Modifying
  @Query(
      "UPDATE IamAclEntry e SET e.deletedAt = :now "
          + "WHERE e.tenantId = :tenantId "
          + "AND e.subjectType = :subjectType AND e.subjectId = :subjectId "
          + "AND e.deletedAt IS NULL")
  int softDeleteBySubject(
      @Param("tenantId") String tenantId,
      @Param("subjectType") SubjectType subjectType,
      @Param("subjectId") String subjectId,
      @Param("now") OffsetDateTime now);

  @Transactional
  @Modifying
  @Query(
      "UPDATE IamAclEntry e SET e.deletedAt = :now "
          + "WHERE e.tenantId = :tenantId "
          + "AND e.scopeResourceType = :scopeResourceType AND e.scopeResourceId = :scopeResourceId "
          + "AND e.deletedAt IS NULL")
  int softDeleteByScope(
      @Param("tenantId") String tenantId,
      @Param("scopeResourceType") String scopeResourceType,
      @Param("scopeResourceId") String scopeResourceId,
      @Param("now") OffsetDateTime now);

  @Query(
      "SELECT COUNT(e) FROM IamAclEntry e WHERE e.roleId = :roleId "
          + "AND e.tenantId = :tenantId AND e.deletedAt IS NULL")
  long countActiveByRoleId(@Param("tenantId") String tenantId, @Param("roleId") String roleId);

  @Transactional
  @Modifying
  @Query(
      value =
          "INSERT INTO iam_acl_entry"
              + " (id, tenant_id, scope_resource_type, scope_resource_id, resource_type, resource_id,"
              + "  subject_type, subject_id, role_id, is_denied)"
              + " VALUES (:id, :tenantId, :scopeResourceType, :scopeResourceId, :resourceType, :resourceId,"
              + "         :subjectType, :subjectId, :roleId, :isDenied)"
              + " ON CONFLICT (tenant_id, scope_resource_type, scope_resource_id, resource_type, resource_id,"
              + "              subject_type, subject_id) WHERE deleted_at IS NULL"
              + " DO UPDATE SET role_id = EXCLUDED.role_id, is_denied = EXCLUDED.is_denied,"
              + "             updated_at = CURRENT_TIMESTAMP, version = iam_acl_entry.version + 1",
      nativeQuery = true)
  int upsert(
      @Param("id") String id,
      @Param("tenantId") String tenantId,
      @Param("scopeResourceType") String scopeResourceType,
      @Param("scopeResourceId") String scopeResourceId,
      @Param("resourceType") String resourceType,
      @Param("resourceId") String resourceId,
      @Param("subjectType") String subjectType,
      @Param("subjectId") String subjectId,
      @Param("roleId") String roleId,
      @Param("isDenied") boolean isDenied);

  @Transactional
  @Modifying
  @Query(
      "UPDATE IamAclEntry e SET e.deletedAt = :now "
          + "WHERE e.tenantId = :tenantId "
          + "AND e.scopeResourceType = :scopeResourceType AND e.scopeResourceId = :scopeResourceId "
          + "AND e.resourceType = :resourceType AND e.resourceId = :resourceId "
          + "AND e.subjectType = :subjectType AND e.subjectId = :subjectId "
          + "AND e.deletedAt IS NULL")
  int softDeleteByKey(
      @Param("tenantId") String tenantId,
      @Param("scopeResourceType") String scopeResourceType,
      @Param("scopeResourceId") String scopeResourceId,
      @Param("resourceType") ResourceType resourceType,
      @Param("resourceId") String resourceId,
      @Param("subjectType") SubjectType subjectType,
      @Param("subjectId") String subjectId,
      @Param("now") OffsetDateTime now);

  @Query(
      "SELECT e FROM IamAclEntry e WHERE e.tenantId = :tenantId "
          + "AND e.resourceType = :resourceType "
          + "AND e.resourceId IN :resourceIds "
          + "AND e.scopeResourceType = 'NONE' AND e.scopeResourceId = '0' "
          + "AND e.deletedAt IS NULL")
  List<IamAclEntry> findInstanceEntries(
      @Param("tenantId") String tenantId,
      @Param("resourceType") ResourceType resourceType,
      @Param("resourceIds") Collection<String> resourceIds);

  @Query(
      "SELECT e FROM IamAclEntry e WHERE e.tenantId = :tenantId "
          + "AND e.resourceType = :resourceType "
          + "AND e.resourceId = '0' "
          + "AND e.scopeResourceType = 'IAM_TEAM' AND e.scopeResourceId IN :scopeTeamIds "
          + "AND e.deletedAt IS NULL")
  List<IamAclEntry> findScopedEntries(
      @Param("tenantId") String tenantId,
      @Param("resourceType") ResourceType resourceType,
      @Param("scopeTeamIds") Collection<String> scopeTeamIds);
}
