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
        log.debug("[iam-uds] 畸形复合 username（需 <tenantCode>:<identifier>），拒绝");
      }
      throw new UsernameNotFoundException("username 必须为 <tenantCode>:<identifier> 复合形态");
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
                        "[iam-uds] account 不存在 tenant={} identifier={}", tenantCode, identifier);
                  }
                  return new UsernameNotFoundException(
                      "account not found: " + tenantCode + ":" + identifier);
                });
    if (account.getPasswordHash() == null) {
      log.info("[iam-uds] email account 无密码凭证，拒绝 tenant={} identifier={}", tenantCode, identifier);
      throw new UsernameNotFoundException("account 无密码凭证: " + tenantCode + ":" + identifier);
    }

    boolean active = account.getStatus() == AccountStatus.ACTIVE;
    if (!active && log.isDebugEnabled()) {
      log.debug("[iam-uds] account 停用，登录拒绝 tenant={} identifier={}", tenantCode, identifier);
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
        log.debug("[iam-uds] 平台域提供者未装配（本 context 不含 tangka-platform），拒绝 identifier={}", identifier);
      }
      throw new UsernameNotFoundException("platform domain provider absent: " + identifier);
    }
    return platformProvider.loadUserByUsername(compositeUsername);
  }
}
