/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.provisioner;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

class HatchetTenantProvisionerTest {

  private HatchetTenantProvisioner provisioner;
  private ListAppender<ILoggingEvent> logEvents;
  private Logger provisionerLogger;

  @BeforeEach
  void setUp() {
    provisioner = new HatchetTenantProvisioner();

    provisionerLogger = (Logger) LoggerFactory.getLogger(HatchetTenantProvisioner.class);
    logEvents = new ListAppender<>();
    logEvents.start();
    provisionerLogger.addAppender(logEvents);
  }

  @Nested
  @DisplayName("B2: 补偿路径零引擎删除调用 + warn 日志含 tenant key")
  class CompensateRollbackB2Tests {

    @Test
    @DisplayName("compensateRollback: 不调删除端点，只打 warn 日志含 tenant key")
    void compensateRollback_noDeleteCall_warnLogContainsKey() {

      provisioner.compensateRollback("test", "tenant_test");

      assertThat(logEvents.list)
          .anyMatch(
              event ->
                  event.getLevel() == Level.WARN
                      && event.getFormattedMessage().contains("tenant_test")
                      && event.getFormattedMessage().contains("docs/18-未来版本积压.md"));
    }

    @Test
    @DisplayName("compensateRollback: 多次调用均只打日志，不抛异常")
    void compensateRollback_multipleCalls_onlyLogsNoException() {

      provisioner.compensateRollback("test1", "tenant_test1");
      provisioner.compensateRollback("test2", "tenant_test2");

      assertThat(logEvents.list).hasSize(2);
    }
  }
}
