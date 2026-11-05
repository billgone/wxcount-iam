/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.common.error.ErrorResponse;
import com.wxcount.iam.sdk.error.IamErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IamSecurityExceptionHandlerTest {

  @Test
  void handleAuthorizationDenied_returns403() {
    IamSecurityExceptionHandler handler = new IamSecurityExceptionHandler();
    AuthorizationDeniedException ex = new AuthorizationDeniedException("denied");
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/api/users/1");

    ResponseEntity<ErrorResponse> response = handler.handleAuthorizationDenied(ex, request);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().code()).isEqualTo(IamErrorCode.ACCESS_DENIED.code());
  }
}
