/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.sdk.dto.iam.acl.AclCascadeResponse;
import com.wxcount.iam.sdk.dto.iam.acl.AclInternalResourceRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateInstanceChainRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateOwnerChainRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateViewRequest;
import com.wxcount.iam.sdk.dto.iam.acl.SysAdminResolveResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AclInternalController {

  private final AclInternalFacade facade;

  public AclInternalController(AclInternalFacade facade) {
    this.facade = facade;
  }

  @Operation(operationId = "aclInternalCascadeSoftDelete")
  @PostMapping("/api/acl/internal/cascade/soft-delete")
  public AclCascadeResponse softDeleteEndpoint(
      @Valid @RequestBody AclInternalResourceRequest request) {
    return facade.softDeleteCascade(request);
  }

  @Operation(operationId = "aclInternalCascadeRestore")
  @PostMapping("/api/acl/internal/cascade/restore")
  public AclCascadeResponse restoreEndpoint(
      @Valid @RequestBody AclInternalResourceRequest request) {
    return facade.restoreCascade(request);
  }

  @Operation(operationId = "aclInternalInvalidateResourceDeleted")
  @PostMapping("/api/acl/internal/invalidate/resource-deleted")
  public void resourceDeletedEndpoint(@Valid @RequestBody AclInternalResourceRequest request) {
    facade.invalidateResourceDeleted(request);
  }

  @Operation(operationId = "aclInternalInvalidateResourceRestored")
  @PostMapping("/api/acl/internal/invalidate/resource-restored")
  public void resourceRestoredEndpoint(@Valid @RequestBody AclInternalResourceRequest request) {
    facade.invalidateResourceRestored(request);
  }

  @Operation(operationId = "aclInternalInvalidateOwnerChainChanged")
  @PostMapping("/api/acl/internal/invalidate/resource-owner-chain-changed")
  public void ownerChainChangedEndpoint(
      @Valid @RequestBody AclInvalidateOwnerChainRequest request) {
    facade.invalidateOwnerChain(request);
  }

  @Operation(operationId = "aclInternalInvalidateInstanceChainChanged")
  @PostMapping("/api/acl/internal/invalidate/resource-instance-chain-changed")
  public void instanceChainChangedEndpoint(
      @Valid @RequestBody AclInvalidateInstanceChainRequest request) {
    facade.invalidateInstanceChain(request);
  }

  @Operation(operationId = "aclInternalInvalidateCategoryAclViewChanged")
  @PostMapping("/api/acl/internal/invalidate/category-acl-view-changed")
  public void categoryAclViewChangedEndpoint(@Valid @RequestBody AclInvalidateViewRequest request) {
    facade.invalidateCategoryAclView(request);
  }

  @Operation(operationId = "aclInternalSysAdminResolve")
  @GetMapping("/api/acl/internal/sys-admin")
  public SysAdminResolveResponse sysAdminEndpoint() {
    return facade.resolveSysAdmin();
  }
}
