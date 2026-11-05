/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.config;

import com.wxcount.framework.tenant.TenantAutoConfiguration;
import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@AutoConfiguration(after = {DataSourceAutoConfiguration.class, TenantAutoConfiguration.class})
@EnableTransactionManagement
@EntityScan(basePackages = "com.wxcount.iam.core.entity")
public class IamJpaConfig {

  @Bean(name = "sharedDataSource")
  @Primary
  @ConditionalOnMissingBean(name = "sharedDataSource")
  public DataSource sharedDataSource(@Qualifier("dataSource") DataSource dataSource) {
    return dataSource;
  }

  @Bean(name = "iamEntityManagerFactory")
  public LocalContainerEntityManagerFactoryBean iamEntityManagerFactory(
      @Qualifier("sharedDataSource") DataSource sharedDataSource, JpaProperties jpaProperties) {

    LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
    factory.setDataSource(sharedDataSource);
    factory.setPersistenceUnitName("iam");
    factory.setPackagesToScan("com.wxcount.iam.core.entity");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    factory.setJpaVendorAdapter(vendorAdapter);

    @SuppressWarnings("PMD.UseConcurrentHashMap")
    java.util.Map<String, Object> props = new java.util.HashMap<>(jpaProperties.getProperties());
    props.remove("hibernate.default_schema");
    props.putIfAbsent("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
    factory.setJpaPropertyMap(props);

    return factory;
  }

  @Bean(name = "iamTransactionManager")
  public PlatformTransactionManager iamTransactionManager(
      @Qualifier("iamEntityManagerFactory") EntityManagerFactory iamEntityManagerFactory) {
    return new JpaTransactionManager(iamEntityManagerFactory);
  }
}
