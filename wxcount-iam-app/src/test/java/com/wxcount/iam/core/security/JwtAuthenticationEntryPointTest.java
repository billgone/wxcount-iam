/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.security;

import com.wxcount.common.json.JacksonHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.core.AuthenticationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationEntryPointTest {

  private final JwtAuthenticationEntryPoint entryPoint =
      new JwtAuthenticationEntryPoint(JacksonHelper.DEFAULT);

  @Test
  @DisplayName("commence: 设 401 + WWW-Authenticate=Bearer + body 含 IAM-1005")
  void commence_writesJson() throws Exception {
    String body = commence(new AuthenticationExceptionImpl("Bad signature"));

    assertTrue(body.contains("IAM-1005"), "body 应含 IAM-1005(TOKEN_INVALID): " + body);
  }

  @Test
  @DisplayName("commence: message 含 'expired' → IAM-1004 TOKEN_EXPIRED（双保险 message 分支）")
  void commence_expiredByMessage() throws Exception {
    String body = commence(new AuthenticationExceptionImpl("Token has expired"));
    assertTrue(body.contains("IAM-1004"), "body 应含 IAM-1004(TOKEN_EXPIRED): " + body);
  }

  @Test
  @DisplayName("commence: cause 链内层 message 含 'expired' → IAM-1004 TOKEN_EXPIRED")
  void commence_expiredByMessageViaCauseChain() throws Exception {
    String body =
        commence(
            new AuthenticationExceptionImpl("outer", new RuntimeException("Token has expired")));
    assertTrue(body.contains("IAM-1004"), "body 应含 IAM-1004(TOKEN_EXPIRED): " + body);
  }

  @Test
  @DisplayName("commence: ExpiredJWTException 类型 → IAM-1004 TOKEN_EXPIRED（类型分支 fast path）")
  void commence_expiredByType() throws Exception {
    String body =
        commence(
            new AuthenticationExceptionImpl(
                "jwt", new com.nimbusds.jwt.proc.ExpiredJWTException("expired")));
    assertTrue(body.contains("IAM-1004"), "body 应含 IAM-1004(TOKEN_EXPIRED): " + body);
  }

  @Test
  @DisplayName("commence: 其他异常 → IAM-1005 TOKEN_INVALID")
  void commence_invalid() throws Exception {
    String body = commence(new AuthenticationExceptionImpl("Bad signature"));
    assertTrue(body.contains("IAM-1005"), "body 应含 IAM-1005(TOKEN_INVALID): " + body);
  }

  private String commence(AuthenticationException exception) throws Exception {
    var req = mock(HttpServletRequest.class);
    var resp = mock(HttpServletResponse.class);
    var sw = new StringWriter();
    var pw = new PrintWriter(sw);
    when(resp.getWriter()).thenReturn(pw);

    entryPoint.commence(req, resp, exception);
    pw.flush();

    verify(resp).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    verify(resp).setContentType("application/json;charset=UTF-8");
    ArgumentCaptor<String> headerCap = ArgumentCaptor.forClass(String.class);
    verify(resp)
        .setHeader(org.mockito.ArgumentMatchers.eq("WWW-Authenticate"), headerCap.capture());
    assertEquals("Bearer", headerCap.getValue());
    return sw.toString();
  }

  private static final class AuthenticationExceptionImpl extends AuthenticationException {
    AuthenticationExceptionImpl(String msg) {
      super(msg);
    }

    AuthenticationExceptionImpl(String msg, Throwable cause) {
      super(msg, cause);
    }
  }
}
