/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.InternalErrorException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamOauth2Client;
import com.wxcount.iam.core.framework.web.UserContext;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AclCallerResolver {

  private final UserTeamLookup userTeamLookup;
  private final IamOauth2ClientRepository oauth2ClientRepository;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public AclCallerResolver(
      UserTeamLookup userTeamLookup,
      IamOauth2ClientRepository oauth2ClientRepository,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userTeamLookup = userTeamLookup;
    this.oauth2ClientRepository = oauth2ClientRepository;
    this.tenantContext = tenantContext;
  }

  public AclSubject currentCaller() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
      return fromJwt(jwt);
    }

    UserContext userContext = UserContext.get();
    if (userContext != null && userContext.getUserId() != null) {
      String userId = userContext.getUserId();
      Set<String> teamIds = userTeamLookup.findTeamIdsOfUser(userId);
      if (log.isDebugEnabled()) {
        log.debug(
            "[acl-caller] constructing USER caller (UserContext seam) userId={} teamIds={}",
            userId,
            teamIds.size());
      }
      return AclSubject.user(userId, teamIds);
    }
    throw new InternalErrorException(
        IamErrorCode.USER_CONTEXT_TYPE_MISMATCH,
        "ACL caller construction: no JWT auth context and no UserContext (both identity sources missing)");
  }

  private AclSubject fromJwt(Jwt jwt) {
    Object userIdClaim = jwt.getClaim("user_id");
    if (userIdClaim != null) {

      String userId = String.valueOf(userIdClaim);
      Set<String> teamIds = userTeamLookup.findTeamIdsOfUser(userId);
      if (log.isDebugEnabled()) {
        log.debug(
            "[acl-caller] constructing USER caller userId={} teamIds={}", userId, teamIds.size());
      }
      return AclSubject.user(userId, teamIds);
    }
    String clientId = jwt.getClaimAsString("client_id");
    if (clientId == null) {
      throw new InternalErrorException(
          IamErrorCode.USER_CONTEXT_TYPE_MISMATCH,
          "ACL caller construction: JWT has neither user_id nor client_id");
    }
    IamOauth2Client client =
        oauth2ClientRepository
            .findByTenantIdAndClientId(tenantContext.getCurrentTenantCode(), clientId)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.OAUTH2_CLIENT_NOT_FOUND, "Client not found: " + clientId));
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-caller] constructing CLIENT caller clientId={} id={}", clientId, client.getId());
    }
    return AclSubject.client(client.getId());
  }
}
