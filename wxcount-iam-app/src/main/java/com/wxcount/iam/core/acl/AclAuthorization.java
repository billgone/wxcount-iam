/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component("aclAuthz")
@Slf4j
public class AclAuthorization {

  private final AclCallerResolver callerResolver;
  private final AclService aclService;
  private final AclResolver aclResolver;

  public AclAuthorization(
      AclCallerResolver callerResolver, AclService aclService, AclResolver aclResolver) {
    this.callerResolver = callerResolver;
    this.aclService = aclService;
    this.aclResolver = aclResolver;
  }

  public boolean hasOnUser(String code, String userId) {
    return check(code, ChainNode.instance(ResourceType.IAM_USER.name(), userId));
  }

  public boolean hasOnTeam(String code, String teamId) {
    return check(code, ChainNode.instance(ResourceType.IAM_TEAM.name(), teamId));
  }

  public boolean hasOnPosition(String code, String positionId) {
    return check(code, ChainNode.instance(ResourceType.IAM_POSITION.name(), positionId));
  }

  public boolean hasOnTeamScope(String code, ResourceType resourceType, String teamId) {
    return check(code, ChainNode.scoped(teamId, resourceType.name()));
  }

  public boolean hasOnRoot(String code, ResourceType resourceType) {
    return check(code, ChainNode.scoped(aclService.getRootTeamId(), resourceType.name()));
  }

  private boolean check(String code, ChainNode target) {

    String permission = PermissionCode.fromString(code).name();
    AclSubject caller = callerResolver.currentCaller();
    List<ChainNode> chain = aclService.buildChain(target);
    boolean allowed = aclResolver.resolve(caller, chain, null).contains(permission);
    if (!allowed) {
      log.info(
          "[acl-authz] functional permission denied caller={}:{} target={} code={}",
          caller.subjectType(),
          caller.subjectId(),
          target,
          code);
      throw new ForbiddenException(IamErrorCode.ACCESS_DENIED);
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-authz] functional permission granted caller={}:{} target={} code={}",
          caller.subjectType(),
          caller.subjectId(),
          target,
          code);
    }
    return true;
  }
}
