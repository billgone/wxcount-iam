/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.StringUtils;

public final class IdpPublicClientAuthenticationConverter implements AuthenticationConverter {

  @Override
  public Authentication convert(HttpServletRequest request) {
    String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
    if (!StringUtils.hasText(clientId)
        || StringUtils.hasText(request.getHeader(HttpHeaders.AUTHORIZATION))
        || StringUtils.hasText(request.getParameter(OAuth2ParameterNames.CLIENT_SECRET))) {
      return null;
    }
    if (request.getParameterValues(OAuth2ParameterNames.CLIENT_ID).length != 1) {
      throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);
    }
    String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);
    if (AuthorizationGrantType.AUTHORIZATION_CODE.getValue().equals(grantType)) {
      return null;
    }

    @SuppressWarnings("PMD.UseConcurrentHashMap")
    Map<String, Object> additionalParameters = new HashMap<>();
    request
        .getParameterMap()
        .forEach(
            (key, values) -> {
              if (!OAuth2ParameterNames.CLIENT_ID.equals(key)) {
                additionalParameters.put(key, values.length == 1 ? values[0] : values);
              }
            });
    return new OAuth2ClientAuthenticationToken(
        clientId, ClientAuthenticationMethod.NONE, null, additionalParameters);
  }
}
