/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.sdk.error.IamErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("平台管理员 JWT 解析支持件")
class PltAdminJwtSupportTest {

  private Jwt platformJwt(String sub, Object roles, Object adminId) {
    var b =
        Jwt.withTokenValue("t")
            .header("alg", "EdDSA")
            .subject(sub)
            .claim("tenant", "")
            .claim("roles", roles);
    if (adminId != null) {
      b.claim("admin_id", adminId);
    }
    return b.build();
  }

  @Test
  void usernameOf_stripsPlatformPrefix() {
    assertThat(new PltAdminJwtSupport().usernameOf(platformJwt("platform:superadmin", null, 1L)))
        .isEqualTo("superadmin");
  }

  @Test
  void usernameOf_nonPlatformPrincipal_throws() {
    assertThatThrownBy(
            () -> new PltAdminJwtSupport().usernameOf(platformJwt("user-123", null, null)))
        .isInstanceOf(com.wxcount.common.exception.BusinessException.class)
        .hasMessageContaining(IamErrorCode.TOKEN_INVALID.messageKey());
  }

  @Test
  void roleOf_readsRoleClaim() {
    var jwt = platformJwt("platform:x", java.util.List.of("PLATFORM_ADMIN", "OPERATOR"), 9L);
    assertThat(new PltAdminJwtSupport().roleOf(jwt)).isEqualTo(PltAdminRole.OPERATOR);
  }

  @Test
  void roleOf_absentRole_fallsBackAdmin() {
    var jwt = platformJwt("platform:x", java.util.List.of("PLATFORM_ADMIN"), 9L);
    assertThat(new PltAdminJwtSupport().roleOf(jwt)).isEqualTo(PltAdminRole.ADMIN);
  }

  @Test
  void roleOf_nullRoleClaim_fallsBackAdmin() {
    var jwt = platformJwt("platform:x", null, 9L);
    assertThat(new PltAdminJwtSupport().roleOf(jwt)).isEqualTo(PltAdminRole.ADMIN);
  }

  @Test
  void isSuperAdmin_trueOnlyForSuperRole() {
    var sup = platformJwt("platform:x", java.util.List.of("PLATFORM_ADMIN", "SUPER_ADMIN"), 1L);
    var op = platformJwt("platform:y", java.util.List.of("PLATFORM_ADMIN", "OPERATOR"), 2L);
    assertThat(new PltAdminJwtSupport().isSuperAdmin(sup)).isTrue();
    assertThat(new PltAdminJwtSupport().isSuperAdmin(op)).isFalse();
  }

  @Test
  void adminIdOf_readsAdminIdClaim() {
    assertThat(new PltAdminJwtSupport().adminIdOf(platformJwt("platform:x", null, 42L)))
        .isEqualTo(42L);
  }

  @Test
  void adminIdOf_absentClaim_returnsNull() {
    assertThat(new PltAdminJwtSupport().adminIdOf(platformJwt("platform:x", null, null))).isNull();
  }

  @Test
  void adminIdOf_nonNumericValue_returnsNull() {
    var jwt = platformJwt("platform:x", java.util.List.of("PLATFORM_ADMIN"), "abc");
    assertThat(new PltAdminJwtSupport().adminIdOf(jwt)).isNull();
  }
}
