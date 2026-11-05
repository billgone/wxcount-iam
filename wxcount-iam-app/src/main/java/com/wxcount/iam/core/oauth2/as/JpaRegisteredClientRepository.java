/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.iam.core.entity.OauthClient;
import com.wxcount.iam.core.repository.OauthClientRepository;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.ConfigurationSettingNames;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Repository
public class JpaRegisteredClientRepository implements RegisteredClientRepository {

  private static final String DELIMITER = ",";

  private final OauthClientRepository repository;

  public JpaRegisteredClientRepository(OauthClientRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional("iamTransactionManager")
  public void save(RegisteredClient registeredClient) {
    validateMachineFlowTenantSetting(registeredClient);
    OauthClient entity = repository.findById(registeredClient.getId()).orElseGet(OauthClient::new);
    entity.setId(registeredClient.getId());
    entity.setClientId(registeredClient.getClientId());
    entity.setClientIdIssuedAt(registeredClient.getClientIdIssuedAt());
    entity.setClientSecret(registeredClient.getClientSecret());
    entity.setClientSecretExpiresAt(registeredClient.getClientSecretExpiresAt());
    entity.setClientName(registeredClient.getClientName());

    entity.setClientAuthenticationMethods(
        join(
            registeredClient.getClientAuthenticationMethods().stream()
                .map(ClientAuthenticationMethod::getValue)
                .toList()));
    entity.setAuthorizationGrantTypes(
        join(
            registeredClient.getAuthorizationGrantTypes().stream()
                .map(AuthorizationGrantType::getValue)
                .toList()));
    entity.setRedirectUris(join(registeredClient.getRedirectUris()));
    entity.setPostLogoutRedirectUris(join(registeredClient.getPostLogoutRedirectUris()));
    entity.setScopes(join(registeredClient.getScopes()));
    entity.setClientSettings(
        SasJsonMapper.write(registeredClient.getClientSettings().getSettings()));
    entity.setTokenSettings(SasJsonMapper.write(registeredClient.getTokenSettings().getSettings()));
    repository.save(entity);
  }

  private static void validateMachineFlowTenantSetting(RegisteredClient registeredClient) {
    if (!registeredClient
        .getAuthorizationGrantTypes()
        .contains(AuthorizationGrantType.CLIENT_CREDENTIALS)) {
      return;
    }
    String tenant = registeredClient.getClientSettings().getSetting(IdpClientSeed.SETTING_TENANT);
    if (tenant == null || tenant.isBlank()) {

      throw new BadRequestException(
          SystemErrorCode.INVALID_ARGUMENT,
          "client_credentials client must register "
              + IdpClientSeed.SETTING_TENANT
              + " setting (registration-side source of machine-flow tenant claim): "
              + registeredClient.getClientId());
    }
  }

  @Override
  public RegisteredClient findById(String id) {
    return repository.findById(id).map(this::toRegisteredClient).orElse(null);
  }

  @Override
  public RegisteredClient findByClientId(String clientId) {
    return repository.findByClientId(clientId).map(this::toRegisteredClient).orElse(null);
  }

  private RegisteredClient toRegisteredClient(OauthClient e) {
    RegisteredClient.Builder builder =
        RegisteredClient.withId(e.getId())
            .clientId(e.getClientId())
            .clientName(e.getClientName())
            .clientAuthenticationMethods(
                methods ->
                    split(e.getClientAuthenticationMethods())
                        .forEach(m -> methods.add(new ClientAuthenticationMethod(m))))
            .authorizationGrantTypes(
                types ->
                    split(e.getAuthorizationGrantTypes())
                        .forEach(t -> types.add(new AuthorizationGrantType(t))))
            .redirectUris(uris -> split(e.getRedirectUris()).forEach(uris::add))
            .postLogoutRedirectUris(uris -> split(e.getPostLogoutRedirectUris()).forEach(uris::add))
            .scopes(scopes -> split(e.getScopes()).forEach(scopes::add))
            .clientSettings(
                ClientSettings.withSettings(SasJsonMapper.readMap(e.getClientSettings())).build())
            .tokenSettings(tokenSettings(e));
    if (e.getClientIdIssuedAt() != null) {
      builder.clientIdIssuedAt(e.getClientIdIssuedAt());
    }
    if (e.getClientSecret() != null) {
      builder.clientSecret(e.getClientSecret());
    }
    if (e.getClientSecretExpiresAt() != null) {
      builder.clientSecretExpiresAt(e.getClientSecretExpiresAt());
    }
    return builder.build();
  }

  private TokenSettings tokenSettings(OauthClient e) {
    Map<String, Object> settingsMap = SasJsonMapper.readMap(e.getTokenSettings());
    TokenSettings.Builder builder = TokenSettings.withSettings(settingsMap);
    if (!settingsMap.containsKey(ConfigurationSettingNames.Token.ACCESS_TOKEN_FORMAT)) {
      builder.accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED);
    }
    return builder.build();
  }

  private static String join(Collection<String> values) {
    return (values == null || values.isEmpty()) ? null : String.join(DELIMITER, values);
  }

  private static Set<String> split(String commaDelimited) {
    return StringUtils.commaDelimitedListToSet(commaDelimited);
  }
}
