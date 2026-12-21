/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import static org.assertj.core.api.Assertions.assertThat;

class WebhookPusherFailureSummaryTest {

  @Test
  @DisplayName("snippet：null 响应体 → 空串（不抛 NPE，失败摘要不留字面 null）")
  void snippet_nullBody_isEmpty() {
    assertThat(WebhookPusher.snippet(null)).isEmpty();
  }

  @Test
  @DisplayName("snippet：短响应体去首尾空白后原样保留")
  void snippet_shortBody_isTrimmed() {
    assertThat(WebhookPusher.snippet("  {\"error\":\"boom\"}\n "))
        .isEqualTo("{\"error\":\"boom\"}");
  }

  @Test
  @DisplayName("snippet：恰好 500 字符不截断、不带省略号（边界含等号）")
  void snippet_exactlyAtLimit_isNotTruncated() {
    String body = "x".repeat(500);

    assertThat(WebhookPusher.snippet(body)).isEqualTo(body);
  }

  @Test
  @DisplayName("snippet：501 字符截断到 500 字符并以省略号收尾")
  void snippet_overLimit_isTruncatedWithEllipsis() {
    String result = WebhookPusher.snippet("x".repeat(501));

    assertThat(result).hasSize(501).startsWith("x".repeat(500)).endsWith("…");
  }

  @Test
  @DisplayName("rootMessage：无包装链时取异常自身消息")
  void rootMessage_noCause_usesOwnMessage() {
    ResourceAccessException e = new ResourceAccessException("Connection refused");

    assertThat(WebhookPusher.rootMessage(e)).isEqualTo("Connection refused");
  }

  @Test
  @DisplayName("rootMessage：多层包装链取最深一层原因的消息")
  void rootMessage_nestedCause_usesDeepestMessage() {
    ResourceAccessException e =
        new ResourceAccessException(
            "I/O error on POST request",
            new IOException("connect timed out", new IOException("connection reset")));

    assertThat(WebhookPusher.rootMessage(e)).isEqualTo("connection reset");
  }

  @Test
  @DisplayName("rootMessage：最深原因没有消息时回退为其简单类名（摘要不留字面 null）")
  void rootMessage_deepestCauseWithoutMessage_fallsBackToSimpleName() {
    ResourceAccessException e =
        new ResourceAccessException("I/O error on POST request", new IOException((String) null));

    assertThat(WebhookPusher.rootMessage(e)).isEqualTo("IOException");
  }
}
