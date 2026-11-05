/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.sdk.api.iam.AclApi;
import com.wxcount.iam.sdk.dto.iam.acl.AclBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclDenyRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclEntryResponse;
import com.wxcount.iam.sdk.dto.iam.acl.AclGrantRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclResolveResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleCreateRequest;
import com.wxcount.iam.sdk.dto.iam.role.RoleResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleUpdatePermissionsRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController

@SuppressWarnings("PMD.TooManyMethods")
public class AclController implements AclApi {

  private final AclFacade aclFacade;
  private final AclCacheService aclCacheService;

  public AclController(AclFacade aclFacade, AclCacheService aclCacheService) {
    this.aclFacade = aclFacade;
    this.aclCacheService = aclCacheService;
  }

  @Override
  public void grant(AclGrantRequest request) {
    aclFacade.grant(request);
  }

  @Override
  public void deny(AclDenyRequest request) {
    aclFacade.deny(request);
  }

  @Override
  public void clear(
      String scopeResourceType,
      String scopeResourceId,
      String resourceType,
      String resourceId,
      String subjectType,
      String subjectId) {
    aclFacade.clear(
        scopeResourceType, scopeResourceId, resourceType, resourceId, subjectType, subjectId);
  }

  @Override
  public List<AclEntryResponse> listEntries(
      String scopeResourceType, String scopeResourceId, String resourceType, String resourceId) {
    return aclFacade.listEntries(scopeResourceType, scopeResourceId, resourceType, resourceId);
  }

  @Override
  public AclResolveResponse resolve(
      String resourceType, String resourceId, String subjectType, String subjectId) {
    return aclFacade.resolve(resourceType, resourceId, subjectType, subjectId);
  }

  @Override
  public void batch(AclBatchRequest request) {
    aclFacade.batch(request);
  }

  @Override
  public RoleResponse createRole(RoleCreateRequest request) {
    return aclFacade.createRole(request);
  }

  @Override
  public void updateRolePermissions(String id, RoleUpdatePermissionsRequest request) {
    aclFacade.updateRolePermissions(id, request);
  }

  @Override
  public void deleteRole(String id) {
    aclFacade.deleteRole(id);
  }

  @Override
  public List<RoleResponse> listRoles() {
    return aclFacade.listRoles();
  }

  @Operation(operationId = "aclGrant")
  @PostMapping(value = "/api/acl/grant", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void grantEndpoint(@Valid @RequestBody AclGrantRequest request) {
    grant(request);
  }

  @Operation(operationId = "aclDeny")
  @PostMapping(value = "/api/acl/deny", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void denyEndpoint(@Valid @RequestBody AclDenyRequest request) {
    deny(request);
  }

  @Operation(operationId = "aclClear")
  @DeleteMapping("/api/acl/clear")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void clearEndpoint(
      @RequestParam String scopeResourceType,
      @RequestParam String scopeResourceId,
      @RequestParam ResourceType resourceType,
      @RequestParam String resourceId,
      @RequestParam SubjectType subjectType,
      @RequestParam String subjectId) {
    clear(
        scopeResourceType,
        scopeResourceId,
        resourceType.name(),
        resourceId,
        subjectType.name(),
        subjectId);
  }

  @Operation(operationId = "aclListEntries")
  @GetMapping(value = "/api/acl", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<AclEntryResponse> listEntriesEndpoint(
      @RequestParam(required = false, defaultValue = "NONE") String scopeResourceType,
      @RequestParam(required = false, defaultValue = "0") String scopeResourceId,
      @RequestParam ResourceType resourceType,
      @RequestParam String resourceId) {
    return listEntries(scopeResourceType, scopeResourceId, resourceType.name(), resourceId);
  }

  @Operation(operationId = "aclResolve")
  @GetMapping(value = "/api/acl/resolve", produces = MediaType.APPLICATION_JSON_VALUE)
  public AclResolveResponse resolveEndpoint(
      @RequestParam ResourceType resourceType,
      @RequestParam String resourceId,
      @RequestParam SubjectType subjectType,
      @RequestParam String subjectId) {
    return resolve(resourceType.name(), resourceId, subjectType.name(), subjectId);
  }

  @Operation(operationId = "aclBatch")
  @PostMapping(value = "/api/acl/batch", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void batchEndpoint(@Valid @RequestBody AclBatchRequest request) {
    batch(request);
  }

  @Operation(operationId = "aclCreateRole")
  @PostMapping(
      value = "/api/iam/roles",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  public RoleResponse createRoleEndpoint(@Valid @RequestBody RoleCreateRequest request) {
    return createRole(request);
  }

  @Operation(operationId = "aclUpdateRolePermissions")
  @PutMapping(
      value = "/api/iam/roles/{id}/permissions",
      consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void updateRolePermissionsEndpoint(
      @PathVariable String id, @Valid @RequestBody RoleUpdatePermissionsRequest request) {
    updateRolePermissions(id, request);
  }

  @Operation(operationId = "aclDeleteRole")
  @DeleteMapping("/api/iam/roles/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteRoleEndpoint(@PathVariable String id) {
    deleteRole(id);
  }

  @Operation(operationId = "aclListRoles")
  @GetMapping(value = "/api/iam/roles", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RoleResponse> listRolesEndpoint() {
    return listRoles();
  }

  @Operation(operationId = "aclEvictAllCache", hidden = true)
  @PostMapping(value = "/api/acl/cache/evict-all", produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void evictAllCacheEndpoint() {
    aclCacheService.evictAllForCurrentTenant();
  }
}
