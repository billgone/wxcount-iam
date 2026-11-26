/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.InternalErrorException;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wxcount.iam.event.dispatch")
public class EventDispatchProperties implements InitializingBean {

  static final Duration MAX_MESSAGE_HOLD = Duration.ofMinutes(25);

  private List<Duration> retryBackoff =
      List.of(
          Duration.ofSeconds(1),
          Duration.ofSeconds(5),
          Duration.ofSeconds(30),
          Duration.ofMinutes(5),
          Duration.ofMinutes(15));

  private List<String> callbackAllowlist = List.of();

  @Override
  public void afterPropertiesSet() {
    if (retryBackoff == null || retryBackoff.isEmpty()) {
      throw new InternalErrorException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "wxcount.iam.event.dispatch.retry-backoff must not be empty - the backoff sequence is the retry limit (default 1s/5s/30s/5min/15min); configure a millisecond-level short sequence for compressed-clock scenarios");
    }

    Duration totalBackoff = retryBackoff.stream().reduce(Duration.ZERO, Duration::plus);
    Duration pushBudget = WebhookPusher.PUSH_ATTEMPT_BUDGET.multipliedBy(retryBackoff.size() + 1L);
    Duration worstHold = totalBackoff.plus(pushBudget);
    if (worstHold.compareTo(MAX_MESSAGE_HOLD) >= 0) {
      throw new InternalErrorException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "wxcount.iam.event.dispatch.retry-backoff holds one un-acked message for "
              + worstHold
              + " at worst (backoff total "
              + totalBackoff
              + " + push budget "
              + pushBudget
              + ") - must stay under "
              + MAX_MESSAGE_HOLD
              + " (broker consumer_timeout default 30min, safety margin); compress the sequence");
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
