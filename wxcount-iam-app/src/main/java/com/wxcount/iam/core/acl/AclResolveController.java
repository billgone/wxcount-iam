/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.sdk.api.iam.AclResolveApi;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveResponse;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveViewsRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveViewsResponse;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesRequest;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AclResolveController implements AclResolveApi {

  private final AclResolveFacade aclResolveFacade;

  public AclResolveController(AclResolveFacade aclResolveFacade) {
    this.aclResolveFacade = aclResolveFacade;
  }

  @Override
  public ResolveResponse resolve(ResolveRequest request) {
    return aclResolveFacade.resolve(request);
  }

  @Override
  public List<ResolveResponse> resolveBatch(ResolveBatchRequest request) {
    return aclResolveFacade.resolveBatch(request);
  }

  @Override
  public VisibleCategoriesResponse resolveVisibleCategories(VisibleCategoriesRequest request) {
    return aclResolveFacade.resolveVisibleCategories(request);
  }

  @Override
  public ResolveViewsResponse resolveViews(ResolveViewsRequest request) {
    return aclResolveFacade.resolveViews(request);
  }

  @Operation(operationId = "aclResolveCheck")
  @PostMapping(value = "/api/acl/resolve", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResolveResponse resolveEndpoint(@Valid @RequestBody ResolveRequest request) {
    return resolve(request);
  }

  @Operation(operationId = "aclResolveBatchCheck")
  @PostMapping(value = "/api/acl/resolve-batch", consumes = MediaType.APPLICATION_JSON_VALUE)
  public List<ResolveResponse> resolveBatchEndpoint(
      @Valid @RequestBody ResolveBatchRequest request) {
    return resolveBatch(request);
  }

  @Operation(operationId = "aclResolveVisibleCategories")
  @PostMapping(value = "/api/acl/visible-categories", consumes = MediaType.APPLICATION_JSON_VALUE)
  public VisibleCategoriesResponse resolveVisibleCategoriesEndpoint(
      @Valid @RequestBody VisibleCategoriesRequest request) {
    return resolveVisibleCategories(request);
  }

  @Operation(operationId = "aclResolveViews")
  @PostMapping(value = "/api/acl/resolve-views", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResolveViewsResponse resolveViewsEndpoint(
      @Valid @RequestBody ResolveViewsRequest request) {
    return resolveViews(request);
  }
}
