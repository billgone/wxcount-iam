package com.wxcount.iam.platform.controller;

import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.iam.core.oauth2.as.IdpLoginDomains;
import com.wxcount.iam.platform.auth.PlatformAdminAuthFacade;
import com.wxcount.iam.sdk.error.IamErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@ConditionalOnProperty(
    prefix = "wxcount.tenant.routing",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
@RestController
@RequestMapping("/api/platform")
public class PlatformAdminLoginController {

  private final PlatformAdminAuthFacade authFacade;

  public PlatformAdminLoginController(PlatformAdminAuthFacade authFacade) {
    this.authFacade = authFacade;
  }

  @PostMapping("/password/change")
  public ResponseEntity<Void> changePassword(
      @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePasswordRequest request) {
    String adminUsername = parseAdminUsername(jwt);
    authFacade.changePassword(adminUsername, request.currentPassword(), request.newPassword());
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/totp/setup")
  public ResponseEntity<TotpSetupResponse> setupTotp(@AuthenticationPrincipal Jwt jwt) {
    String adminUsername = parseAdminUsername(jwt);
    PlatformAdminAuthFacade.TotpSetupResult result = authFacade.setupTotp(adminUsername);
    return ResponseEntity.ok(new TotpSetupResponse(result.secret(), result.otpAuthUri()));
  }

  @PostMapping("/totp/bind")
  public ResponseEntity<BindTotpResponse> bindTotp(
      @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BindTotpRequest request) {
    String adminUsername = parseAdminUsername(jwt);
    List<String> recoveryCodes =
        authFacade.confirmTotp(adminUsername, request.secret(), request.totpCode());
    return ResponseEntity.ok(new BindTotpResponse(recoveryCodes));
  }

  private static String parseAdminUsername(Jwt jwt) {
    String subject = jwt.getSubject();
    if (subject != null && IdpLoginDomains.isPlatformPrincipal(subject)) {
      return IdpLoginDomains.platformAdminUsername(subject);
    }
    throw new UnauthorizedException(IamErrorCode.TOKEN_INVALID);
  }

  public record ChangePasswordRequest(
      @NotBlank String currentPassword, @NotBlank String newPassword) {}

  public record BindTotpRequest(@NotBlank String secret, @NotBlank String totpCode) {}

  public record TotpSetupResponse(String secret, String otpAuthUri) {}

  public record BindTotpResponse(List<String> recoveryCodes) {}
}
