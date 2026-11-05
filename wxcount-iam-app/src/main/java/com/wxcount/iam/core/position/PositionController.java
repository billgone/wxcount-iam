/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.position;

import com.wxcount.common.page.PageQuery;
import com.wxcount.common.page.PageResult;
import com.wxcount.iam.sdk.api.iam.PositionApi;
import com.wxcount.iam.sdk.dto.iam.position.PositionCreateRequest;
import com.wxcount.iam.sdk.dto.iam.position.PositionResponse;
import com.wxcount.iam.sdk.dto.iam.position.PositionUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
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
public class PositionController implements PositionApi {

  private static final String POSITION_VIEW = "@aclAuthz.hasOnPosition('IAM_POSITION_VIEW', #id)";
  private static final String POSITION_MANAGE =
      "@aclAuthz.hasOnPosition('IAM_POSITION_MANAGE', #id)";
  private static final String ROOT_POSITION_VIEW =
      "@aclAuthz.hasOnRoot('IAM_POSITION_VIEW', T(com.wxcount.iam.core.acl.ResourceType).IAM_POSITION)";
  private static final String ROOT_POSITION_MANAGE =
      "@aclAuthz.hasOnRoot('IAM_POSITION_MANAGE', T(com.wxcount.iam.core.acl.ResourceType).IAM_POSITION)";

  private final PositionApi positionApi;

  public PositionController(PositionApi positionApi) {
    this.positionApi = positionApi;
  }

  @Override
  public PositionResponse create(PositionCreateRequest request) {
    return positionApi.create(request);
  }

  @Override
  public PositionResponse update(String id, PositionUpdateRequest request) {
    return positionApi.update(id, request);
  }

  @Override
  public void delete(String id) {
    positionApi.delete(id);
  }

  @Override
  public PageResult<PositionResponse> list(String keyword, PageQuery query) {
    return positionApi.list(keyword, query);
  }

  @Override
  public PositionResponse get(String id) {
    return positionApi.get(id);
  }

  @GetMapping(value = "/api/iam/positions", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "list1")
  @PreAuthorize(ROOT_POSITION_VIEW)
  public PageResult<PositionResponse> list(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false, defaultValue = "1") int page,
      @RequestParam(required = false, defaultValue = "20") int size) {
    return list(keyword, new PageQuery(page, size));
  }

  @GetMapping(value = "/api/iam/positions/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "getById")
  @PreAuthorize(POSITION_VIEW)
  public PositionResponse getById(@PathVariable String id) {
    return get(id);
  }

  @PostMapping(value = "/api/iam/positions", produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(operationId = "createEndpoint")
  @PreAuthorize(ROOT_POSITION_MANAGE)
  public PositionResponse createEndpoint(@Valid @RequestBody PositionCreateRequest request) {
    return create(request);
  }

  @PutMapping(value = "/api/iam/positions/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(operationId = "updateEndpoint1")
  @PreAuthorize(POSITION_MANAGE)
  public PositionResponse updateEndpoint(
      @PathVariable String id, @Valid @RequestBody PositionUpdateRequest request) {
    return update(id, request);
  }

  @DeleteMapping("/api/iam/positions/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(operationId = "deleteEndpoint")
  @PreAuthorize(POSITION_MANAGE)
  public void deleteEndpoint(@PathVariable String id) {
    delete(id);
  }
}
