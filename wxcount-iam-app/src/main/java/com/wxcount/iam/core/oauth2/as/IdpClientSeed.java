/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class IdpClientSeed {

  public static final String TANGKA_USER = "tangka-user";

  public static final String TANGKA_TENANT = "tangka-tenant";
  public static final String TANGKA_PLATFORM = "tangka-platform";

  public static final String TANGKA_DEVTOOLS = "tangka-devtools";

  public static final String TANGKA_SERVICE = "tangka-service";

  public static final String TANGKA_SERVICE_SECRET = "tangka-service-secret";

  public static final String SETTING_AUDIENCE = "idp.audience";

  public static final String SETTING_TENANT = "idp.tenant";

  static final String E2E_WEB_HOST = "http://127.0.0.1:5173";

  private static final String CALLBACK_PATH = "oidc/callback";

  public static final long DEFAULT_ACCESS_TOKEN_TTL_SECONDS = 900;

  static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(7);

  private final RegisteredClientRepository registeredClientRepository;

  private final long accessTokenTtlSeconds;

  public IdpClientSeed(
      RegisteredClientRepository registeredClientRepository,
      @org.springframework.beans.factory.annotation.Value(
              "${wxcount.iam.idp.access-token-ttl-seconds:900}")
          long accessTokenTtlSeconds) {
    this.registeredClientRepository = registeredClientRepository;
    this.accessTokenTtlSeconds = accessTokenTtlSeconds;
  }

  public List<RegisteredClient> firstPartyClients() {
    return List.of(
        client(TANGKA_USER, "user", 5173),
        client(TANGKA_TENANT, "tenant", 5174),
        client(TANGKA_PLATFORM, "platform", 5175),
        client(TANGKA_DEVTOOLS, "devtools", 5176));
  }

  public RegisteredClient machineClient() {
    return machineClient(TANGKA_SERVICE, "guolian");
  }

  public RegisteredClient machineClientFor(String tenantCode) {
    return machineClient(tenantCode + "." + TANGKA_SERVICE, tenantCode);
  }

  private RegisteredClient machineClient(String clientId, String tenantCode) {
    return RegisteredClient.withId(clientId)
        .clientId(clientId)
        .clientIdIssuedAt(java.time.Instant.now())
        .clientSecret("{noop}" + TANGKA_SERVICE_SECRET)
        .clientName(clientId + " (first-party machine)")
        .clientAuthenticationMethods(
            methods -> methods.add(ClientAuthenticationMethod.CLIENT_SECRET_BASIC))
        .authorizationGrantTypes(types -> types.add(AuthorizationGrantType.CLIENT_CREDENTIALS))
        .clientSettings(
            ClientSettings.builder()
                .setting(SETTING_AUDIENCE, clientId)
                .setting(SETTING_TENANT, tenantCode)
                .build())
        .tokenSettings(
            TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofSeconds(accessTokenTtlSeconds))
                .refreshTokenTimeToLive(REFRESH_TOKEN_TTL)
                .reuseRefreshTokens(false)
                .build())
        .build();
  }

  public int ensureSeeded() {
    int seeded = 0;
    for (RegisteredClient client : allSeedClients()) {
      if (registeredClientRepository.findByClientId(client.getClientId()) == null) {
        registeredClientRepository.save(client);
        seeded++;
      }
    }
    if (seeded > 0) {
      log.info("[idp-client-seed] inserted {} first-party client(s)", seeded);
    }
    return seeded;
  }

  private List<RegisteredClient> allSeedClients() {
    List<RegisteredClient> all = new ArrayList<>(firstPartyClients());
    all.add(machineClient());
    return List.copyOf(all);
  }

  static String tangkaServiceSecret() {
    return TANGKA_SERVICE_SECRET;
  }

  private RegisteredClient client(String clientId, String appBase, int devPort) {
    String devCallback = "http://127.0.0.1:" + devPort + "/" + appBase + "/" + CALLBACK_PATH;
    String e2eCallback = E2E_WEB_HOST + "/" + appBase + "/" + CALLBACK_PATH;
    return RegisteredClient.withId(clientId)
        .clientId(clientId)
        .clientIdIssuedAt(java.time.Instant.now())
        .clientName(clientId + " (first-party SPA)")
        .clientAuthenticationMethods(methods -> methods.add(ClientAuthenticationMethod.NONE))
        .authorizationGrantTypes(
            types -> {
              types.add(AuthorizationGrantType.AUTHORIZATION_CODE);
              types.add(AuthorizationGrantType.REFRESH_TOKEN);
            })
        .redirectUris(
            uris -> {
              uris.add(devCallback);
              if (!devCallback.equals(e2eCallback)) {
                uris.add(e2eCallback);
              }
            })
        .scopes(
            scopes -> {
              scopes.add("openid");
              scopes.add("profile");
            })
        .clientSettings(
            ClientSettings.builder()
                .requireProofKey(true)
                .requireAuthorizationConsent(false)
                .setting(SETTING_AUDIENCE, clientId)
                .build())
        .tokenSettings(
            TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofSeconds(accessTokenTtlSeconds))
                .refreshTokenTimeToLive(REFRESH_TOKEN_TTL)
                .reuseRefreshTokens(false)
                .build())
        .build();
  }
}
