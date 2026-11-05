/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.directory;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.user.UserDirectoryService;
import com.wxcount.iam.sdk.api.iam.DirectoryLookupApi;
import com.wxcount.iam.sdk.dto.iam.tenant.TenantView;
import com.wxcount.iam.sdk.dto.iam.user.UserDirectoryResponse;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings("PMD.UnusedFormalParameter")
@Service
public class DirectoryLookupFacade implements DirectoryLookupApi {

  private final PltTenantDirectoryReader tenantReader;
  private final UserDirectoryService userDirectoryService;

  public DirectoryLookupFacade(
      PltTenantDirectoryReader tenantReader, UserDirectoryService userDirectoryService) {
    this.tenantReader = tenantReader;
    this.userDirectoryService = userDirectoryService;
  }

  @Override
  public List<TenantView> listTenants(String bearerToken) {
    return tenantReader.listActiveTenants();
  }

  @Override
  public TenantView findTenant(String bearerToken, String code) {
    return tenantReader.findActiveTenant(code).orElseThrow(() -> tenantNotFound(code));
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<UserDirectoryResponse> findUsers(
      String bearerToken, String tenantCode, List<String> ids) {

    tenantReader.findActiveTenant(tenantCode).orElseThrow(() -> tenantNotFound(tenantCode));
    return userDirectoryService.findAllByIdInTenant(tenantCode, ids);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<UserDirectoryResponse> listUsers(String bearerToken, String tenantCode) {

    tenantReader.findActiveTenant(tenantCode).orElseThrow(() -> tenantNotFound(tenantCode));
    return userDirectoryService.findAllByTenant(tenantCode);
  }

  private static NotFoundException tenantNotFound(String code) {
    return new NotFoundException(
        IamErrorCode.TENANT_NOT_FOUND, "Tenant not found or not active: " + code);
  }
}
