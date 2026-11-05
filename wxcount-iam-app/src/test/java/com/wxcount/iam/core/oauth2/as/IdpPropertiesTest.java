/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class IdpPropertiesTest {

  @Test
  @DisplayName("缺省值：EdDSA / conf/idp-ed25519.pem / 7d 保留期 / login-throttle 5 次 15min TOTP 5 次")
  void defaults() {
    IdpProperties props = new IdpProperties();

    assertNull(props.getIssuer());
    assertEquals(IdpProperties.SigningAlg.EDDSA, props.getAlg());
    assertEquals("conf/idp-ed25519.pem", props.getJwkFile());
    assertEquals(Duration.ofDays(7), props.getRetention());
    assertEquals(5, props.getLoginThrottle().getMaxFailures());
    assertEquals(Duration.ofMinutes(15), props.getLoginThrottle().getLockDuration());
    assertEquals(5, props.getLoginThrottle().getTotpMaxAttempts());
  }

  @Test
  @DisplayName("setter 直改：issuer/alg/jwkFile/retention/loginThrottle 三组字段全量回读")
  void setters_roundTrip() {
    IdpProperties props = new IdpProperties();
    props.setIssuer("https://idp.example.com");
    props.setAlg(IdpProperties.SigningAlg.ES256);
    props.setJwkFile("conf/custom.pem");
    props.setRetention(Duration.ofDays(30));

    assertEquals("https://idp.example.com", props.getIssuer());
    assertEquals(IdpProperties.SigningAlg.ES256, props.getAlg());
    assertEquals("conf/custom.pem", props.getJwkFile());
    assertEquals(Duration.ofDays(30), props.getRetention());

    IdpProperties.LoginThrottle throttle = props.getLoginThrottle();
    throttle.setMaxFailures(3);
    throttle.setLockDuration(Duration.ofMinutes(1));
    throttle.setTotpMaxAttempts(2);
    assertEquals(3, throttle.getMaxFailures());
    assertEquals(Duration.ofMinutes(1), throttle.getLockDuration());
    assertEquals(2, throttle.getTotpMaxAttempts());

    IdpProperties.LoginThrottle replaced = new IdpProperties.LoginThrottle();
    replaced.setMaxFailures(9);
    props.setLoginThrottle(replaced);
    assertSame(replaced, props.getLoginThrottle());
    assertEquals(9, props.getLoginThrottle().getMaxFailures());
  }

  @Test
  @DisplayName("relaxed 绑定：wxcount.iam.idp.login-throttle.* kebab-case → 嵌套组字段")
  void bindsLoginThrottleFromEnvironment() {
    MockEnvironment env =
        new MockEnvironment()
            .withProperty("wxcount.iam.idp.issuer", "https://idp.example.com")
            .withProperty("wxcount.iam.idp.alg", "ES256")
            .withProperty("wxcount.iam.idp.jwk-file", "conf/bound.pem")
            .withProperty("wxcount.iam.idp.retention", "14d")
            .withProperty("wxcount.iam.idp.login-throttle.max-failures", "3")
            .withProperty("wxcount.iam.idp.login-throttle.lock-duration", "60s")
            .withProperty("wxcount.iam.idp.login-throttle.totp-max-attempts", "2");

    IdpProperties props = Binder.get(env).bind("wxcount.iam.idp", IdpProperties.class).get();

    assertEquals("https://idp.example.com", props.getIssuer());
    assertEquals(IdpProperties.SigningAlg.ES256, props.getAlg());
    assertEquals("conf/bound.pem", props.getJwkFile());
    assertEquals(Duration.ofDays(14), props.getRetention());
    assertEquals(3, props.getLoginThrottle().getMaxFailures());
    assertEquals(Duration.ofSeconds(60), props.getLoginThrottle().getLockDuration());
    assertEquals(2, props.getLoginThrottle().getTotpMaxAttempts());
  }
}
