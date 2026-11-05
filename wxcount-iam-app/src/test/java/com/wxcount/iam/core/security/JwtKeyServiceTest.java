/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.security;

import com.wxcount.common.exception.SystemException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtKeyServiceTest {

  private static final String DEV_SECRET =
      envOrDefault("TANGKA_IT_JWT_SECRET", "tangka-dev-jwt-secret-32bytes-minimum!!");

  private static String envOrDefault(String key, String fallback) {
    String v = System.getenv(key);
    return (v != null && !v.isBlank()) ? v : fallback;
  }

  @Test
  @DisplayName("有效 secret（≥32 bytes）加载成功 + HmacSHA256 算法")
  void loadsValidSecret() {
    JwtProperties props = new JwtProperties();
    props.setSecretKey(DEV_SECRET);
    JwtKeyService svc = new JwtKeyService(props);
    assertNotNull(svc.getSecretKey());
    assertEquals("HmacSHA256", svc.getSecretKey().getAlgorithm());
  }

  @Test
  @DisplayName("secret 缺失（null）→ fail-fast SystemException")
  void failFastWhenSecretMissing() {
    JwtProperties props = new JwtProperties();

    assertThrows(SystemException.class, () -> new JwtKeyService(props));
  }

  @Test
  @DisplayName("secret 空白 → fail-fast SystemException")
  void failFastWhenSecretBlank() {
    JwtProperties props = new JwtProperties();
    props.setSecretKey("   ");
    assertThrows(SystemException.class, () -> new JwtKeyService(props));
  }

  @Test
  @DisplayName("secret 过短（<32 bytes）→ fail-fast SystemException（HS256 要求 ≥32 bytes）")
  void failFastWhenSecretTooShort() {
    JwtProperties props = new JwtProperties();
    props.setSecretKey("short");
    assertThrows(SystemException.class, () -> new JwtKeyService(props));
  }
}
