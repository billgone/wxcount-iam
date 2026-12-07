/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.InternalErrorException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.api.iam.AclKbRootBootstrapApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AclKbRootBootstrapService implements AclKbRootBootstrapApi {

  private static final String MANAGER_ROLE_CODE = "manager";

  private final IamUserRepository userRepository;
  private final AclService aclService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public AclKbRootBootstrapService(
      IamUserRepository userRepository,
      AclService aclService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userRepository = userRepository;
    this.aclService = aclService;
    this.tenantContext = tenantContext;
  }

  @Override
  public String resolvePrimaryTeamId(String userId) {
    IamUser user = requireUserExists(userId);
    String primaryTeamId = user.getOwnerTeamId();
    if (primaryTeamId == null) {

      throw new InternalErrorException(
          SystemErrorCode.INTERNAL_ERROR,
          "user owner_team_id is NULL (violates D7 NOT NULL invariant): " + userId);
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[kb-bootstrap] resolvePrimaryTeamId userId={} → primaryTeamId={}",
          userId,
          primaryTeamId);
    }
    return primaryTeamId;
  }

  @Override
  public void grantCreatorManager(String creatorUserId, String kbRootCategoryId) {

    requireUserExists(creatorUserId);
    ChainNode target = ChainNode.instance(ResourceType.KB_CATEGORY.name(), kbRootCategoryId);
    aclService.grantSystemInternal(target, SubjectType.USER, creatorUserId, MANAGER_ROLE_CODE);
    log.info(
        "[kb-bootstrap] grantCreatorManager (system internal channel) creatorUserId={} kbRootCategoryId={} role={}",
        creatorUserId,
        kbRootCategoryId,
        MANAGER_ROLE_CODE);
  }

  private IamUser requireUserExists(String userId) {
    return userRepository
        .findById(userId)
        .filter(u -> tenantContext.getCurrentTenantCode().equals(u.getTenantId()))
        .orElseThrow(
            () -> new NotFoundException(IamErrorCode.USER_NOT_FOUND, "user not found: " + userId));
  }
}
