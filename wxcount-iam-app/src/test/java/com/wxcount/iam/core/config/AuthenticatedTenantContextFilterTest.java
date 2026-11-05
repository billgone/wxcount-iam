/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.framework.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

@MockitoSettings(strictness = Strictness.LENIENT)
class AuthenticatedTenantContextFilterTest {

  @Mock private TenantContext tenantContext;

  @Mock private HttpServletRequest request;

  @Mock private HttpServletResponse response;

  @Mock private FilterChain filterChain;

  private AuthenticatedTenantContextFilter filter;

  @BeforeEach
  void setUp() {
    filter = new AuthenticatedTenantContextFilter(tenantContext);
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  private void setAuthenticationWithJwt(Jwt jwt) {
    Authentication auth = mock(Authentication.class);
    when(auth.getPrincipal()).thenReturn(jwt);
    SecurityContextHolder.getContext().setAuthentication(auth);
  }

  private static Jwt buildJwt(String tenant) {
    var builder =
        Jwt.withTokenValue("test-token")
            .header("alg", "HS256")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600))
            .claim("user_id", "user-1");
    if (tenant != null) {
      builder.claim("tenant", tenant);
    }
    return builder.build();
  }

  private void stubPath(String path) {
    when(request.getRequestURI()).thenReturn(path);
  }

  @Test
  @DisplayName("业务路径 + 认证 JWT 带 tenant claim → 设置上下文，链继续，finally 清理")
  void businessPath_withClaim_setsAndClears() throws Exception {
    setAuthenticationWithJwt(buildJwt("guolian"));
    stubPath("/api/acl/visible-categories");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext).setCurrentTenantCode("guolian");
    verify(tenantContext).clear();
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("匿名请求（无 Authentication）→ 不设置，链直接继续")
  void anonymousRequest_noSet() throws Exception {
    stubPath("/api/acl/resolve");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext, never()).setCurrentTenantCode(any());
    verify(tenantContext, never()).clear();
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("claim 缺失（null）→ 不设置（claim 缺失 = 平台/匿名语义）")
  void claimMissing_noSet() throws Exception {
    setAuthenticationWithJwt(buildJwt(null));
    stubPath("/api/acl/resolve-batch");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext, never()).setCurrentTenantCode(any());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("claim 为空串（平台超管 token）→ 不设置")
  void claimBlank_noSet() throws Exception {
    setAuthenticationWithJwt(buildJwt(""));
    stubPath("/api/iam/users/me/permissions");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext, never()).setCurrentTenantCode(any());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("排除路径（本服务匿名面 /api/ping）→ 即便带 claim 也不设置")
  void excludedAnonymousPath_noSet() throws Exception {
    setAuthenticationWithJwt(buildJwt("guolian"));
    stubPath("/api/ping");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext, never()).setCurrentTenantCode(any());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("排除路径（framework 默认 /api/platform/）→ 不设置")
  void excludedFrameworkPath_noSet() throws Exception {
    setAuthenticationWithJwt(buildJwt("guolian"));
    stubPath("/api/platform/admin/tenants");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext, never()).setCurrentTenantCode(any());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("排除路径无尾斜杠形态（/actuator）→ 不设置")
  void excludedPathWithoutTrailingSlash_noSet() throws Exception {
    setAuthenticationWithJwt(buildJwt("guolian"));
    stubPath("/actuator");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext, never()).setCurrentTenantCode(any());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("principal 非 Jwt（预认证形态）→ 不设置")
  void nonJwtPrincipal_noSet() throws Exception {
    Authentication auth = mock(Authentication.class);
    when(auth.getPrincipal()).thenReturn("opaque-string");
    SecurityContextHolder.getContext().setAuthentication(auth);
    stubPath("/api/acl/resolve");

    filter.doFilter(request, response, filterChain);

    verify(tenantContext, never()).setCurrentTenantCode(any());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  @DisplayName("下游链抛异常 → finally 清理仍执行（防线程复用泄漏），异常原样传播")
  void downstreamThrows_clearStillRunsAndPropagates() throws Exception {
    setAuthenticationWithJwt(buildJwt("guolian"));
    stubPath("/api/acl/visible-categories");
    doThrow(new ServletException("downstream boom")).when(filterChain).doFilter(request, response);

    org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> filter.doFilter(request, response, filterChain))
        .isInstanceOf(ServletException.class)
        .hasMessage("downstream boom");

    verify(tenantContext).setCurrentTenantCode("guolian");
    verify(tenantContext).clear();
  }
}
