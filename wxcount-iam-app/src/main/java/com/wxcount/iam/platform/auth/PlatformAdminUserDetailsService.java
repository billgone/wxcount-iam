/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.auth;

import com.wxcount.iam.core.oauth2.as.IdpLoginDomains;
import com.wxcount.iam.core.oauth2.as.PlatformDomainUserDetailsService;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import static com.wxcount.iam.core.oauth2.as.IdpLoginDomains.PLATFORM_PRINCIPAL_PREFIX;
import static com.wxcount.iam.core.oauth2.as.IdpLoginDomains.PLATFORM_USERNAME_PREFIX;

@Component
@Slf4j
public class PlatformAdminUserDetailsService implements PlatformDomainUserDetailsService {

  private static final String BCRYPT_ID_PREFIX = "{bcrypt}";

  private static final String ACTIVE_STATUS = "active";

  private static final String ROLE_PLATFORM_ADMIN = "ROLE_PLATFORM_ADMIN";

  private final PltAdminRepository pltAdminRepository;

  public PlatformAdminUserDetailsService(PltAdminRepository pltAdminRepository) {
    this.pltAdminRepository = pltAdminRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    if (!username.startsWith(PLATFORM_USERNAME_PREFIX)) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[platform-uds] non-platform composite username (need {}<username>), rejected",
            PLATFORM_USERNAME_PREFIX);
      }
      throw new UsernameNotFoundException(
          "username must be " + PLATFORM_USERNAME_PREFIX + "<username> composite form");
    }
    String adminUsername = username.substring(PLATFORM_USERNAME_PREFIX.length());
    if (adminUsername.isEmpty()) {
      if (log.isDebugEnabled()) {
        log.debug("[platform-uds] platform composite username missing account name, rejected");
      }
      throw new UsernameNotFoundException("platform domain username missing account name");
    }
    PltAdmin admin =
        pltAdminRepository
            .findByUsername(adminUsername)
            .orElseThrow(
                () -> {
                  if (log.isDebugEnabled()) {
                    log.debug("[platform-uds] plt_admin not found username={}", adminUsername);
                  }
                  return new UsernameNotFoundException(
                      "platform admin not found: " + adminUsername);
                });
    boolean active = ACTIVE_STATUS.equals(admin.getStatus());
    if (!active && log.isDebugEnabled()) {
      log.debug(
          "[platform-uds] platform admin disabled, login rejected username={}", adminUsername);
    }
    return User.withUsername(PLATFORM_PRINCIPAL_PREFIX + adminUsername)
        .password(BCRYPT_ID_PREFIX + admin.getPasswordHash())
        .authorities(List.of(FactorGrantedAuthority.fromAuthority(ROLE_PLATFORM_ADMIN)))
        .disabled(!active)
        .build();
  }
}
