/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.common.json.JacksonHelper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityConfigConverterTest {

  @Test
  @DisplayName("JWT → AuthenticationToken（默认转换；13A 起不做 roles→authority 映射）")
  void jwtToAuthenticationToken_defaultConversion() {
    SecurityConfig config = new SecurityConfig(JacksonHelper.DEFAULT);
    Converter<Jwt, AbstractAuthenticationToken> converter = config.jwtAuthenticationConverter();

    Jwt jwt =
        Jwt.withTokenValue("token")
            .header("alg", "HS256")
            .claim("sub", "1")
            .claim("user_id", 1L)
            .claim("tenant_code", "guolian")
            .build();

    AbstractAuthenticationToken auth = converter.convert(jwt);
    assertNotNull(auth);
    assertNotNull(auth.getPrincipal(), "principal 应非空（Jwt）");

    assertTrue(
        auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().startsWith("ROLE_")),
        "不应含 ROLE_ authority（13A 起令牌去角色）: " + auth.getAuthorities());
  }
}
