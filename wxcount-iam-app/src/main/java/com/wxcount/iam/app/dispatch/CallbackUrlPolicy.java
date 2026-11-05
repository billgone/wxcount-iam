/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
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
      throw new IllegalArgumentException("callbackUrl must not be blank");
    }
    URI uri;
    try {
      uri = new URI(rawUrl.trim());
    } catch (URISyntaxException e) {
      throw new IllegalArgumentException("callbackUrl is not a valid URL: " + rawUrl, e);
    }
    String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
    if (!"http".equals(scheme) && !"https".equals(scheme)) {
      throw new IllegalArgumentException("callbackUrl only allows http/https scheme: " + rawUrl);
    }
    String host = uri.getHost();
    if (!StringUtils.hasText(host)) {
      throw new IllegalArgumentException("callbackUrl is missing host: " + rawUrl);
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
          "callbackUrl rejects loopback name host (localhost) - add to callback-allowlist to allow: "
              + rawUrl);
    }
    if (host.endsWith(".local")) {
      throw new IllegalArgumentException(
          "callbackUrl rejects mDNS link-local name host (.local) - add to callback-allowlist to allow: "
              + rawUrl);
    }
    String lastLabel = host.substring(host.lastIndexOf('.') + 1);
    if (host.contains(":")
        || lastLabel.matches(DECIMAL_LABEL)
        || lastLabel.matches(HEX_PREFIX_LABEL)) {
      throw new IllegalArgumentException(
          "callbackUrl rejects bare IP / IP-encoded form host (SSRF probe surface) - add to callback-allowlist to allow: "
              + rawUrl);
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
