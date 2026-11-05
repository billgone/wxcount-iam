/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.security;

import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtProperties 单元测试")
class JwtPropertiesTest {

  @Test
  @DisplayName("默认值：accessTokenTtl=15min, issuer=tangka")
  void defaults() {
    JwtProperties props = new JwtProperties();
    assertThat(props.getAccessTokenTtl()).isEqualTo(Duration.ofMinutes(15));
    assertThat(props.getIssuer()).isEqualTo("tangka");
    assertThat(props.getSecretKey()).isNull();
  }

  @Test
  @DisplayName("setSecretKey/getSecretKey")
  void secretKey() {
    JwtProperties props = new JwtProperties();
    assertThat(props.getSecretKey()).isNull();
    props.setSecretKey("test-secret");
    assertThat(props.getSecretKey()).isEqualTo("test-secret");
  }

  @Test
  @DisplayName("setAccessTokenTtl/getAccessTokenTtl")
  void accessTokenTtl() {
    JwtProperties props = new JwtProperties();
    props.setAccessTokenTtl(Duration.ofHours(1));
    assertThat(props.getAccessTokenTtl()).isEqualTo(Duration.ofHours(1));
  }

  @Test
  @DisplayName("setIssuer/getIssuer")
  void issuer() {
    JwtProperties props = new JwtProperties();
    props.setIssuer("my-issuer");
    assertThat(props.getIssuer()).isEqualTo("my-issuer");
  }

  @Test
  @DisplayName("所有字段独立设置")
  void allFields() {
    JwtProperties props = new JwtProperties();
    props.setSecretKey("key-123");
    props.setAccessTokenTtl(Duration.ofMinutes(5));
    props.setIssuer("custom-issuer");

    assertThat(props.getSecretKey()).isEqualTo("key-123");
    assertThat(props.getAccessTokenTtl()).isEqualTo(Duration.ofMinutes(5));
    assertThat(props.getIssuer()).isEqualTo("custom-issuer");
  }
}
