/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app;

import com.wxcount.framework.tenant.TenantContextConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration
@EnableAutoConfiguration
@ConfigurationPropertiesScan
@ComponentScan(
    basePackages = {"com.wxcount.iam.app", "com.wxcount.iam.core", "com.wxcount.iam.platform"},
    excludeFilters = {

      @Filter(
          type = FilterType.REGEX,
          pattern = "com\\.wxcount\\.iam\\.(core|platform)\\..*TestApplication"),

      @Filter(type = FilterType.CUSTOM, classes = TypeExcludeFilter.class),
      @Filter(type = FilterType.CUSTOM, classes = AutoConfigurationExcludeFilter.class)
    })

@Import({TenantContextConfiguration.class, com.wxcount.hatchet.HatchetWorkflowAutoRegistrar.class})

@SuppressWarnings("PMD.UseUtilityClass")
public class WxcountIamApplication {

  public static void main(String[] args) {
    SpringApplication.run(WxcountIamApplication.class, args);
  }
}
