/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.OauthAuthorization;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OauthAuthorizationRepository extends JpaRepository<OauthAuthorization, String> {

  Optional<OauthAuthorization> findByAuthorizationCodeValue(String value);

  Optional<OauthAuthorization> findByAccessTokenValue(String value);

  Optional<OauthAuthorization> findByOidcIdTokenValue(String value);

  Optional<OauthAuthorization> findByRefreshTokenValue(String value);

  Optional<OauthAuthorization> findByUserCodeValue(String value);

  Optional<OauthAuthorization> findByDeviceCodeValue(String value);

  Optional<OauthAuthorization> findByState(String state);
}
