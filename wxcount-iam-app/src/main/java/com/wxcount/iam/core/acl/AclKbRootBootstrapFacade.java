/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.dto.iam.acl.KbRootBootstrapGrantRequest;
import com.wxcount.iam.sdk.dto.iam.acl.KbRootBootstrapPrimaryTeamResponse;
import com.wxcount.iam.sdk.error.IamErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class AclKbRootBootstrapFacade {

  private final AclKbRootBootstrapService bootstrapService;
  private final AclService aclService;
  private final AclCallerResolver callerResolver;
  private final TenantContext tenantContext;

  public AclKbRootBootstrapFacade(
      AclKbRootBootstrapService bootstrapService,
      AclService aclService,
      AclCallerResolver callerResolver,
      TenantContext tenantContext) {
    this.bootstrapService = bootstrapService;
    this.aclService = aclService;
    this.callerResolver = callerResolver;
    this.tenantContext = tenantContext;
  }

  @Transactional("iamTransactionManager")
  public void grantCreatorManager(KbRootBootstrapGrantRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    bootstrapService.grantCreatorManager(request.creatorUserId(), request.kbRootCategoryId());
    log.info(
        "[kb-bootstrap-api] grantCreatorManager completed (super caller gate passed) creatorUserId={}"
            + " kbRootCategoryId={}",
        request.creatorUserId(),
        request.kbRootCategoryId());
  }

  @Transactional(value = "iamTransactionManager", readOnly = true)
  public KbRootBootstrapPrimaryTeamResponse resolvePrimaryTeam(String userId) {
    aclService.requireSuperCaller(caller());
    return new KbRootBootstrapPrimaryTeamResponse(bootstrapService.resolvePrimaryTeamId(userId));
  }

  private AclSubject caller() {
    return callerResolver.currentCaller();
  }

  private void requireTenantMatch(String tenantCode) {
    if (!tenantContext.getCurrentTenantCode().equals(tenantCode)) {
      log.info(
          "[kb-bootstrap-api] tenant mismatch rejected: request tenantCode={} authenticated tenant={}",
          tenantCode,
          tenantContext.getCurrentTenantCode());
      throw new BadRequestException(IamErrorCode.TENANT_CODE_MISMATCH);
    }
  }
}
