/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.config;

import com.wxcount.iam.core.security.JwtKeyService;
import java.lang.reflect.Method;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import static org.junit.jupiter.api.Assertions.*;

class PlatformSecurityConfigTest {

  @Test
  @DisplayName("platformSecurityFilterChain 方法上 @Order(1) 存在（先于 tenant chain）")
  void testFilterChainMethodHasOrder1() throws NoSuchMethodException {
    Method method =
        PlatformSecurityConfig.class.getMethod("platformSecurityFilterChain", HttpSecurity.class);
    Order order = method.getAnnotation(Order.class);
    assertNotNull(order, "platformSecurityFilterChain 必须标注 @Order");
    assertEquals(1, order.value(), "platform chain 必须 @Order(1) 先于 tenant chain（无 @Order）");
  }

  @Test
  @DisplayName("类上 @ConditionalOnBean(JwtKeyService.class) 存在（仅 JWT 配置时装配）")
  void testConditionalOnJwtKeyService() {
    ConditionalOnBean conditional =
        PlatformSecurityConfig.class.getAnnotation(ConditionalOnBean.class);
    assertNotNull(conditional, "PlatformSecurityConfig 必须标注 @ConditionalOnBean");
    assertArrayEquals(
        new Class<?>[] {JwtKeyService.class},
        conditional.value(),
        "必须仅当 JwtKeyService 存在时装配（test profile 无 JWT secret 时跳过）");
  }

  @Test
  @DisplayName("类上 @Configuration + @EnableWebSecurity 存在")
  void testConfigurationAnnotations() {
    assertNotNull(
        PlatformSecurityConfig.class.getAnnotation(Configuration.class),
        "PlatformSecurityConfig 必须标注 @Configuration");
    assertNotNull(
        PlatformSecurityConfig.class.getAnnotation(EnableWebSecurity.class),
        "PlatformSecurityConfig 必须标注 @EnableWebSecurity");
  }
}
