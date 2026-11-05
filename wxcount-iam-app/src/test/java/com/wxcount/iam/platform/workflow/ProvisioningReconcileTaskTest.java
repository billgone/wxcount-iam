/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.workflow;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.wxcount.iam.platform.service.TenantDeprovisionService;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProvisioningReconcileTaskTest {

  private static final Duration REPORT_TIMEOUT = Duration.ofMinutes(30);

  private TenantDeprovisionService deprovisionService;
  private ProvisioningReconcileTask task;
  private ListAppender<ILoggingEvent> logEvents;

  @BeforeEach
  void setUp() {
    deprovisionService = mock(TenantDeprovisionService.class);
    task = new ProvisioningReconcileTask(deprovisionService, REPORT_TIMEOUT);
    Logger taskLogger = (Logger) LoggerFactory.getLogger(ProvisioningReconcileTask.class);
    logEvents = new ListAppender<>();
    logEvents.start();
    taskLogger.addAppender(logEvents);
  }

  @Test
  @DisplayName("对账壳：service 返回重发数 → 透传 report-timeout 委派 + warn 留痕，不抛")
  void reconcileStuckDeprovisioning_delegatesToService() {
    when(deprovisionService.reconcileStuckDeprovisioning(REPORT_TIMEOUT)).thenReturn(2);

    assertDoesNotThrow(() -> task.reconcileStuckDeprovisioning());

    verify(deprovisionService).reconcileStuckDeprovisioning(REPORT_TIMEOUT);
    assertThat(logEvents.list)
        .anyMatch(
            event ->
                event.getLevel() == Level.WARN
                    && event.getFormattedMessage().contains("re-published tenant.deleted")
                    && event.getFormattedMessage().contains("2 stuck"));
  }

  @Test
  @DisplayName("对账壳：单轮扫描抛 RuntimeException → 吞掉只记 warn（留痕不吞），调度不被拖死")
  void reconcileStuckDeprovisioning_scanFailure_notRethrown() {
    when(deprovisionService.reconcileStuckDeprovisioning(REPORT_TIMEOUT))
        .thenThrow(new IllegalStateException("scan failed: db down"));

    assertDoesNotThrow(() -> task.reconcileStuckDeprovisioning());

    assertThat(logEvents.list)
        .anyMatch(
            event ->
                event.getLevel() == Level.WARN
                    && event.getFormattedMessage().contains("scan failed")
                    && event.getFormattedMessage().contains("will retry next round"));
  }
}
