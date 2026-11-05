/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.common.error.ErrorResponse;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.iam.sdk.error.IamErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class IamSecurityExceptionHandler {

  @ExceptionHandler(AuthorizationDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAuthorizationDenied(
      AuthorizationDeniedException ex, HttpServletRequest request) {
    log.warn("security.accessDenied uri={}", request.getRequestURI());
    ForbiddenException fex = new ForbiddenException(IamErrorCode.ACCESS_DENIED);
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse.of(fex));
  }
}
