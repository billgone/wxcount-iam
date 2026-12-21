/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import com.sun.net.httpserver.HttpServer;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.common.misc.NanoIdGenerator;
import com.wxcount.framework.event.hub.EventEnvelope;
import com.wxcount.iam.app.dispatch.WebhookPusher.PushResult;
import com.wxcount.iam.app.event.EventSigningService;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;

class WebhookPusherPushFailureTest {

  private static final String CALLBACK_PATH = "/hook";

  private HttpServer server;

  private WebhookPusher pusher;

  @AfterEach
  void tearDown() {
    if (pusher != null) {
      pusher.destroy();
    }
    if (server != null) {
      server.stop(0);
    }
  }

  @Test
  @DisplayName("push：回调回 500 且响应体超长 → 失败摘要含状态码与截断后的响应体")
  void push_non2xxWithLongBody_failureSummaryContainsStatusAndTruncatedBody() throws IOException {
    String longBody = "x".repeat(600);
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext(
        CALLBACK_PATH,
        exchange -> {
          byte[] bytes = longBody.getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(500, bytes.length);
          exchange.getResponseBody().write(bytes);
          exchange.close();
        });
    server.start();
    pusher = new WebhookPusher(signingServiceReturningValidJws());

    PushResult result = pusher.push(envelope(), subscriptionTo(server));

    assertThat(result.ok()).isFalse();
    assertThat(result.error())
        .startsWith("HTTP 500: ")
        .contains("x".repeat(500) + "…")
        .doesNotContain("x".repeat(501))
        .contains(" [iat=")
        .contains(" exp=")
        .contains(" now=");
  }

  @Test
  @DisplayName("push：回调地址连接被拒（桩已关） → 失败摘要以 IO: 开头并带根因消息")
  void push_connectionRefused_failureSummaryStartsWithIoAndRootMessage() throws IOException {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.start();
    String refusedUrl =
        callbackUrl(server.getAddress().getAddress(), server.getAddress().getPort());
    server.stop(0);
    pusher = new WebhookPusher(signingServiceReturningValidJws());

    PushResult result = pusher.push(envelope(), subscriptionTo(refusedUrl));

    assertThat(result.ok()).isFalse();
    assertThat(result.error())
        .startsWith("IO: ")
        .contains(" [iat=")
        .contains(" exp=")
        .contains(" now=");
  }

  @Test
  @DisplayName("destroy：显式关闭底层 HttpClient——关闭后 push 在入口即被拒，不是连接被拒")
  void destroy_closesUnderlyingHttpClient() throws IOException {
    pusher = new WebhookPusher(signingServiceReturningValidJws());

    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext(
        CALLBACK_PATH,
        exchange -> {
          exchange.sendResponseHeaders(200, -1);
          exchange.close();
        });
    server.start();
    EventSubscription subscription = subscriptionTo(server);
    assertThat(pusher.push(envelope(), subscription).ok()).isTrue();

    pusher.destroy();

    PushResult result = pusher.push(envelope(), subscription);
    assertThat(result.ok()).isFalse();
    assertThat(result.error()).startsWith("IO: closed");
  }

  private static EventSigningService signingServiceReturningValidJws() {
    EventSigningService signingService = Mockito.mock(EventSigningService.class);
    long now = Instant.now().getEpochSecond();
    String header = "{\"alg\":\"EdDSA\",\"iat\":" + now + ",\"exp\":" + (now + 300) + "}";
    String compactJws =
        Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(header.getBytes(StandardCharsets.UTF_8))
            + "."
            + Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString("{}".getBytes(StandardCharsets.UTF_8))
            + ".sig";
    Mockito.when(signingService.sign(Mockito.any(byte[].class))).thenReturn(compactJws);
    return signingService;
  }

  private static EventEnvelope envelope() {
    return new EventEnvelope(
        NanoIdGenerator.next(),
        "test.event",
        "tenant-default",
        Instant.now(),
        JacksonHelper.readTree("{}"));
  }

  private static EventSubscription subscriptionTo(HttpServer target) throws IOException {
    return subscriptionTo(
        callbackUrl(target.getAddress().getAddress(), target.getAddress().getPort()));
  }

  private static String callbackUrl(InetAddress address, int port) throws IOException {
    try {
      return new URI("http", null, address.getHostAddress(), port, CALLBACK_PATH, null, null)
          .toString();
    } catch (URISyntaxException e) {
      throw new IOException("cannot build callback URL for " + address, e);
    }
  }

  private static EventSubscription subscriptionTo(String callbackUrl) {
    EventSubscription subscription = new EventSubscription();
    subscription.setCallbackUrl(callbackUrl);
    subscription.setEventTypes(List.of("test.event"));
    return subscription;
  }
}
