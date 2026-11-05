/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.OauthAuthorizationConsent;
import com.wxcount.iam.core.entity.OauthAuthorizationConsentId;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface OauthAuthorizationConsentRepository
    extends JpaRepository<OauthAuthorizationConsent, OauthAuthorizationConsentId> {

  Optional<OauthAuthorizationConsent> findByRegisteredClientIdAndPrincipalName(
      String registeredClientId, String principalName);

  @Transactional
  void deleteByRegisteredClientIdAndPrincipalName(String registeredClientId, String principalName);
}
