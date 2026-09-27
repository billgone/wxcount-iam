package com.wxcount.iam.core;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@AutoConfiguration
@EnableJpaRepositories(
    basePackages = "com.wxcount.iam.core.repository",
    entityManagerFactoryRef = "iamEntityManagerFactory",
    transactionManagerRef = "iamTransactionManager")
public class IamEntitiesAutoConfiguration {}
