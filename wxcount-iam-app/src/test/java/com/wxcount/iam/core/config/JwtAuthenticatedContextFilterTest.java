/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.tenant.TenantContextNotSetException;
import com.wxcount.framework.tenant.TenantErrorCode;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.core.framework.web.UserContext;
import com.wxcount.iam.core.user.UserFacade;
import jakarta.servlet.FilterChain;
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
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JwtAuthenticatedContextFilterTest {

  @Mock private UserFacade userFacade;

  @Mock private TenantContext tenantContext;

  @Mock private HttpServletRequest request;

  @Mock private HttpServletResponse response;

  @Mock private FilterChain filterChain;

  private JwtAuthenticatedContextFilter filter;

  @BeforeEach
  void setUp() {
    filter = new JwtAuthenticatedContextFilter(userFacade, tenantContext);
    UserContext.clear();
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDown() {
    UserContext.clear();
    SecurityContextHolder.clearContext();
  }

  private void setSecurityContext(String userId, String tenantCode) {
    setAuthenticationWithJwt(buildJwt(userId, tenantCode, true));
  }

  private static Jwt buildJwt(String userId, String tenantCode, boolean withTenant) {
    var builder =
        Jwt.withTokenValue("test-token")
            .header("alg", "HS256")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600));
    if (userId != null) {
      builder.claim("user_id", userId);
    }
    if (withTenant) {
      builder.claim("tenant", tenantCode);
    }
    return builder.build();
  }

  private void setAuthenticationWithJwt(Jwt jwt) {
    Authentication auth = mock(Authentication.class);
    when(auth.getPrincipal()).thenReturn(jwt);
    SecurityContextHolder.getContext().setAuthentication(auth);
  }

  private static ch.qos.logback.classic.Level enableDebugLogging() {
    var logger =
        (ch.qos.logback.classic.Logger)
            LoggerFactory.getLogger(JwtAuthenticatedContextFilter.class);
    var originalLevel = logger.getLevel();
    logger.setLevel(ch.qos.logback.classic.Level.DEBUG);
    return originalLevel;
  }

  private static void restoreLogging(ch.qos.logback.classic.Level originalLevel) {
    ((ch.qos.logback.classic.Logger) LoggerFactory.getLogger(JwtAuthenticatedContextFilter.class))
        .setLevel(originalLevel);
  }

  private void stubResolvedTenant(String tenantCode) {
    when(tenantContext.getCurrentTenantCode()).thenReturn(tenantCode);
  }

  @Test
  @DisplayName("无认证信息时跳过")
  void no_auth_skips() throws Exception {
    filter.doFilterInternal(request, response, filterChain);
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(userFacade);
  }

  @Test
  @DisplayName("有 JWT 且 tenant 匹配时调用 userFacade.newUserContext 并设置上下文")
  void with_jwt_calls_facade_and_sets_context() throws Exception {
    setSecurityContext("123", "guolian");
    stubResolvedTenant("guolian");

    IamUserContext mockCtx = new IamUserContext("guolian", "123");
    when(userFacade.newUserContext(eq("123"), eq("guolian"))).thenReturn(mockCtx);

    doAnswer(
            invocation -> {
              IamUserContext ctx = IamUserContext.get();
              assertNotNull(ctx);
              assertEquals("guolian", ctx.getTenantCode());
              assertEquals("123", ctx.getUserId());
              return null;
            })
        .when(filterChain)
        .doFilter(request, response);

    filter.doFilterInternal(request, response, filterChain);

    verify(userFacade).newUserContext("123", "guolian");
  }

  @Test
  @DisplayName("finally 块清理 context")
  void finally_clears_context() throws Exception {
    setSecurityContext("456", "minsheng");
    stubResolvedTenant("minsheng");

    IamUserContext mockCtx = new IamUserContext("minsheng", "456");
    when(userFacade.newUserContext("456", "minsheng")).thenReturn(mockCtx);

    filter.doFilterInternal(request, response, filterChain);

    assertNull(IamUserContext.get());
  }

  @Test
  @DisplayName("DEBUG 日志启用时执行 log.debug(L58 true 分支)")
  void with_jwt_debug_log_enabled() throws Exception {
    setSecurityContext("789", "guolian");
    stubResolvedTenant("guolian");

    var originalLevel = enableDebugLogging();
    try {
      IamUserContext mockCtx = new IamUserContext("guolian", "789");
      when(userFacade.newUserContext("789", "guolian")).thenReturn(mockCtx);
      filter.doFilterInternal(request, response, filterChain);
      verify(userFacade).newUserContext("789", "guolian");
    } finally {
      restoreLogging(originalLevel);
    }
  }

  @Test
  @DisplayName("JWT tenant 与请求 tenant 不一致（跨租户）→ 403 response + 终止 chain")
  void cross_tenant_mismatch_returns_403() throws Exception {
    setSecurityContext("123", "guolian");

    stubResolvedTenant("minsheng");

    filter.doFilterInternal(request, response, filterChain);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    verifyNoInteractions(userFacade);
    verify(filterChain, never()).doFilter(request, response);
  }

  @Test
  @DisplayName("TenantContext 未解析（excluded 路径）→ 跳过守卫，正常放行")
  void excluded_path_tenant_not_set_skips_guard() throws Exception {
    setSecurityContext("123", "guolian");

    when(tenantContext.getCurrentTenantCode())
        .thenThrow(new TenantContextNotSetException(TenantErrorCode.CONTEXT_NOT_SET));

    filter.doFilterInternal(request, response, filterChain);
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(userFacade);
  }

  @Test
  @DisplayName("excluded 路径 + DEBUG 启用 → jwt.skipContext 日志分支（log.debug true 分支覆盖）")
  void excluded_path_debug_log_enabled() throws Exception {
    setSecurityContext("123", "guolian");
    when(tenantContext.getCurrentTenantCode())
        .thenThrow(new TenantContextNotSetException(TenantErrorCode.CONTEXT_NOT_SET));

    var originalLevel = enableDebugLogging();
    try {
      filter.doFilterInternal(request, response, filterChain);
      verify(filterChain).doFilter(request, response);
      verifyNoInteractions(userFacade);
    } finally {
      restoreLogging(originalLevel);
    }
  }

  @Test
  @DisplayName("JWT tenant claim 为空白串（平台超管 token）→ 不参与租户匹配，守卫放行")
  void blank_tenant_claim_bypasses_guard() throws Exception {
    setSecurityContext("123", "");

    stubResolvedTenant("guolian");

    IamUserContext mockCtx = new IamUserContext("", "123");
    when(userFacade.newUserContext("123", "")).thenReturn(mockCtx);

    filter.doFilterInternal(request, response, filterChain);

    verify(userFacade).newUserContext("123", "");
    verify(filterChain).doFilter(request, response);
    verify(response, never()).sendError(anyInt());
  }

  @Test
  @DisplayName("JWT tenant claim 缺失（null）→ 同 blank 语义（匿名），守卫放行不设租户守卫")
  void missing_tenant_claim_bypasses_guard() throws Exception {
    setAuthenticationWithJwt(buildJwt("123", null, false));
    stubResolvedTenant("guolian");

    IamUserContext mockCtx = new IamUserContext(null, "123");
    when(userFacade.newUserContext("123", null)).thenReturn(mockCtx);

    filter.doFilterInternal(request, response, filterChain);

    verify(userFacade).newUserContext("123", null);
    verify(filterChain).doFilter(request, response);
    verify(response, never()).sendError(anyInt());
  }

  @Test
  @DisplayName(
      "无 user_id claim（client_credentials）+ DEBUG 启用 → jwt.noUserId 日志分支，不设 IamUserContext")
  void client_credentials_no_user_id_debug_log() throws Exception {
    setAuthenticationWithJwt(buildJwt(null, "guolian", true));
    stubResolvedTenant("guolian");

    var originalLevel = enableDebugLogging();
    try {
      filter.doFilterInternal(request, response, filterChain);
      verify(filterChain).doFilter(request, response);
      verifyNoInteractions(userFacade);
      assertNull(IamUserContext.get());
    } finally {
      restoreLogging(originalLevel);
    }
  }
}
