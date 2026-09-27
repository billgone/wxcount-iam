/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.app;

import com.wxcount.framework.tenant.TenantContextConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@ConfigurationPropertiesScan
@Import(TenantContextConfiguration.class)

@SuppressWarnings("PMD.UseUtilityClass")
public class WxcountIamApplication {

  public static void main(String[] args) {
    SpringApplication.run(WxcountIamApplication.class, args);
  }
}
