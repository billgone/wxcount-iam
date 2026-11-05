/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.core.repository.IamAccountRepository;
import com.wxcount.iam.sdk.enums.AccountStatus;
import com.wxcount.iam.sdk.enums.AccountType;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@Primary
@Slf4j
public class IamUserDetailsService implements UserDetailsService {

  static final char TENANT_SEPARATOR = ':';

  private static final String BCRYPT_ID_PREFIX = "{bcrypt}";

  private static final String AUTHENTICATED_ROLE = "ROLE_USER";

  private final IamAccountRepository accountRepository;

  private final ObjectProvider<PlatformDomainUserDetailsService> platformUserDetailsProviders;

  public IamUserDetailsService(
      IamAccountRepository accountRepository,
      ObjectProvider<PlatformDomainUserDetailsService> platformUserDetailsProviders) {
    this.accountRepository = accountRepository;
    this.platformUserDetailsProviders = platformUserDetailsProviders;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    int separator = username.indexOf(TENANT_SEPARATOR);
    if (separator <= 0 || separator == username.length() - 1) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[iam-uds] malformed composite username (need <tenantCode>:<identifier>), rejected");
      }
      throw new UsernameNotFoundException(
          "username must be in <tenantCode>:<identifier> composite form");
    }
    String tenantCode = username.substring(0, separator);
    String identifier = username.substring(separator + 1);

    if (IdpLoginDomains.PLATFORM_TENANT_CODE.equals(tenantCode)) {
      return loadPlatformUser(username, identifier);
    }

    IamAccount account =
        accountRepository
            .findWithUserByTenantIdAndAccountTypeAndIdentifier(
                tenantCode, AccountType.EMAIL, identifier)
            .orElseThrow(
                () -> {
                  if (log.isDebugEnabled()) {
                    log.debug(
                        "[iam-uds] account not found tenant={} identifier={}",
                        tenantCode,
                        identifier);
                  }
                  return new UsernameNotFoundException(
                      "account not found: " + tenantCode + ":" + identifier);
                });
    if (account.getPasswordHash() == null) {
      log.info(
          "[iam-uds] email account has no password credential, rejected tenant={} identifier={}",
          tenantCode,
          identifier);
      throw new UsernameNotFoundException(
          "account has no password credential: " + tenantCode + ":" + identifier);
    }

    boolean active = account.getStatus() == AccountStatus.ACTIVE;
    if (!active && log.isDebugEnabled()) {
      log.debug(
          "[iam-uds] account disabled, login rejected tenant={} identifier={}",
          tenantCode,
          identifier);
    }
    return User.withUsername(account.getUser().getId())
        .password(BCRYPT_ID_PREFIX + account.getPasswordHash())
        .authorities(List.of(FactorGrantedAuthority.fromAuthority(AUTHENTICATED_ROLE)))
        .disabled(!active)
        .build();
  }

  private UserDetails loadPlatformUser(String compositeUsername, String identifier) {
    PlatformDomainUserDetailsService platformProvider =
        platformUserDetailsProviders.getIfAvailable();
    if (platformProvider == null) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[iam-uds] platform domain provider not wired (context without tangka-platform), rejected identifier={}",
            identifier);
      }
      throw new UsernameNotFoundException("platform domain provider absent: " + identifier);
    }
    return platformProvider.loadUserByUsername(compositeUsername);
  }
}
