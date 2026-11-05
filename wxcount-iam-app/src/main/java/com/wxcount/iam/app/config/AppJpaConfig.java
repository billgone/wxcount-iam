/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.config;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableJpaRepositories(
    basePackages = "com.wxcount.iam.app",
    entityManagerFactoryRef = "appEntityManagerFactory",
    transactionManagerRef = "appTransactionManager")
public class AppJpaConfig {

  @Bean(name = "appEntityManagerFactory")
  public LocalContainerEntityManagerFactoryBean appEntityManagerFactory(
      @Qualifier("sharedDataSource") DataSource sharedDataSource, JpaProperties jpaProperties) {
    LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
    factory.setDataSource(sharedDataSource);
    factory.setPersistenceUnitName("app");
    factory.setPackagesToScan("com.wxcount.iam.app");

    HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
    factory.setJpaVendorAdapter(vendorAdapter);

    @SuppressWarnings("PMD.UseConcurrentHashMap")
    java.util.Map<String, Object> props = new java.util.HashMap<>(jpaProperties.getProperties());
    props.remove("hibernate.default_schema");
    props.putIfAbsent("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
    factory.setJpaPropertyMap(props);

    return factory;
  }

  @Bean(name = "appTransactionManager")
  public PlatformTransactionManager appTransactionManager(
      @Qualifier("appEntityManagerFactory") EntityManagerFactory appEntityManagerFactory) {
    return new JpaTransactionManager(appEntityManagerFactory);
  }
}
