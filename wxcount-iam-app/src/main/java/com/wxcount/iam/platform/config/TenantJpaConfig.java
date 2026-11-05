/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.config;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManagerFactory;
import java.util.HashSet;
import java.util.Set;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.util.ClassUtils;

@Slf4j
@Configuration
@ConditionalOnProperty(
    prefix = "wxcount.tenant.routing",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
@EnableTransactionManagement
@EnableJpaRepositories(
    basePackages = "com.wxcount.iam.platform.system.repository",
    entityManagerFactoryRef = "tenantEntityManagerFactory")
public class TenantJpaConfig {

  private static final Set<String> EXCLUDED_PACKAGE_PREFIXES =
      Set.of("com.wxcount.iam.platform.entity", "com.wxcount.iam.core.", "org.hibernate.");

  @Bean(name = "tenantEntityManagerFactory")
  public LocalContainerEntityManagerFactoryBean tenantEntityManagerFactory(
      @Qualifier("tenantRoutingDataSource") DataSource tenantRoutingDataSource,
      JpaProperties jpaProperties) {
    LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
    factory.setDataSource(tenantRoutingDataSource);

    Set<String> entityPackages = scanEntityPackages();
    factory.setPackagesToScan(entityPackages.toArray(new String[0]));

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    factory.setJpaVendorAdapter(vendorAdapter);

    @SuppressWarnings("PMD.UseConcurrentHashMap")
    java.util.Map<String, Object> props = new java.util.HashMap<>(jpaProperties.getProperties());

    props.remove("hibernate.default_schema");
    props.putIfAbsent("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

    props.putIfAbsent("hibernate.boot.allow_jdbc_metadata_access", "false");
    factory.setJpaPropertyMap(props);

    return factory;
  }

  private Set<String> scanEntityPackages() {
    Set<String> packages = new HashSet<>();
    ClassPathScanningCandidateComponentProvider scanner =
        new ClassPathScanningCandidateComponentProvider(false);
    scanner.addIncludeFilter(new AnnotationTypeFilter(Entity.class));

    for (org.springframework.beans.factory.config.BeanDefinition candidate :
        scanner.findCandidateComponents("com.wxcount")) {
      String className = candidate.getBeanClassName();
      String packageName = ClassUtils.getPackageName(className);

      if (isExcluded(packageName)) {
        continue;
      }

      packages.add(packageName);
    }

    log.info("tenant.entity.packages scanned: count={}, packages={}", packages.size(), packages);
    return packages;
  }

  private boolean isExcluded(String packageName) {
    for (String prefix : EXCLUDED_PACKAGE_PREFIXES) {
      if (packageName.startsWith(prefix)) {
        return true;
      }
    }
    return false;
  }

  @Bean(name = "transactionManager")
  @Primary
  public PlatformTransactionManager transactionManager(
      @Qualifier("tenantEntityManagerFactory") EntityManagerFactory tenantEntityManagerFactory) {
    return new JpaTransactionManager(tenantEntityManagerFactory);
  }
}
