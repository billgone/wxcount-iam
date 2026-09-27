package com.wxcount.iam.platform.auth;

import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@ConditionalOnProperty(
    prefix = "wxcount.tenant.routing",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
@Component
public class PlatformAdminAuthFacade {

  private final PlatformAdminAuthService authService;
  private final PltAdminRepository pltAdminRepository;

  public PlatformAdminAuthFacade(
      PlatformAdminAuthService authService, PltAdminRepository pltAdminRepository) {
    this.authService = authService;
    this.pltAdminRepository = pltAdminRepository;
  }

  @Transactional("sharedTxManager")
  public void changePassword(String adminUsername, String currentPassword, String newPassword) {
    PltAdmin admin = findAdminOrThrow(adminUsername);
    authService.changePassword(admin, currentPassword, newPassword);
  }

  @Transactional("sharedTxManager")
  public TotpSetupResult setupTotp(String adminUsername) {
    PltAdmin admin = findAdminOrThrow(adminUsername);

    if (Boolean.TRUE.equals(admin.getMfaEnabled())) {
      throw new com.wxcount.common.exception.ConflictException(
          PlatformErrorCode.TOTP_ALREADY_BOUND);
    }

    String secret = authService.generateTotpSecret();
    String uri = authService.buildOtpAuthUri(admin.getUsername(), secret, "TangkaPlatform");

    return new TotpSetupResult(secret, uri);
  }

  @Transactional("sharedTxManager")
  public List<String> confirmTotp(String adminUsername, String secret, String totpCode) {
    PltAdmin admin = findAdminOrThrow(adminUsername);

    return authService.confirmTotpBinding(admin, secret, totpCode);
  }

  private PltAdmin findAdminOrThrow(String adminUsername) {
    return pltAdminRepository
        .findByUsername(adminUsername)
        .orElseThrow(
            () ->
                new com.wxcount.common.exception.UnauthorizedException(
                    PlatformErrorCode.ADMIN_NOT_FOUND));
  }

  public record TotpSetupResult(String secret, String otpAuthUri) {}
}
