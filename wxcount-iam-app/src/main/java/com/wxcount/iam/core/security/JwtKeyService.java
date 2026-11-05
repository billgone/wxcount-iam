/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.security;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "wxcount.iam.security.jwt", name = "secret-key")
@EnableConfigurationProperties(JwtProperties.class)
@Slf4j
public class JwtKeyService {

  private final SecretKey secretKey;

  public JwtKeyService(JwtProperties properties) {
    String secret = properties.getSecretKey();
    if (secret == null || secret.isBlank()) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "JWT secret not configured (wxcount.iam.security.jwt.secret-key missing, release must inject via env JWT_SECRET)");
    }
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    if (keyBytes.length < 32) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "JWT secret too short (must be ≥32 bytes, got " + keyBytes.length + " bytes)");
    }
    this.secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
    log.info("jwt.key.loaded keyLength={}", keyBytes.length);
  }

  public SecretKey getSecretKey() {
    return secretKey;
  }
}
