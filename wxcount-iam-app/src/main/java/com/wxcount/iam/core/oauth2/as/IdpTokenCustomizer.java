/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.common.exception.UnauthorizedException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.tenant.TenantContextNotSetException;
import com.wxcount.iam.core.acl.MyPermissionsService;
import com.wxcount.iam.core.acl.PermissionCode;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.jose.jws.JwsAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class IdpTokenCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

  private static final JwsAlgorithm EDDSA = () -> "EdDSA";

  private static final String TENANT_CLAIM = "tenant";

  private static final String NAME_CLAIM = "name";

  private static final String ROLES_CLAIM = "roles";

  private static final String USER_ID_CLAIM = "user_id";

  private static final String CLIENT_ID_CLAIM = "client_id";

  private static final String PLATFORM_ADMIN_ROLE = IdpLoginDomains.PLATFORM_ADMIN_ROLE;

  private final IamUserRepository userRepository;

  private final MyPermissionsService myPermissionsService;

  private final TenantContext tenantContext;

  private final ObjectProvider<PlatformAdminClaimsSource> platformClaimsSources;

  public IdpTokenCustomizer(
      IamUserRepository userRepository,
      MyPermissionsService myPermissionsService,
      TenantContext tenantContext,
      ObjectProvider<PlatformAdminClaimsSource> platformClaimsSources) {
    this.userRepository = userRepository;
    this.myPermissionsService = myPermissionsService;
    this.tenantContext = tenantContext;
    this.platformClaimsSources = platformClaimsSources;
  }

  @Override
  public void customize(JwtEncodingContext ctx) {

    ctx.getJwsHeader().algorithm(EDDSA);

    if ("access_token".equals(ctx.getTokenType().getValue())) {
      applyAudience(ctx);
    }

    if (AuthorizationGrantType.CLIENT_CREDENTIALS.equals(ctx.getAuthorizationGrantType())) {

      String tenant =
          ctx.getRegisteredClient().getClientSettings().getSetting(IdpClientSeed.SETTING_TENANT);
      if (tenant == null) {
        throw new SystemException(
            SystemErrorCode.CONFIGURATION_ERROR,
            "client_credentials client must register "
                + IdpClientSeed.SETTING_TENANT
                + " setting (tenant claim source): "
                + ctx.getRegisteredClient().getClientId());
      }
      ctx.getClaims().claim(TENANT_CLAIM, tenant);

      ctx.getClaims().claim(CLIENT_ID_CLAIM, ctx.getRegisteredClient().getClientId());
      log.debug(
          "[idp-token-customizer] client_credentials token tenant={} clientId={}",
          tenant,
          ctx.getRegisteredClient().getClientId());
      return;
    }

    if (IdpLoginDomains.isPlatformPrincipal(ctx.getPrincipal().getName())) {
      JwtClaimsSet.Builder claims = ctx.getClaims();
      claims.claim(TENANT_CLAIM, "");
      applyPlatformAdminClaims(ctx, claims);
      return;
    }

    applyOwnerClaims(ctx);
  }

  private static void applyAudience(JwtEncodingContext ctx) {
    String audience =
        ctx.getRegisteredClient().getClientSettings().getSetting(IdpClientSeed.SETTING_AUDIENCE);
    if (audience != null) {
      ctx.getClaims().audience(List.of(audience));
    }
  }

  private void applyPlatformAdminClaims(JwtEncodingContext ctx, JwtClaimsSet.Builder claims) {
    String principal = ctx.getPrincipal().getName();
    String adminUsername = IdpLoginDomains.platformAdminUsername(principal);
    PlatformAdminClaimsSource source = platformClaimsSources.getIfAvailable();
    if (source == null) {
      throw tokenIssuanceRejected("platform admin claims source is not wired");
    }
    PlatformAdminClaimsSource.PlatformAdminClaimValues values;
    try {
      values = source.claimValues(adminUsername);
    } catch (UnauthorizedException e) {

      throw tokenIssuanceRejected(e.getMessage(), e);
    }
    if (values == null) {
      throw tokenIssuanceRejected(
          "platform admin claims source returned no active account: " + adminUsername);
    }
    claims.claim(ROLES_CLAIM, List.of(PLATFORM_ADMIN_ROLE, values.roleName()));
    claims.claim(IdpLoginDomains.ADMIN_ID_CLAIM, values.adminId());
    if (log.isDebugEnabled()) {
      log.debug(
          "[idp-token-customizer] platform token principal={} role={} adminId={} client={}",
          principal,
          values.roleName(),
          values.adminId(),
          ctx.getRegisteredClient().getClientId());
    }
  }

  private static OAuth2AuthenticationException tokenIssuanceRejected(String reason) {
    OAuth2Error error =
        new OAuth2Error(
            OAuth2ErrorCodes.INVALID_GRANT,
            IamErrorCode.TOKEN_INVALID.code() + ": " + reason,
            null);
    return new OAuth2AuthenticationException(error);
  }

  private static OAuth2AuthenticationException tokenIssuanceRejected(
      String reason, Throwable cause) {
    OAuth2Error error =
        new OAuth2Error(
            OAuth2ErrorCodes.INVALID_GRANT,
            IamErrorCode.TOKEN_INVALID.code() + ": " + reason,
            null);
    return new OAuth2AuthenticationException(error, cause);
  }

  private void applyOwnerClaims(JwtEncodingContext ctx) {
    Authentication principal = ctx.getPrincipal();
    String userId = principal.getName();

    IamUser user =
        userRepository
            .findById(userId)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.USER_NOT_FOUND, "token owner not found: " + userId));

    String previousTenant = currentTenantOrNull();
    try {
      tenantContext.setCurrentTenantCode(user.getTenantId());
      List<String> roles =
          myPermissionsService.myPermissions(userId).codes().stream()
              .map(PermissionCode::name)
              .sorted()
              .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
      JwtClaimsSet.Builder claims = ctx.getClaims();
      claims.claim(TENANT_CLAIM, user.getTenantId());

      claims.claim(USER_ID_CLAIM, userId);
      claims.claim(NAME_CLAIM, user.getDisplayName());
      claims.claim(ROLES_CLAIM, roles);
      log.debug(
          "[idp-token-customizer] owner token userId={} tenant={} roles={}",
          userId,
          user.getTenantId(),
          roles.size());
    } finally {
      restoreTenant(previousTenant);
    }
  }

  private String currentTenantOrNull() {
    try {
      return tenantContext.getCurrentTenantCode();
    } catch (TenantContextNotSetException e) {
      return null;
    }
  }

  private void restoreTenant(String previousTenant) {
    if (previousTenant == null) {
      tenantContext.clear();
    } else {
      tenantContext.setCurrentTenantCode(previousTenant);
    }
  }
}
