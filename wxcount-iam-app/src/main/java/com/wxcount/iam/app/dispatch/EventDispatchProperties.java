/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wxcount.iam.event.dispatch")
public class EventDispatchProperties implements InitializingBean {

  private List<Duration> retryBackoff =
      List.of(
          Duration.ofSeconds(1),
          Duration.ofSeconds(5),
          Duration.ofSeconds(30),
          Duration.ofMinutes(5),
          Duration.ofMinutes(30));

  private List<String> callbackAllowlist = List.of();

  @Override
  public void afterPropertiesSet() {
    if (retryBackoff == null || retryBackoff.isEmpty()) {
      throw new IllegalStateException(
          "wxcount.iam.event.dispatch.retry-backoff must not be empty - the backoff sequence is the retry limit (default 1s/5s/30s/5min/30min); configure a millisecond-level short sequence for compressed-clock scenarios");
    }
  }

  public List<Duration> getRetryBackoff() {
    return retryBackoff;
  }

  public void setRetryBackoff(List<Duration> retryBackoff) {
    this.retryBackoff = retryBackoff;
  }

  public List<String> getCallbackAllowlist() {
    return callbackAllowlist;
  }

  public void setCallbackAllowlist(List<String> callbackAllowlist) {
    this.callbackAllowlist = callbackAllowlist;
  }
}
