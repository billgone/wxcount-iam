/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.app.dispatch;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CallbackUrlPolicy {

  private static final String DECIMAL_LABEL = "^\\d+$";

  private static final String HEX_PREFIX_LABEL = "^0x[0-9a-f]+$";

  private final List<String> allowlist;

  @Autowired
  public CallbackUrlPolicy(EventDispatchProperties properties) {
    this(properties.getCallbackAllowlist());
  }

  public CallbackUrlPolicy(List<String> allowlist) {
    this.allowlist = allowlist == null ? List.of() : allowlist;
  }

  public void validate(String rawUrl) {
    if (!StringUtils.hasText(rawUrl)) {
      throw new IllegalArgumentException("callbackUrl 不能为空");
    }
    URI uri;
    try {
      uri = new URI(rawUrl.trim());
    } catch (URISyntaxException e) {
      throw new IllegalArgumentException("callbackUrl 不是合法 URL: " + rawUrl, e);
    }
    String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
    if (!"http".equals(scheme) && !"https".equals(scheme)) {
      throw new IllegalArgumentException("callbackUrl 仅允许 http/https scheme: " + rawUrl);
    }
    String host = uri.getHost();
    if (!StringUtils.hasText(host)) {
      throw new IllegalArgumentException("callbackUrl 缺少 host: " + rawUrl);
    }
    host = host.toLowerCase(Locale.ROOT);
    if (host.endsWith(".")) {
      host = host.substring(0, host.length() - 1);
    }
    if (allowlisted(host)) {
      return;
    }
    if ("localhost".equals(host) || host.endsWith(".localhost")) {
      throw new IllegalArgumentException(
          "callbackUrl 拒绝回环名 host（localhost）——如需放开加入 callback-allowlist: " + rawUrl);
    }
    if (host.endsWith(".local")) {
      throw new IllegalArgumentException(
          "callbackUrl 拒绝 mDNS 本地链路名 host（.local）——如需放开加入 callback-allowlist: " + rawUrl);
    }
    String lastLabel = host.substring(host.lastIndexOf('.') + 1);
    if (host.contains(":")
        || lastLabel.matches(DECIMAL_LABEL)
        || lastLabel.matches(HEX_PREFIX_LABEL)) {
      throw new IllegalArgumentException(
          "callbackUrl 拒绝裸 IP / IP 编码形态 host（SSRF 外探面）——如需放开加入 callback-allowlist: " + rawUrl);
    }
  }

  private boolean allowlisted(String host) {
    for (String entry : allowlist) {
      String suffix = entry.toLowerCase(Locale.ROOT);
      if (host.equals(suffix) || host.endsWith("." + suffix)) {
        return true;
      }
    }
    return false;
  }
}
