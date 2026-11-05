/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.iam.core.entity.OauthAuthorizationConsent;
import com.wxcount.iam.core.entity.OauthAuthorizationConsentId;
import com.wxcount.iam.core.repository.OauthAuthorizationConsentRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsent;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Repository
public class JpaOAuth2AuthorizationConsentService implements OAuth2AuthorizationConsentService {

  private static final String DELIMITER = ",";

  private final OauthAuthorizationConsentRepository repository;

  public JpaOAuth2AuthorizationConsentService(OauthAuthorizationConsentRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional("iamTransactionManager")
  public void save(OAuth2AuthorizationConsent consent) {
    OauthAuthorizationConsentId id =
        new OauthAuthorizationConsentId(
            consent.getRegisteredClientId(), consent.getPrincipalName());
    OauthAuthorizationConsent entity =
        repository.findById(id).orElseGet(OauthAuthorizationConsent::new);
    entity.setRegisteredClientId(consent.getRegisteredClientId());
    entity.setPrincipalName(consent.getPrincipalName());
    entity.setAuthorities(
        String.join(
            DELIMITER,
            consent.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()));
    repository.save(entity);
  }

  @Override
  public void remove(OAuth2AuthorizationConsent consent) {
    repository.deleteByRegisteredClientIdAndPrincipalName(
        consent.getRegisteredClientId(), consent.getPrincipalName());
  }

  @Override
  public OAuth2AuthorizationConsent findById(String registeredClientId, String principalName) {
    return repository
        .findByRegisteredClientIdAndPrincipalName(registeredClientId, principalName)
        .map(JpaOAuth2AuthorizationConsentService::toAuthorizationConsent)
        .orElse(null);
  }

  private static OAuth2AuthorizationConsent toAuthorizationConsent(OauthAuthorizationConsent e) {
    OAuth2AuthorizationConsent.Builder builder =
        OAuth2AuthorizationConsent.withId(e.getRegisteredClientId(), e.getPrincipalName());
    StringUtils.commaDelimitedListToSet(e.getAuthorities())
        .forEach(authority -> builder.authority(new SimpleGrantedAuthority(authority)));
    return builder.build();
  }
}
