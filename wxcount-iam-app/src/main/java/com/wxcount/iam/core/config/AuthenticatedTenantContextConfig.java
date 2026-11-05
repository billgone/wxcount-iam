/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.framework.tenant.TenantContext;
import jakarta.servlet.DispatcherType;
import java.util.EnumSet;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "wxcount.tenant.routing", name = "enabled", havingValue = "false")
public class AuthenticatedTenantContextConfig {

  @Bean
  public FilterRegistrationBean<AuthenticatedTenantContextFilter> authenticatedTenantContextFilter(
      TenantContext tenantContext) {
    FilterRegistrationBean<AuthenticatedTenantContextFilter> registration =
        new FilterRegistrationBean<>(new AuthenticatedTenantContextFilter(tenantContext));

    registration.setOrder(-99);
    registration.addUrlPatterns("/*");
    registration.setDispatcherTypes(EnumSet.of(DispatcherType.REQUEST));
    return registration;
  }
}
