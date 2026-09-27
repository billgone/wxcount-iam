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
        log.debug("[platform-uds] 非平台域复合 username（需 {}<username>），拒绝", PLATFORM_USERNAME_PREFIX);
      }
      throw new UsernameNotFoundException(
          "username 必须为 " + PLATFORM_USERNAME_PREFIX + "<username> 复合形态");
    }
    String adminUsername = username.substring(PLATFORM_USERNAME_PREFIX.length());
    if (adminUsername.isEmpty()) {
      if (log.isDebugEnabled()) {
        log.debug("[platform-uds] 平台域复合 username 缺账号名，拒绝");
      }
      throw new UsernameNotFoundException("平台域 username 缺账号名");
    }
    PltAdmin admin =
        pltAdminRepository
            .findByUsername(adminUsername)
            .orElseThrow(
                () -> {
                  if (log.isDebugEnabled()) {
                    log.debug("[platform-uds] plt_admin 不存在 username={}", adminUsername);
                  }
                  return new UsernameNotFoundException(
                      "platform admin not found: " + adminUsername);
                });
    boolean active = ACTIVE_STATUS.equals(admin.getStatus());
    if (!active && log.isDebugEnabled()) {
      log.debug("[platform-uds] platform admin 停用，登录拒绝 username={}", adminUsername);
    }
    return User.withUsername(PLATFORM_PRINCIPAL_PREFIX + adminUsername)
        .password(BCRYPT_ID_PREFIX + admin.getPasswordHash())
        .authorities(List.of(FactorGrantedAuthority.fromAuthority(ROLE_PLATFORM_ADMIN)))
        .disabled(!active)
        .build();
  }
}
