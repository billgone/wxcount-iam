/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.core.oauth2.as.IdpLoginDomains;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class PltAdminJwtSupport {

  private static final String ROLES_CLAIM = "roles";

  public String usernameOf(Jwt jwt) {
    String subject = jwt.getSubject();
    if (IdpLoginDomains.isPlatformPrincipal(subject)) {
      return IdpLoginDomains.platformAdminUsername(subject);
    }
    throw new UnauthorizedException(IamErrorCode.TOKEN_INVALID);
  }

  public Long adminIdOf(Jwt jwt) {
    Object claim = jwt.getClaim(IdpLoginDomains.ADMIN_ID_CLAIM);
    return claim instanceof Number value ? value.longValue() : null;
  }

  public PltAdminRole roleOf(Jwt jwt) {
    List<String> roles = jwt.getClaimAsStringList(ROLES_CLAIM);
    if (roles != null) {
      for (String value : roles) {
        for (PltAdminRole role : PltAdminRole.values()) {
          if (role.name().equals(value)) {
            return role;
          }
        }
      }
    }
    return PltAdminRole.ADMIN;
  }

  public boolean isSuperAdmin(Jwt jwt) {
    return roleOf(jwt) == PltAdminRole.SUPER_ADMIN;
  }
}
