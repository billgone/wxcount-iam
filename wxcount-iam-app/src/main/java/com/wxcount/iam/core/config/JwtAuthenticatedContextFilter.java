/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.tenant.TenantContextNotSetException;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.core.framework.web.UserContext;
import com.wxcount.iam.core.user.UserFacade;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@ConditionalOnBean(UserFacade.class)
@Slf4j
public class JwtAuthenticatedContextFilter extends OncePerRequestFilter {

  final UserFacade userFacade;
  final TenantContext tenantContext;

  public JwtAuthenticatedContextFilter(UserFacade userFacade, TenantContext tenantContext) {
    this.userFacade = userFacade;
    this.tenantContext = tenantContext;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null
        && auth.getPrincipal() instanceof Jwt jwt
        && !processJwtContext(jwt, response)) {

      return;
    }

    try {
      filterChain.doFilter(request, response);
    } finally {
      UserContext.clear();
    }
  }

  private boolean processJwtContext(Jwt jwt, HttpServletResponse response) throws IOException {
    String tenantCode = tenantClaimOf(jwt);
    if (!isTenantContextSet()) {
      if (log.isDebugEnabled()) {
        log.debug("jwt.skipContext excluded path (no tenant context) tenantCode={}", tenantCode);
      }
      return true;
    }
    if (!enforceTenantMatch(tenantCode, response)) {
      return false;
    }
    Object userIdClaim = jwt.getClaim("user_id");
    if (userIdClaim != null) {

      String userId = String.valueOf(userIdClaim);
      IamUserContext ctx = userFacade.newUserContext(userId, tenantCode);
      IamUserContext.set(ctx);
      if (log.isDebugEnabled()) {
        log.debug("jwt.contextSet userId={} tenantCode={}", userId, tenantCode);
      }
    } else if (log.isDebugEnabled()) {
      log.debug("jwt.noUserId client_credentials mode, tenantCode={}", tenantCode);
    }
    return true;
  }

  private static String tenantClaimOf(Jwt jwt) {
    return jwt.getClaimAsString("tenant");
  }

  private boolean isTenantContextSet() {
    try {
      tenantContext.getCurrentTenantCode();
      return true;
    } catch (TenantContextNotSetException e) {
      return false;
    }
  }

  private boolean enforceTenantMatch(String jwtTenantCode, HttpServletResponse response)
      throws IOException {
    if (jwtTenantCode == null || jwtTenantCode.isBlank()) {
      return true;
    }
    String resolvedTenant = tenantContext.getCurrentTenantCode();
    if (!jwtTenantCode.equals(resolvedTenant)) {

      log.warn(
          "jwt.tenantMismatch jwtTenant={} resolvedTenant={} → 403", jwtTenantCode, resolvedTenant);
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      return false;
    }
    return true;
  }
}
