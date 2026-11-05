/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

public final class IdpPublicClientAuthenticationProvider implements AuthenticationProvider {

  private static final OAuth2Error INVALID_CLIENT_ERROR =
      new OAuth2Error(
          OAuth2ErrorCodes.INVALID_CLIENT,
          "Client authentication failed: client_id",
          "https://datatracker.ietf.org/doc/html/rfc6749#section-3.2.1");

  private final RegisteredClientRepository registeredClientRepository;

  public IdpPublicClientAuthenticationProvider(
      RegisteredClientRepository registeredClientRepository) {
    this.registeredClientRepository = registeredClientRepository;
  }

  @SuppressFBWarnings("BC_UNCONFIRMED_CAST")
  @Override
  public Authentication authenticate(Authentication authentication) {
    OAuth2ClientAuthenticationToken clientAuthentication =
        (OAuth2ClientAuthenticationToken) authentication;
    if (!ClientAuthenticationMethod.NONE.equals(
        clientAuthentication.getClientAuthenticationMethod())) {
      return null;
    }
    Object grantType =
        clientAuthentication.getAdditionalParameters().get(OAuth2ParameterNames.GRANT_TYPE);
    if (AuthorizationGrantType.AUTHORIZATION_CODE.getValue().equals(grantType)) {
      return null;
    }
    String clientId = clientAuthentication.getPrincipal().toString();
    RegisteredClient registeredClient = this.registeredClientRepository.findByClientId(clientId);
    if (registeredClient == null
        || !registeredClient
            .getClientAuthenticationMethods()
            .contains(ClientAuthenticationMethod.NONE)) {
      throw new OAuth2AuthenticationException(INVALID_CLIENT_ERROR);
    }
    return new OAuth2ClientAuthenticationToken(
        registeredClient, ClientAuthenticationMethod.NONE, null);
  }

  @Override
  public boolean supports(Class<?> authentication) {
    return OAuth2ClientAuthenticationToken.class.isAssignableFrom(authentication);
  }
}
