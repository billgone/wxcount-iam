/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.dto.iam.acl.AclBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclDenyRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclEntryResponse;
import com.wxcount.iam.sdk.dto.iam.acl.AclGrantRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclResolveResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleCreateRequest;
import com.wxcount.iam.sdk.dto.iam.role.RoleResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleUpdatePermissionsRequest;
import java.util.List;

public interface AclApi {

  void grant(AclGrantRequest request);

  void deny(AclDenyRequest request);

  void clear(
      String scopeResourceType,
      String scopeResourceId,
      String resourceType,
      String resourceId,
      String subjectType,
      String subjectId);

  List<AclEntryResponse> listEntries(
      String scopeResourceType, String scopeResourceId, String resourceType, String resourceId);

  AclResolveResponse resolve(
      String resourceType, String resourceId, String subjectType, String subjectId);

  void batch(AclBatchRequest request);

  RoleResponse createRole(RoleCreateRequest request);

  void updateRolePermissions(String id, RoleUpdatePermissionsRequest request);

  void deleteRole(String id);

  List<RoleResponse> listRoles();
}
