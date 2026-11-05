/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import jakarta.servlet.http.HttpSession;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class IdpLoginSessionManagerTest {

  private IdpLoginSessionManager sessionManager;

  @BeforeEach
  void setUp() {
    sessionManager = new IdpLoginSessionManager();
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  private static UsernamePasswordAuthenticationToken authentication() {
    return UsernamePasswordAuthenticationToken.authenticated("platform:root", null, List.of());
  }

  private static TotpSecondFactorPending pending() {
    return new TotpSecondFactorPending(authentication(), Instant.now());
  }

  private static MockHttpServletRequest requestWithSession() {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/idp/api/login/totp");
    request.setSession(new MockHttpSession());
    return request;
  }

  @Test
  @DisplayName("saveTotpPending：换 session id 后写入标记（无既有会话时创建会话）")
  void saveTotpPending_createsSessionAndWritesMarker() {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/idp/api/login/totp");
    MockHttpServletResponse response = new MockHttpServletResponse();
    TotpSecondFactorPending pending = pending();

    sessionManager.saveTotpPending(pending, request, response);

    HttpSession session = request.getSession(false);
    assertNotNull(session);
    assertSame(pending, session.getAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE));
  }

  @Test
  @DisplayName("readTotpPending：无会话 → null（无标记语义）")
  void readTotpPending_noSession_returnsNull() {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/idp/api/login/totp");

    assertNull(sessionManager.readTotpPending(request));
  }

  @Test
  @DisplayName("readTotpPending：会话有标记 → 读回原实例；属性类型不符 → null")
  void readTotpPending_readsBackSameInstance() {
    MockHttpServletRequest request = requestWithSession();
    TotpSecondFactorPending pending = pending();
    request.getSession().setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, pending);
    assertSame(pending, sessionManager.readTotpPending(request));

    request.getSession().setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, "not-a-pending");
    assertNull(sessionManager.readTotpPending(request));
  }

  @Test
  @DisplayName("replaceTotpPending：会话在场 → 原位替换为新实例（计数回写，不换 session id）")
  void replaceTotpPending_existingSession_replacesInPlace() {
    MockHttpServletRequest request = requestWithSession();
    HttpSession session = request.getSession(false);
    String originalSessionId = session.getId();
    TotpSecondFactorPending original = pending();
    session.setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, original);

    TotpSecondFactorPending updated = original.incrementAttempts();
    sessionManager.replaceTotpPending(updated, request);

    assertSame(updated, session.getAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE));
    assertEquals(
        1,
        ((TotpSecondFactorPending) session.getAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE))
            .attempts());

    assertEquals(originalSessionId, session.getId());
  }

  @Test
  @DisplayName("replaceTotpPending：无会话 → 无操作（与「无标记」语义一致）")
  void replaceTotpPending_noSession_noOp() {
    MockHttpServletRequest request = new MockHttpServletRequest("POST", "/idp/api/login/totp");

    assertDoesNotThrow(() -> sessionManager.replaceTotpPending(pending(), request));
    assertNull(request.getSession(false));
  }

  @Test
  @DisplayName("clearTotpPending：有会话清除标记；无会话无操作")
  void clearTotpPending_removesMarker() {
    MockHttpServletRequest request = requestWithSession();
    request.getSession().setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, pending());

    sessionManager.clearTotpPending(request);
    assertNull(request.getSession().getAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE));

    MockHttpServletRequest noSession = new MockHttpServletRequest("POST", "/idp/api/login/totp");
    assertDoesNotThrow(() -> sessionManager.clearTotpPending(noSession));
  }

  @Test
  @DisplayName("establish：holder 装配 + 换 session id + saveContext 落 SPRING_SECURITY_CONTEXT + 清残留标记")
  void establish_setsContextAndSavesToSession() {
    MockHttpServletRequest request = requestWithSession();
    request.getSession().setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, pending());
    MockHttpServletResponse response = new MockHttpServletResponse();
    UsernamePasswordAuthenticationToken auth = authentication();

    sessionManager.establish(auth, request, response);

    assertSame(auth, SecurityContextHolder.getContext().getAuthentication());

    assertNotNull(
        request
            .getSession(false)
            .getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));

    assertNull(request.getSession().getAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE));
  }
}
