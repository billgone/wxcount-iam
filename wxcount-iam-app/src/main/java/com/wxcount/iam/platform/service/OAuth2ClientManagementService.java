/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamOauth2Client;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.oauth2.as.IdpClientSeed;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.sdk.enums.AccountStatus;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OAuth2ClientManagementService {

  private static final String ROOT_TEAM_CODE = "root";

  private static final List<String> DEFAULT_SCOPES = List.of("read", "write");

  private static final List<String> DEFAULT_GRANT_TYPES =
      List.of(AuthorizationGrantType.CLIENT_CREDENTIALS.getValue());

  private static final String CLIENT_NAME_SUFFIX = " (platform managed)";

  private final IamOauth2ClientRepository iamOauth2ClientRepository;

  private final RegisteredClientRepository registeredClientRepository;

  private final IamTeamRepository iamTeamRepository;

  private final BCryptPasswordEncoder passwordEncoder;

  public OAuth2ClientManagementService(
      IamOauth2ClientRepository iamOauth2ClientRepository,
      RegisteredClientRepository registeredClientRepository,
      IamTeamRepository iamTeamRepository,
      BCryptPasswordEncoder passwordEncoder) {
    this.iamOauth2ClientRepository = iamOauth2ClientRepository;
    this.registeredClientRepository = registeredClientRepository;
    this.iamTeamRepository = iamTeamRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public UpsertOutcome upsert(
      String tenantCode,
      String clientId,
      String clientSecret,
      List<String> scopes,
      List<String> grantTypes,
      Long accessTokenTtlSeconds) {
    List<String> effectiveScopes = scopes != null ? List.copyOf(scopes) : DEFAULT_SCOPES;
    List<String> effectiveGrantTypes =
        grantTypes != null ? List.copyOf(grantTypes) : DEFAULT_GRANT_TYPES;
    long effectiveTtlSeconds =
        accessTokenTtlSeconds != null
            ? accessTokenTtlSeconds
            : IdpClientSeed.DEFAULT_ACCESS_TOKEN_TTL_SECONDS;

    ensureNoCrossTenantClient(tenantCode, clientId);

    IamOauth2Client existing =
        iamOauth2ClientRepository.findByTenantIdAndClientId(tenantCode, clientId).orElse(null);
    boolean created = existing == null;
    IamOauth2Client row = created ? newRow(tenantCode, clientId) : existing;
    row.setClientSecretHash(passwordEncoder.encode(clientSecret));
    row.setScopes(effectiveScopes);
    IamOauth2Client saved = iamOauth2ClientRepository.save(row);

    upsertRegisteredClient(
        tenantCode, clientId, clientSecret, effectiveGrantTypes, effectiveTtlSeconds);

    log.info(
        "[plt-oauth2-client] upsert {} tenant={} clientId={} scopes={} ttl={}s",
        created ? "created" : "updated",
        tenantCode,
        clientId,
        effectiveScopes,
        effectiveTtlSeconds);
    return new UpsertOutcome(saved, created, effectiveGrantTypes, effectiveTtlSeconds);
  }

  private IamOauth2Client newRow(String tenantCode, String clientId) {
    IamOauth2Client row = new IamOauth2Client();
    row.setTenantId(tenantCode);
    row.setClientId(clientId);
    row.setStatus(AccountStatus.ACTIVE);
    row.setOwnerTeamId(requireRootTeamId(tenantCode));
    row.setClientName(clientId + CLIENT_NAME_SUFFIX);
    return row;
  }

  private String requireRootTeamId(String tenantCode) {
    return iamTeamRepository
        .findByTenantIdAndCode(tenantCode, ROOT_TEAM_CODE)
        .map(IamTeam::getId)
        .orElseThrow(
            () ->
                new NotFoundException(
                    PlatformErrorCode.TENANT_NOT_FOUND,
                    "tenant has no root team (iam baseline not seeded): " + tenantCode));
  }

  private void ensureNoCrossTenantClient(String tenantCode, String clientId) {
    RegisteredClient existing = registeredClientRepository.findByClientId(clientId);
    if (existing == null) {
      return;
    }
    Object existingTenant = existing.getClientSettings().getSetting(IdpClientSeed.SETTING_TENANT);
    if (existingTenant != null && !tenantCode.equals(existingTenant)) {
      throw new ConflictException(
          PlatformErrorCode.OAUTH2_CLIENT_TENANT_MISMATCH,
          new Object[] {clientId, existingTenant, tenantCode});
    }
  }

  private void upsertRegisteredClient(
      String tenantCode,
      String clientId,
      String clientSecret,
      List<String> grantTypes,
      long accessTokenTtlSeconds) {
    RegisteredClient existing = registeredClientRepository.findByClientId(clientId);
    RegisteredClient.Builder builder =
        RegisteredClient.withId(existing != null ? existing.getId() : clientId)
            .clientId(clientId)
            .clientSecret("{noop}" + clientSecret)
            .clientName(clientId + CLIENT_NAME_SUFFIX)
            .clientAuthenticationMethods(
                methods -> methods.add(ClientAuthenticationMethod.CLIENT_SECRET_BASIC))
            .authorizationGrantTypes(
                types -> grantTypes.forEach(grant -> types.add(new AuthorizationGrantType(grant))))
            .clientSettings(
                ClientSettings.builder().setting(IdpClientSeed.SETTING_TENANT, tenantCode).build())
            .tokenSettings(
                TokenSettings.builder()
                    .accessTokenTimeToLive(Duration.ofSeconds(accessTokenTtlSeconds))
                    .build());
    Instant issuedAt = existing != null ? existing.getClientIdIssuedAt() : Instant.now();
    if (issuedAt != null) {
      builder.clientIdIssuedAt(issuedAt);
    }
    registeredClientRepository.save(builder.build());
  }

  public record UpsertOutcome(
      IamOauth2Client client,
      boolean created,
      List<String> grantTypes,
      long accessTokenTtlSeconds) {}
}
