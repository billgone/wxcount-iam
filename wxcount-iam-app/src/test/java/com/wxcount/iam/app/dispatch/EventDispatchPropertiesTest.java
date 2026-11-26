/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import com.wxcount.common.exception.InternalErrorException;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventDispatchPropertiesTest {

  private static Duration worstHold(List<Duration> backoff) {
    Duration totalBackoff = backoff.stream().reduce(Duration.ZERO, Duration::plus);
    return totalBackoff.plus(WebhookPusher.PUSH_ATTEMPT_BUDGET.multipliedBy(backoff.size() + 1L));
  }

  @Test
  @DisplayName("缺省退避序列 = 1s/5s/30s/5min/15min（5 项 = 5 次重试上限；尾项 2026-11-18 自 30min 压至 15min）")
  void defaultBackoffSequence() {
    assertThat(new EventDispatchProperties().getRetryBackoff())
        .containsExactly(
            Duration.ofSeconds(1),
            Duration.ofSeconds(5),
            Duration.ofSeconds(30),
            Duration.ofMinutes(5),
            Duration.ofMinutes(15));
  }

  @Test
  @DisplayName("防回退核心断言：缺省序列最坏持有 < 25min，校验上限本身也 < broker 缺省 consumer_timeout 30min")
  void defaultWorstHoldStaysUnderConsumerTimeout() {

    assertThat(worstHold(new EventDispatchProperties().getRetryBackoff()))
        .isLessThan(EventDispatchProperties.MAX_MESSAGE_HOLD);
    assertThat(EventDispatchProperties.MAX_MESSAGE_HOLD).isLessThan(Duration.ofMinutes(30));
    assertThatCode(new EventDispatchProperties()::afterPropertiesSet).doesNotThrowAnyException();
  }

  @Test
  @DisplayName("误配超长序列启动 fail-fast：旧缺省 1s/5s/30s/5min/30min（最坏 ≈37min，超 30min consumer_timeout）")
  void overLongBackoffFailsFast() {
    EventDispatchProperties props = new EventDispatchProperties();
    props.setRetryBackoff(
        List.of(
            Duration.ofSeconds(1),
            Duration.ofSeconds(5),
            Duration.ofSeconds(30),
            Duration.ofMinutes(5),
            Duration.ofMinutes(30)));
    assertThatThrownBy(props::afterPropertiesSet)
        .isInstanceOf(InternalErrorException.class)
        .hasMessageContaining("must stay under PT25M");
  }

  @Test
  @DisplayName("误配空/null 序列启动 fail-fast（零重试直接死信不是合法部署形态）")
  void emptyOrNullBackoffFailsFast() {

    EventDispatchProperties emptyProps = new EventDispatchProperties();
    emptyProps.setRetryBackoff(List.of());
    assertThatThrownBy(emptyProps::afterPropertiesSet)
        .isInstanceOf(InternalErrorException.class)
        .hasMessageContaining("must not be empty");
    EventDispatchProperties nullProps = new EventDispatchProperties();
    nullProps.setRetryBackoff(null);
    assertThatThrownBy(nullProps::afterPropertiesSet)
        .isInstanceOf(InternalErrorException.class)
        .hasMessageContaining("must not be empty");
  }

  @Test
  @DisplayName("IT/e2e 的毫秒级短序列（50ms×5）合法——压缩时钟场景不受持有时长校验影响")
  void compressedClockSequencePasses() {
    EventDispatchProperties props = new EventDispatchProperties();
    props.setRetryBackoff(
        List.of(
            Duration.ofMillis(50),
            Duration.ofMillis(50),
            Duration.ofMillis(50),
            Duration.ofMillis(50),
            Duration.ofMillis(50)));
    assertThatCode(props::afterPropertiesSet).doesNotThrowAnyException();
  }
}
