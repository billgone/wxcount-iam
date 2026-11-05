/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.tenant.resolver.TenantResolverFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
public class AuthenticatedTenantContextFilter extends OncePerRequestFilter {

  static final Set<String> ANONYMOUS_PREFIXES =
      Set.of(
          "/api/ping",
          "/api/iam/users/invite/accept",

          "/api/event-subscriptions",
          "/api/admin/events/sync");

  private final TenantContext tenantContext;

  public AuthenticatedTenantContextFilter(TenantContext tenantContext) {
    this.tenantContext = tenantContext;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String tenantCode = authenticatedTenantClaim();
    if (tenantCode == null || isExcluded(request.getRequestURI())) {

      filterChain.doFilter(request, response);
      return;
    }

    try {
      tenantContext.setCurrentTenantCode(tenantCode);
      if (log.isDebugEnabled()) {
        log.debug("auth-tenant.set path={} tenantCode={}", request.getRequestURI(), tenantCode);
      }
      filterChain.doFilter(request, response);
    } finally {
      tenantContext.clear();
    }
  }

  private static String authenticatedTenantClaim() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
      return null;
    }
    String code = jwt.getClaimAsString("tenant");
    return (code == null || code.isBlank()) ? null : code;
  }

  private static boolean isExcluded(String path) {
    for (String prefix : TenantResolverFilter.DEFAULT_EXCLUDED_PREFIXES) {
      if (path.startsWith(prefix) || equalsWithoutTrailingSlash(path, prefix)) {
        return true;
      }
    }
    for (String prefix : ANONYMOUS_PREFIXES) {

      if (path.equals(prefix) || path.startsWith(prefix + "/")) {
        return true;
      }
    }
    return false;
  }

  private static boolean equalsWithoutTrailingSlash(String path, String prefix) {
    return prefix.endsWith("/") && path.equals(prefix.substring(0, prefix.length() - 1));
  }
}
