/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.core.oauth2.as.TotpSecondFactorController.TotpSecondFactorRequest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TotpSecondFactorControllerTest {

  private static final String ADMIN_USERNAME = "root";

  @Mock private ObjectProvider<PlatformLoginFlowService> platformLoginFlows;

  @Mock private PlatformLoginFlowService loginFlow;

  private TotpSecondFactorController controller;

  @BeforeEach
  void setUp() {
    controller = new TotpSecondFactorController(platformLoginFlows, new IdpProperties());
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  private static UsernamePasswordAuthenticationToken platformAuth() {
    return UsernamePasswordAuthenticationToken.authenticated(
        "platform:" + ADMIN_USERNAME, null, List.of());
  }

  private static TotpSecondFactorPending pending(int attempts) {
    return new TotpSecondFactorPending(platformAuth(), Instant.now(), attempts);
  }

  private static MockHttpServletRequest requestWithPending(TotpSecondFactorPending pending) {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/idp/api/login/totp");
    MockHttpSession session = new MockHttpSession();
    session.setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, pending);
    request.setSession(session);
    return request;
  }

  private static TotpSecondFactorPending markerOf(MockHttpServletRequest request) {
    return (TotpSecondFactorPending)
        request.getSession(false).getAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE);
  }

  @Test
  @DisplayName("无待验标记（未过密码步/已清除）→ 401，标记语义不外泄")
  void no_pending_marker_401() {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/idp/api/login/totp");

    assertThrows(
        UnauthorizedException.class,
        () ->
            controller.verify(
                new TotpSecondFactorRequest("123456"), request, new MockHttpServletResponse()));
  }

  @Test
  @DisplayName("中间态已过期（TTL 5min）→ 清除标记 + 401（须重走密码步）")
  void expired_pending_cleared_401() {
    TotpSecondFactorPending expired =
        new TotpSecondFactorPending(
            platformAuth(),
            Instant.now().minus(TotpSecondFactorPending.TTL).minus(Duration.ofSeconds(1)));
    MockHttpServletRequest request = requestWithPending(expired);

    assertThrows(
        UnauthorizedException.class,
        () ->
            controller.verify(
                new TotpSecondFactorRequest("123456"), request, new MockHttpServletResponse()));

    assertNull(markerOf(request));
  }

  @Test
  @DisplayName("平台登录面 SPI 缺席（装配不完整）→ fail-closed：清除标记 + 401，绝不放行")
  void spi_absent_fail_closed_401() {
    MockHttpServletRequest request = requestWithPending(pending(0));
    when(platformLoginFlows.getIfAvailable()).thenReturn(null);

    assertThrows(
        UnauthorizedException.class,
        () ->
            controller.verify(
                new TotpSecondFactorRequest("123456"), request, new MockHttpServletResponse()));

    assertNull(markerOf(request));
    verify(loginFlow, never()).verifySecondFactor(any(), any());
  }

  @Test
  @DisplayName("二步校验未通过（未达上限）→ 计数 +1 回写标记（停在二步可重试）+ 401，话术逐次一致")
  void wrong_code_below_max_attempts_marker_updated_401() {
    MockHttpServletRequest request = requestWithPending(pending(0));
    when(platformLoginFlows.getIfAvailable()).thenReturn(loginFlow);

    when(loginFlow.verifySecondFactor(eq(ADMIN_USERNAME), eq(""))).thenReturn(false);

    assertThrows(
        UnauthorizedException.class,
        () ->
            controller.verify(
                new TotpSecondFactorRequest(null), request, new MockHttpServletResponse()));

    TotpSecondFactorPending updated = markerOf(request);
    assertNotNull(updated);
    assertEquals(1, updated.attempts());
  }

  @Test
  @DisplayName("二步错误尝试达上限（缺省 5）→ 中间态作废（标记清除，须重走密码步）+ 401，不暴露剩余次数")
  void wrong_code_reaches_max_attempts_marker_cleared_401() {

    MockHttpServletRequest request = requestWithPending(pending(4));
    when(platformLoginFlows.getIfAvailable()).thenReturn(loginFlow);
    when(loginFlow.verifySecondFactor(eq(ADMIN_USERNAME), eq("000000"))).thenReturn(false);

    assertThrows(
        UnauthorizedException.class,
        () ->
            controller.verify(
                new TotpSecondFactorRequest("000000"), request, new MockHttpServletResponse()));

    assertNull(markerOf(request));
  }

  @Test
  @DisplayName("二步校验通过 → establish 建立会话（SPRING_SECURITY_CONTEXT 落会话）+ markLoginSuccess + 清标记 + 204")
  void correct_code_establishes_session_204() {
    TotpSecondFactorPending pending = pending(2);
    MockHttpServletRequest request = requestWithPending(pending);
    MockHttpServletResponse response = new MockHttpServletResponse();
    when(platformLoginFlows.getIfAvailable()).thenReturn(loginFlow);
    when(loginFlow.verifySecondFactor(eq(ADMIN_USERNAME), eq("123456"))).thenReturn(true);

    var result = controller.verify(new TotpSecondFactorRequest("123456"), request, response);

    assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());

    assertSame(pending.authentication(), SecurityContextHolder.getContext().getAuthentication());
    assertNotNull(
        request
            .getSession(false)
            .getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));

    verify(loginFlow).markLoginSuccess(ADMIN_USERNAME);
    assertNull(markerOf(request));
  }
}
