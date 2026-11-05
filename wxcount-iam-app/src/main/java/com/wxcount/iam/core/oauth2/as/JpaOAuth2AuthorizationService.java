/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.entity.OauthAuthorization;
import com.wxcount.iam.core.repository.OauthAuthorizationRepository;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken.TokenType;
import org.springframework.security.oauth2.core.OAuth2DeviceCode;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.OAuth2UserCode;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationCode;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Repository

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class JpaOAuth2AuthorizationService implements OAuth2AuthorizationService {

  private static final String DELIMITER = ",";

  private final OauthAuthorizationRepository repository;
  private final RegisteredClientRepository registeredClientRepository;

  public JpaOAuth2AuthorizationService(
      OauthAuthorizationRepository repository,
      RegisteredClientRepository registeredClientRepository) {
    this.repository = repository;
    this.registeredClientRepository = registeredClientRepository;
  }

  @Override
  @Transactional("iamTransactionManager")
  public void save(OAuth2Authorization authorization) {
    OauthAuthorization entity =
        repository.findById(authorization.getId()).orElseGet(OauthAuthorization::new);
    entity.setId(authorization.getId());
    entity.setRegisteredClientId(authorization.getRegisteredClientId());
    entity.setPrincipalName(authorization.getPrincipalName());
    entity.setAuthorizationGrantType(authorization.getAuthorizationGrantType().getValue());
    entity.setAuthorizedScopes(join(authorization.getAuthorizedScopes()));
    entity.setAttributes(SasJsonMapper.write(authorization.getAttributes()));
    Object state = authorization.getAttribute(OAuth2ParameterNames.STATE);
    entity.setState(state != null ? state.toString() : null);

    OAuth2Authorization.Token<OAuth2AuthorizationCode> codeToken =
        authorization.getToken(OAuth2AuthorizationCode.class);
    if (codeToken != null) {
      applyCode(entity, codeToken);
    }
    OAuth2Authorization.Token<OAuth2AccessToken> accessToken =
        authorization.getToken(OAuth2AccessToken.class);
    if (accessToken != null) {
      applyAccess(entity, accessToken);
    }
    OAuth2Authorization.Token<OidcIdToken> idToken = authorization.getToken(OidcIdToken.class);
    if (idToken != null) {
      applyIdToken(entity, idToken);
    }
    OAuth2Authorization.Token<OAuth2RefreshToken> refreshToken =
        authorization.getToken(OAuth2RefreshToken.class);
    if (refreshToken != null) {
      applyRefresh(entity, refreshToken);
    }
    OAuth2Authorization.Token<OAuth2UserCode> userCode =
        authorization.getToken(OAuth2UserCode.class);
    if (userCode != null) {
      applyUserCode(entity, userCode);
    }
    OAuth2Authorization.Token<OAuth2DeviceCode> deviceCode =
        authorization.getToken(OAuth2DeviceCode.class);
    if (deviceCode != null) {
      applyDeviceCode(entity, deviceCode);
    }
    repository.save(entity);
  }

  @Override
  @Transactional("iamTransactionManager")
  public void remove(OAuth2Authorization authorization) {
    repository.findById(authorization.getId()).ifPresent(repository::delete);
  }

  @Override
  public OAuth2Authorization findById(String id) {
    return repository.findById(id).map(this::toAuthorization).orElse(null);
  }

  @Override
  public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
    Optional<OauthAuthorization> entity;
    if (tokenType != null && StringUtils.hasText(tokenType.getValue())) {
      entity =
          switch (tokenType.getValue()) {
            case OAuth2ParameterNames.STATE -> repository.findByState(token);
            case OAuth2ParameterNames.CODE -> repository.findByAuthorizationCodeValue(token);
            case OAuth2ParameterNames.ACCESS_TOKEN -> repository.findByAccessTokenValue(token);
            case OidcParameterNames.ID_TOKEN -> repository.findByOidcIdTokenValue(token);
            case OAuth2ParameterNames.REFRESH_TOKEN -> repository.findByRefreshTokenValue(token);
            case OAuth2ParameterNames.USER_CODE -> repository.findByUserCodeValue(token);
            case OAuth2ParameterNames.DEVICE_CODE -> repository.findByDeviceCodeValue(token);
            default -> Optional.empty();
          };
    } else {

      entity =
          repository
              .findByState(token)
              .or(() -> repository.findByAuthorizationCodeValue(token))
              .or(() -> repository.findByAccessTokenValue(token))
              .or(() -> repository.findByOidcIdTokenValue(token))
              .or(() -> repository.findByRefreshTokenValue(token))
              .or(() -> repository.findByUserCodeValue(token))
              .or(() -> repository.findByDeviceCodeValue(token));
    }
    return entity.map(this::toAuthorization).orElse(null);
  }

  private void applyCode(OauthAuthorization e, OAuth2Authorization.Token<?> token) {
    OAuth2AuthorizationCode code = (OAuth2AuthorizationCode) token.getToken();
    e.setAuthorizationCodeValue(code.getTokenValue());
    e.setAuthorizationCodeIssuedAt(code.getIssuedAt());
    e.setAuthorizationCodeExpiresAt(code.getExpiresAt());
    e.setAuthorizationCodeMetadata(SasJsonMapper.write(token.getMetadata()));
  }

  private void applyAccess(OauthAuthorization e, OAuth2Authorization.Token<?> token) {
    OAuth2AccessToken access = (OAuth2AccessToken) token.getToken();
    e.setAccessTokenValue(access.getTokenValue());
    e.setAccessTokenIssuedAt(access.getIssuedAt());
    e.setAccessTokenExpiresAt(access.getExpiresAt());
    e.setAccessTokenMetadata(SasJsonMapper.write(token.getMetadata()));
    e.setAccessTokenType(access.getTokenType().getValue());
    e.setAccessTokenScopes(join(access.getScopes()));
  }

  private void applyIdToken(OauthAuthorization e, OAuth2Authorization.Token<?> token) {
    OidcIdToken idToken = (OidcIdToken) token.getToken();
    e.setOidcIdTokenValue(idToken.getTokenValue());
    e.setOidcIdTokenIssuedAt(idToken.getIssuedAt());
    e.setOidcIdTokenExpiresAt(idToken.getExpiresAt());
    e.setOidcIdTokenMetadata(SasJsonMapper.write(token.getMetadata()));
  }

  private void applyRefresh(OauthAuthorization e, OAuth2Authorization.Token<?> token) {
    OAuth2RefreshToken refreshToken = (OAuth2RefreshToken) token.getToken();
    e.setRefreshTokenValue(refreshToken.getTokenValue());
    e.setRefreshTokenIssuedAt(refreshToken.getIssuedAt());
    e.setRefreshTokenExpiresAt(refreshToken.getExpiresAt());
    e.setRefreshTokenMetadata(SasJsonMapper.write(token.getMetadata()));
  }

  private void applyUserCode(OauthAuthorization e, OAuth2Authorization.Token<?> token) {
    OAuth2UserCode userCode = (OAuth2UserCode) token.getToken();
    e.setUserCodeValue(userCode.getTokenValue());
    e.setUserCodeIssuedAt(userCode.getIssuedAt());
    e.setUserCodeExpiresAt(userCode.getExpiresAt());
    e.setUserCodeMetadata(SasJsonMapper.write(token.getMetadata()));
  }

  private void applyDeviceCode(OauthAuthorization e, OAuth2Authorization.Token<?> token) {
    OAuth2DeviceCode deviceCode = (OAuth2DeviceCode) token.getToken();
    e.setDeviceCodeValue(deviceCode.getTokenValue());
    e.setDeviceCodeIssuedAt(deviceCode.getIssuedAt());
    e.setDeviceCodeExpiresAt(deviceCode.getExpiresAt());
    e.setDeviceCodeMetadata(SasJsonMapper.write(token.getMetadata()));
  }

  private OAuth2Authorization toAuthorization(OauthAuthorization e) {
    RegisteredClient registeredClient =
        registeredClientRepository.findById(e.getRegisteredClientId());
    if (registeredClient == null) {
      throw new DataRetrievalFailureException(
          "registered client not found: " + e.getRegisteredClientId());
    }

    OAuth2Authorization.Builder builder =
        OAuth2Authorization.withRegisteredClient(registeredClient)
            .id(e.getId())
            .principalName(e.getPrincipalName())
            .authorizationGrantType(new AuthorizationGrantType(e.getAuthorizationGrantType()))
            .authorizedScopes(StringUtils.commaDelimitedListToSet(e.getAuthorizedScopes()))
            .attributes(attrs -> attrs.putAll(SasJsonMapper.readMap(e.getAttributes())));
    if (StringUtils.hasText(e.getState())) {
      builder.attribute(OAuth2ParameterNames.STATE, e.getState());
    }

    if (StringUtils.hasText(e.getAuthorizationCodeValue())) {
      OAuth2AuthorizationCode code =
          new OAuth2AuthorizationCode(
              e.getAuthorizationCodeValue(),
              e.getAuthorizationCodeIssuedAt(),
              e.getAuthorizationCodeExpiresAt());
      builder.token(
          code,
          metadata -> metadata.putAll(SasJsonMapper.readMap(e.getAuthorizationCodeMetadata())));
    }
    if (StringUtils.hasText(e.getAccessTokenValue())) {
      TokenType tokenType = resolveTokenType(e.getAccessTokenType());
      OAuth2AccessToken access =
          new OAuth2AccessToken(
              tokenType,
              e.getAccessTokenValue(),
              e.getAccessTokenIssuedAt(),
              e.getAccessTokenExpiresAt(),
              StringUtils.commaDelimitedListToSet(e.getAccessTokenScopes()));
      builder.token(
          access, metadata -> metadata.putAll(SasJsonMapper.readMap(e.getAccessTokenMetadata())));
    }
    if (StringUtils.hasText(e.getOidcIdTokenValue())) {
      Map<String, Object> metadata = SasJsonMapper.readMap(e.getOidcIdTokenMetadata());
      Map<String, Object> claims =
          castClaims(metadata.get(OAuth2Authorization.Token.CLAIMS_METADATA_NAME));
      OidcIdToken idToken =
          new OidcIdToken(
              e.getOidcIdTokenValue(),
              e.getOidcIdTokenIssuedAt(),
              e.getOidcIdTokenExpiresAt(),
              claims);
      builder.token(idToken, tokenMetadata -> tokenMetadata.putAll(metadata));
    }
    if (StringUtils.hasText(e.getRefreshTokenValue())) {
      OAuth2RefreshToken refreshToken =
          new OAuth2RefreshToken(
              e.getRefreshTokenValue(), e.getRefreshTokenIssuedAt(), e.getRefreshTokenExpiresAt());
      builder.token(
          refreshToken,
          metadata -> metadata.putAll(SasJsonMapper.readMap(e.getRefreshTokenMetadata())));
    }
    if (StringUtils.hasText(e.getUserCodeValue())) {
      OAuth2UserCode userCode =
          new OAuth2UserCode(
              e.getUserCodeValue(), e.getUserCodeIssuedAt(), e.getUserCodeExpiresAt());
      builder.token(
          userCode, metadata -> metadata.putAll(SasJsonMapper.readMap(e.getUserCodeMetadata())));
    }
    if (StringUtils.hasText(e.getDeviceCodeValue())) {
      OAuth2DeviceCode deviceCode =
          new OAuth2DeviceCode(
              e.getDeviceCodeValue(), e.getDeviceCodeIssuedAt(), e.getDeviceCodeExpiresAt());
      builder.token(
          deviceCode,
          metadata -> metadata.putAll(SasJsonMapper.readMap(e.getDeviceCodeMetadata())));
    }
    return builder.build();
  }

  private static TokenType resolveTokenType(String value) {
    if (TokenType.BEARER.getValue().equalsIgnoreCase(value)) {
      return TokenType.BEARER;
    }
    if (TokenType.DPOP.getValue().equalsIgnoreCase(value)) {
      return TokenType.DPOP;
    }

    throw new SystemException(
        SystemErrorCode.ILLEGAL_STATE, "access_token_type must be BEARER or DPOP: " + value);
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> castClaims(Object claims) {
    return claims instanceof Map ? (Map<String, Object>) claims : Map.of();
  }

  private static String join(Set<String> values) {
    return (values == null || values.isEmpty()) ? null : String.join(DELIMITER, values);
  }
}
