/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.controller;

import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.platform.auth.PlatformAdminAuthFacade;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PlatformAdminLoginControllerTest {

  @Mock private PlatformAdminAuthFacade authFacade;
  @Mock private Jwt jwt;

  private PlatformAdminLoginController controller;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    controller = new PlatformAdminLoginController(authFacade);
  }

  @Test
  @DisplayName("changePassword: platform:<username> principal → 204（不再签发新 token）")
  void changePassword_success() {
    when(jwt.getSubject()).thenReturn("platform:superadmin");

    var response =
        controller.changePassword(
            jwt, new PlatformAdminLoginController.ChangePasswordRequest("current", "new"));

    assertEquals(204, response.getStatusCode().value());
    assertEquals(null, response.getBody());
    verify(authFacade).changePassword("superadmin", "current", "new");
  }

  @Test
  @DisplayName("changePassword: sub 非平台域形态（租户 token/篡改）→ UnauthorizedException(TOKEN_INVALID)")
  void changePassword_nonPlatformSubject() {
    when(jwt.getSubject()).thenReturn("not-platform-form");

    UnauthorizedException ex =
        assertThrows(
            UnauthorizedException.class,
            () ->
                controller.changePassword(
                    jwt, new PlatformAdminLoginController.ChangePasswordRequest("current", "new")));
    assertEquals("IAM-1005", ex.getCode());
  }

  @Test
  @DisplayName("setupTotp: platform principal → 200 + secret + uri（按账号名定位）")
  void setupTotp_success() {
    when(jwt.getSubject()).thenReturn("platform:superadmin");
    when(authFacade.setupTotp("superadmin"))
        .thenReturn(
            new PlatformAdminAuthFacade.TotpSetupResult(
                "JBSWY3DPEHPK3PXP", "otpauth://totp/TangkaPlatform:admin?secret=xxx"));

    var response = controller.setupTotp(jwt);

    assertEquals(200, response.getStatusCode().value());
    assertEquals("JBSWY3DPEHPK3PXP", response.getBody().secret());
    assertTrue(response.getBody().otpAuthUri().contains("admin"));
    verify(authFacade).setupTotp("superadmin");
  }

  @Test
  @DisplayName("setupTotp: sub 缺 platform: 前缀 → UnauthorizedException")
  void setupTotp_invalidSubject() {
    when(jwt.getSubject()).thenReturn("bad");

    assertThrows(UnauthorizedException.class, () -> controller.setupTotp(jwt));
  }

  @Test
  @DisplayName("bindTotp: platform principal → 200 + 恢复码列表")
  void bindTotp_success() {
    when(jwt.getSubject()).thenReturn("platform:superadmin");
    when(authFacade.confirmTotp("superadmin", "secret", "123456"))
        .thenReturn(List.of("rc1", "rc2"));

    var response =
        controller.bindTotp(
            jwt, new PlatformAdminLoginController.BindTotpRequest("secret", "123456"));

    assertEquals(200, response.getStatusCode().value());
    assertEquals(2, response.getBody().recoveryCodes().size());
    assertEquals("rc1", response.getBody().recoveryCodes().get(0));
  }

  @Test
  @DisplayName("bindTotp: sub 为空 → UnauthorizedException")
  void bindTotp_nullSubject() {
    when(jwt.getSubject()).thenReturn(null);

    assertThrows(
        UnauthorizedException.class,
        () ->
            controller.bindTotp(
                jwt, new PlatformAdminLoginController.BindTotpRequest("secret", "123456")));
  }
}
