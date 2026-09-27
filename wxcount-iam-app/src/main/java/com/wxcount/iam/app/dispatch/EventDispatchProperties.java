/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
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
          "wxcount.iam.event.dispatch.retry-backoff 不能为空——退避序列即重试上限（缺省 1s/5s/30s/5min/30min），压缩时钟场景配毫秒级短序列");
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
