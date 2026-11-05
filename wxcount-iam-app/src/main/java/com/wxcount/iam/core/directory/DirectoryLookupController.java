/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.directory;

import com.wxcount.iam.sdk.api.iam.DirectoryLookupApi;
import com.wxcount.iam.sdk.dto.iam.tenant.TenantView;
import com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DirectoryLookupController implements DirectoryLookupApi {

  private final DirectoryLookupApi directoryLookupApi;

  public DirectoryLookupController(DirectoryLookupApi directoryLookupApi) {
    this.directoryLookupApi = directoryLookupApi;
  }

  @Operation(operationId = "listTenants")
  @GetMapping(value = "/api/iam/tenants", produces = MediaType.APPLICATION_JSON_VALUE)
  @Override
  public List<TenantView> listTenants(
      @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
          String bearerToken) {
    return directoryLookupApi.listTenants(bearerToken);
  }

  @Operation(operationId = "findTenant")
  @GetMapping(value = "/api/iam/tenants/{code}", produces = MediaType.APPLICATION_JSON_VALUE)
  @Override
  public TenantView findTenant(
      @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
          String bearerToken,
      @PathVariable String code) {
    return directoryLookupApi.findTenant(bearerToken, code);
  }

  @Operation(operationId = "findUsersByIds")
  @GetMapping(value = "/api/iam/users/by-ids", produces = MediaType.APPLICATION_JSON_VALUE)
  @Override
  public List<UserDirectoryResponse> findUsers(
      @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
          String bearerToken,
      @RequestParam String tenantCode,
      @RequestParam List<String> ids) {
    return directoryLookupApi.findUsers(bearerToken, tenantCode, ids);
  }

  @Operation(operationId = "listTenantUsers")
  @GetMapping(
      value = "/api/iam/tenants/{tenantCode}/users",
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Override
  public List<UserDirectoryResponse> listUsers(
      @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
          String bearerToken,
      @PathVariable String tenantCode) {
    return directoryLookupApi.listUsers(bearerToken, tenantCode);
  }
}
