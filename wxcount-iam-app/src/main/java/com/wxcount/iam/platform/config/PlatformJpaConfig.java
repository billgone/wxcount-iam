/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.config;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableScheduling
@EntityScan(basePackages = "com.wxcount.iam.platform.entity")
@EnableJpaRepositories(
    basePackages = "com.wxcount.iam.platform.repository",
    entityManagerFactoryRef = "sharedEntityManager",
    transactionManagerRef = "sharedTxManager")
public class PlatformJpaConfig {

  @Bean(name = "sharedEntityManager")
  public LocalContainerEntityManagerFactoryBean sharedEntityManager(
      @Qualifier("sharedDataSource") DataSource sharedDataSource, JpaProperties jpaProperties) {

    LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
    factory.setDataSource(sharedDataSource);
    factory.setPersistenceUnitName("shared");
    factory.setPackagesToScan("com.wxcount.iam.platform.entity");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    factory.setJpaVendorAdapter(vendorAdapter);

    @SuppressWarnings("PMD.UseConcurrentHashMap")
    java.util.Map<String, Object> props = new java.util.HashMap<>(jpaProperties.getProperties());
    props.remove("hibernate.default_schema");
    props.putIfAbsent("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
    factory.setJpaPropertyMap(props);

    return factory;
  }

  @Bean(name = "sharedTxManager")
  public PlatformTransactionManager sharedTxManager(
      @Qualifier("sharedEntityManager") EntityManagerFactory sharedEntityManager) {
    return new JpaTransactionManager(sharedEntityManager);
  }
}
