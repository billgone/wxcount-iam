/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.framework.web.ValidationErrorCode;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CallbackUrlPolicyTest {

  private final CallbackUrlPolicy basePolicy = new CallbackUrlPolicy(List.of());

  private final CallbackUrlPolicy allowPolicy =
      new CallbackUrlPolicy(List.of("localhost", "127.0.0.1", "stub.internal"));

  @Test
  @DisplayName("合法：http(s) 域名 / 栈内服务名（allowlist 外也合法——合法域名不需要放开项）")
  void acceptsValidCallbackUrls() {
    assertThatCode(() -> basePolicy.validate("https://consumer.example.com/hook"))
        .doesNotThrowAnyException();
    assertThatCode(() -> basePolicy.validate("http://api.example.com:8080/cb"))
        .doesNotThrowAnyException();

    assertThatCode(() -> basePolicy.validate("http://wxcount-iam:28080/cb"))
        .doesNotThrowAnyException();

    for (String url :
        new String[] {
          "https://www.example.de/hook",
          "http://www.canada.ca/cb",
          "https://example.be/hook",
          "http://x.cc/cb",
          "https://shop.ee/hook",
        }) {
      assertThatCode(() -> basePolicy.validate(url))
          .as("真实 TLD 域名应放行：%s", url)
          .doesNotThrowAnyException();
    }

    assertThatCode(() -> basePolicy.validate("http://cafe:9000/cb")).doesNotThrowAnyException();
  }

  @Test
  @DisplayName("allowlist 放开：精确匹配（localhost/127.0.0.1）与点锚定后缀（stub.internal 子域）")
  void allowlistExemptsOtherwiseRejectedForms() {
    assertThatCode(() -> allowPolicy.validate("http://localhost:9000/cb"))
        .doesNotThrowAnyException();
    assertThatCode(() -> allowPolicy.validate("http://127.0.0.1:9100/cb"))
        .doesNotThrowAnyException();

    assertThatCode(() -> allowPolicy.validate("http://api.stub.internal/cb"))
        .doesNotThrowAnyException();

    assertThatThrownBy(() -> basePolicy.validate("http://127.0.0.1:9100/cb"))
        .isInstanceOf(BadRequestException.class);
  }

  @Test
  @DisplayName("拒绝：空值 / 非法 URL / 非 http(s) scheme / 缺 host")
  void rejectsMalformedUrls() {
    assertThatThrownBy(() -> basePolicy.validate(null))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("callbackUrl must not be blank")
        .isInstanceOfSatisfying(
            BadRequestException.class,
            e ->
                assertThat(e.getErrorCode())
                    .as("拒绝统一走 VALIDATION_FAILED（i18n {0} 渲染原因进 400 响应体）")
                    .isEqualTo(ValidationErrorCode.VALIDATION_FAILED));
    assertThatThrownBy(() -> basePolicy.validate("   "))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("callbackUrl must not be blank");
    assertThatThrownBy(() -> basePolicy.validate("http://exa mple.com/cb"))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("valid URL");
    assertThatThrownBy(() -> basePolicy.validate("ftp://consumer.example.com/cb"))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("http");
    assertThatThrownBy(() -> basePolicy.validate("file:///etc/passwd"))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("http");
    assertThatThrownBy(() -> basePolicy.validate("http:///no-host"))
        .isInstanceOf(BadRequestException.class)
        .hasMessageContaining("host");
  }

  @Test
  @DisplayName("拒绝：私网/回环/链路本地裸 IP 段与公网裸 IP（allowlist 外一律拒 IP 字面量）")
  void rejectsIpLiteralHosts() {
    for (String url :
        new String[] {
          "http://127.0.0.1:9999/cb",
          "http://10.1.2.3/cb",
          "http://172.16.0.9/cb",
          "http://172.31.255.1/cb",
          "http://192.168.1.1/cb",
          "http://169.254.169.254/latest/meta-data",
          "http://8.8.8.8/cb",
          "http://[::1]/cb",
          "http://[fe80::1]/cb",
        }) {
      assertThatThrownBy(() -> basePolicy.validate(url))
          .as("应拒裸 IP：%s", url)
          .isInstanceOf(BadRequestException.class)
          .hasMessageContaining("bare IP");
    }
  }

  @Test
  @DisplayName("拒绝：IP 编码形态（十进制/十六进制/八进制绕过写法）与回环/本地链路名")
  void rejectsIpEncodingTricksAndLoopbackNames() {
    for (String url :
        new String[] {
          "http://2130706433/cb",
          "http://0x7f000001/cb",
          "http://0177.0.0.1/cb",
          "http://localhost/cb",
          "http://foo.localhost/cb",
          "http://nas.local/cb",
        }) {
      assertThatThrownBy(() -> basePolicy.validate(url))
          .as("应拒编码/回环形态：%s", url)
          .isInstanceOf(BadRequestException.class);
    }
  }
}
