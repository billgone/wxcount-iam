/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.iam.core.oauth2.as.AuthorizationServerSecurityConfig.ContinueAwareLoginUrlAuthenticationEntryPoint;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthorizationServerSecurityConfigTest {

  @Test
  @DisplayName("entry point：302 /idp/login?continue=<uri?query>（query 为 null 时不带 ?）")
  void entryPoint_encodesContinueTarget() throws Exception {
    var entryPoint = new ContinueAwareLoginUrlAuthenticationEntryPoint("/idp/login");

    HttpServletRequest withQuery =
        request("/oauth2/authorize", "response_type=code&client_id=tangka-user");
    MockHttpServletResponse respWithQuery = new MockHttpServletResponse();
    entryPoint.commence(withQuery, respWithQuery, null);
    String expected =
        "/idp/login?continue="
            + java.net.URLEncoder.encode(
                "/oauth2/authorize?response_type=code&client_id=tangka-user",
                java.nio.charset.StandardCharsets.UTF_8);
    assertEquals(expected, respWithQuery.getRedirectedUrl());

    HttpServletRequest noQuery = request("/oauth2/authorize", null);
    MockHttpServletResponse respNoQuery = new MockHttpServletResponse();
    entryPoint.commence(noQuery, respNoQuery, null);
    String expectedNoQuery =
        "/idp/login?continue="
            + java.net.URLEncoder.encode(
                "/oauth2/authorize", java.nio.charset.StandardCharsets.UTF_8);
    assertEquals(expectedNoQuery, respNoQuery.getRedirectedUrl());
  }

  @Test
  @DisplayName("buildSettings：issuer 已配置显式置值（透传 discovery/token iss）")
  void buildSettings_explicitIssuer() {
    var config = new AuthorizationServerSecurityConfig();
    var props = new IdpProperties();
    props.setIssuer("http://127.0.0.1:28090");

    AuthorizationServerSettings settings =
        org.springframework.test.util.ReflectionTestUtils.invokeMethod(
            config, "buildSettings", props);

    assertEquals("http://127.0.0.1:28090", settings.getIssuer());
    assertEquals("/oauth2/token", settings.getTokenEndpoint());
  }

  @Test
  @DisplayName("buildSettings：issuer 空白 → 不显式置值（按请求推导）")
  void buildSettings_blankIssuer_notSet() {
    var config = new AuthorizationServerSecurityConfig();
    var props = new IdpProperties();
    props.setIssuer("  ");

    AuthorizationServerSettings settings =
        org.springframework.test.util.ReflectionTestUtils.invokeMethod(
            config, "buildSettings", props);

    assertEquals(null, settings.getIssuer());
    assertEquals("/oauth2/token", settings.getTokenEndpoint());
  }

  private HttpServletRequest request(String uri, String queryString) {
    MockHttpServletRequest req = new MockHttpServletRequest("GET", uri);
    req.setRequestURI(uri);
    req.setQueryString(queryString);
    return req;
  }
}
