/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.security;

import com.nimbusds.jwt.proc.ExpiredJWTException;
import com.wxcount.common.error.ErrorResponse;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.common.json.Jackson;
import com.wxcount.iam.sdk.error.IamErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(JwtKeyService.class)
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

  private final Jackson jackson;

  public JwtAuthenticationEntryPoint(Jackson jackson) {
    this.jackson = jackson;
  }

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException {
    IamErrorCode code = resolveJwtErrorCode(authException);

    log.info("[jwt-entrypoint] 401 {} reason={}", code.code(), reasonChain(authException));
    UnauthorizedException ex = new UnauthorizedException(code);
    ErrorResponse body = ErrorResponse.of(ex);
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json;charset=UTF-8");
    response.setHeader("WWW-Authenticate", "Bearer");
    response.getWriter().write(jackson.str(body));
  }

  private static String reasonChain(Throwable root) {
    StringBuilder sb = new StringBuilder();
    Throwable current = root;
    int depth = 0;
    while (current != null && depth < 5) {
      if (depth > 0) {
        sb.append(" <- ");
      }
      sb.append(current.getClass().getSimpleName()).append(": ").append(current.getMessage());
      current = current.getCause();
      depth++;
    }
    return sb.toString();
  }

  private static IamErrorCode resolveJwtErrorCode(Throwable authException) {
    Throwable t = authException;
    while (t != null) {
      if (t instanceof ExpiredJWTException) {
        return IamErrorCode.TOKEN_EXPIRED;
      }
      String msg = t.getMessage();
      if (msg != null && msg.toLowerCase(Locale.ROOT).contains("expired")) {
        return IamErrorCode.TOKEN_EXPIRED;
      }
      t = t.getCause();
    }
    return IamErrorCode.TOKEN_INVALID;
  }
}
