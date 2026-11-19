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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class OAuth2ClientManagementServiceTest {

  private static final String TENANT = "yuncui";

  private static final String CLIENT_ID = "yuncui.dev-client";

  private static final String CLIENT_SECRET = "dev-secret";

  @Mock private IamOauth2ClientRepository iamOauth2ClientRepository;

  @Mock private RegisteredClientRepository registeredClientRepository;

  @Mock private IamTeamRepository iamTeamRepository;

  @Mock private BCryptPasswordEncoder passwordEncoder;

  private OAuth2ClientManagementService service;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    service =
        new OAuth2ClientManagementService(
            iamOauth2ClientRepository,
            registeredClientRepository,
            iamTeamRepository,
            passwordEncoder);
  }

  @Test
  @DisplayName(
      "新 clientId：两表各落一行（iam bcrypt + AS idp.tenant/BASIC/client_credentials/TTL），created=true")
  void upsert_newClient_persistsBothTables() {
    when(iamOauth2ClientRepository.findByTenantIdAndClientId(TENANT, CLIENT_ID))
        .thenReturn(Optional.empty());
    when(iamTeamRepository.findByTenantIdAndCode(TENANT, "root"))
        .thenReturn(Optional.of(rootTeam("team-root-1")));
    when(passwordEncoder.encode(CLIENT_SECRET)).thenReturn("bcrypt-hash");
    when(iamOauth2ClientRepository.save(any(IamOauth2Client.class)))
        .thenAnswer(inv -> inv.getArgument(0));
    when(registeredClientRepository.findByClientId(CLIENT_ID)).thenReturn(null);

    OAuth2ClientManagementService.UpsertOutcome outcome =
        service.upsert(TENANT, CLIENT_ID, CLIENT_SECRET, null, null, null);

    assertThat(outcome.created()).isTrue();
    IamOauth2Client row = outcome.client();
    assertThat(row.getTenantId()).isEqualTo(TENANT);
    assertThat(row.getClientId()).isEqualTo(CLIENT_ID);
    assertThat(row.getClientSecretHash()).as("iam 行存 bcrypt hash（不落明文）").isEqualTo("bcrypt-hash");
    assertThat(row.getScopes()).containsExactly("read", "write");
    assertThat(row.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    assertThat(row.getOwnerTeamId()).isEqualTo("team-root-1");

    ArgumentCaptor<IamOauth2Client> iamCaptor = ArgumentCaptor.forClass(IamOauth2Client.class);
    verify(iamOauth2ClientRepository, times(1)).save(iamCaptor.capture());
    assertThat(iamCaptor.getValue()).isSameAs(row);

    ArgumentCaptor<RegisteredClient> captor = ArgumentCaptor.forClass(RegisteredClient.class);
    verify(registeredClientRepository).save(captor.capture());
    RegisteredClient saved = captor.getValue();
    assertThat(saved.getId()).isEqualTo(CLIENT_ID);
    assertThat(saved.getClientId()).isEqualTo(CLIENT_ID);
    assertThat(saved.getClientSecret())
        .as("AS 行 secret 为 {noop} 明文形态（delegating encoder 认前缀，同 IdpClientSeed 机器流约定）")
        .isEqualTo("{noop}" + CLIENT_SECRET);
    assertThat(saved.getClientAuthenticationMethods())
        .contains(ClientAuthenticationMethod.CLIENT_SECRET_BASIC);
    assertThat(saved.getAuthorizationGrantTypes())
        .contains(AuthorizationGrantType.CLIENT_CREDENTIALS);
    String tenantSetting = saved.getClientSettings().getSetting(IdpClientSeed.SETTING_TENANT);
    assertThat(tenantSetting)
        .as("idp.tenant 设置 = tenantCode（机器流 tenant claim 的注册侧源）")
        .isEqualTo(TENANT);
    assertThat(saved.getTokenSettings().getAccessTokenTimeToLive())
        .isEqualTo(Duration.ofSeconds(900));
  }

  @Test
  @DisplayName(
      "已存在 clientId：不新插行——iam 行换 secret/scopes，AS 行沿用原 id/issuedAt 换 secret/TTL，created=false")
  void upsert_existingClient_updatesSecretAndConfig() {
    IamOauth2Client existing = existingRow();
    when(iamOauth2ClientRepository.findByTenantIdAndClientId(TENANT, CLIENT_ID))
        .thenReturn(Optional.of(existing));
    when(passwordEncoder.encode("new-secret")).thenReturn("new-bcrypt-hash");
    when(iamOauth2ClientRepository.save(any(IamOauth2Client.class)))
        .thenAnswer(inv -> inv.getArgument(0));
    Instant originalIssuedAt = Instant.parse("2026-01-01T00:00:00Z");
    when(registeredClientRepository.findByClientId(CLIENT_ID))
        .thenReturn(
            RegisteredClient.withId(CLIENT_ID)
                .clientId(CLIENT_ID)
                .clientIdIssuedAt(originalIssuedAt)
                .clientSecret("{noop}old-secret")
                .clientName("old name")
                .clientAuthenticationMethods(
                    methods -> methods.add(ClientAuthenticationMethod.CLIENT_SECRET_BASIC))
                .authorizationGrantTypes(
                    types -> types.add(AuthorizationGrantType.CLIENT_CREDENTIALS))
                .clientSettings(
                    ClientSettings.builder().setting(IdpClientSeed.SETTING_TENANT, TENANT).build())
                .build());

    OAuth2ClientManagementService.UpsertOutcome outcome =
        service.upsert(
            TENANT,
            CLIENT_ID,
            "new-secret",
            List.of("openid"),
            List.of(AuthorizationGrantType.CLIENT_CREDENTIALS.getValue()),
            1800L);

    assertThat(outcome.created()).isFalse();

    assertThat(existing.getClientSecretHash()).isEqualTo("new-bcrypt-hash");
    assertThat(existing.getScopes()).containsExactly("openid");
    assertThat(existing.getOwnerTeamId()).as("更新不重写归属（root 团队不重复查）").isEqualTo("team-existing");

    verifyNoInteractions(iamTeamRepository);
    verify(iamOauth2ClientRepository, times(1)).save(existing);

    ArgumentCaptor<RegisteredClient> captor = ArgumentCaptor.forClass(RegisteredClient.class);
    verify(registeredClientRepository).save(captor.capture());
    RegisteredClient saved = captor.getValue();
    assertThat(saved.getId()).isEqualTo(CLIENT_ID);
    assertThat(saved.getClientIdIssuedAt()).isEqualTo(originalIssuedAt);
    assertThat(saved.getClientSecret()).isEqualTo("{noop}new-secret");
    assertThat(saved.getTokenSettings().getAccessTokenTimeToLive())
        .isEqualTo(Duration.ofSeconds(1800));
    String tenantSetting = saved.getClientSettings().getSetting(IdpClientSeed.SETTING_TENANT);
    assertThat(tenantSetting).isEqualTo(TENANT);
  }

  @Test
  @DisplayName("缺省值：scopes/grantTypes/TTL 缺省 → read+write / client_credentials / 900s（请求锚形态）")
  void upsert_optionalsAbsent_appliesDefaults() {
    when(iamOauth2ClientRepository.findByTenantIdAndClientId(TENANT, CLIENT_ID))
        .thenReturn(Optional.empty());
    when(iamTeamRepository.findByTenantIdAndCode(TENANT, "root"))
        .thenReturn(Optional.of(rootTeam("team-root-1")));
    when(passwordEncoder.encode(CLIENT_SECRET)).thenReturn("bcrypt-hash");
    when(iamOauth2ClientRepository.save(any(IamOauth2Client.class)))
        .thenAnswer(inv -> inv.getArgument(0));
    when(registeredClientRepository.findByClientId(CLIENT_ID)).thenReturn(null);

    OAuth2ClientManagementService.UpsertOutcome outcome =
        service.upsert(TENANT, CLIENT_ID, CLIENT_SECRET, null, null, null);

    assertThat(outcome.client().getScopes()).containsExactly("read", "write");
    assertThat(outcome.grantTypes())
        .containsExactly(AuthorizationGrantType.CLIENT_CREDENTIALS.getValue());
    assertThat(outcome.accessTokenTtlSeconds()).isEqualTo(900L);
  }

  @Test
  @DisplayName("租户无 root 团队：NotFound 直接拒，两表零写入（no fallback）")
  void upsert_missingRootTeam_failsFast() {
    when(iamOauth2ClientRepository.findByTenantIdAndClientId(TENANT, CLIENT_ID))
        .thenReturn(Optional.empty());
    when(iamTeamRepository.findByTenantIdAndCode(TENANT, "root")).thenReturn(Optional.empty());

    NotFoundException ex =
        catchThrowableOfType(
            () -> service.upsert(TENANT, CLIENT_ID, CLIENT_SECRET, null, null, null),
            NotFoundException.class);
    assertThat(ex).as("租户无 root 团队必须 fail-fast（NotFound，不让 DB 外键抛 500）").isNotNull();
    assertThat(ex.getErrorCode()).isEqualTo(PlatformErrorCode.TENANT_NOT_FOUND);
    assertThat(ex.getMessage()).contains("root team");

    verify(registeredClientRepository).findByClientId(CLIENT_ID);
    verifyNoMoreInteractions(registeredClientRepository);
    verify(iamOauth2ClientRepository).findByTenantIdAndClientId(TENANT, CLIENT_ID);
    verifyNoMoreInteractions(iamOauth2ClientRepository);
  }

  @Test
  @DisplayName("跨租户 clientId 冲突：AS 行已属他租户（idp.tenant 不同）→ 409 两表零写入（final review Important）")
  void upsert_crossTenantClientId_conflictBothTablesUntouched() {

    when(iamOauth2ClientRepository.findByTenantIdAndClientId(TENANT, CLIENT_ID))
        .thenReturn(Optional.empty());

    when(registeredClientRepository.findByClientId(CLIENT_ID))
        .thenReturn(
            RegisteredClient.withId(CLIENT_ID)
                .clientId(CLIENT_ID)
                .clientSecret("{noop}other-tenant-secret")
                .clientAuthenticationMethods(
                    methods -> methods.add(ClientAuthenticationMethod.CLIENT_SECRET_BASIC))
                .authorizationGrantTypes(
                    types -> types.add(AuthorizationGrantType.CLIENT_CREDENTIALS))
                .clientSettings(
                    ClientSettings.builder()
                        .setting(IdpClientSeed.SETTING_TENANT, "another_tenant")
                        .build())
                .build());

    ConflictException ex =
        catchThrowableOfType(
            () -> service.upsert(TENANT, CLIENT_ID, CLIENT_SECRET, null, null, null),
            ConflictException.class);
    assertThat(ex).as("AS 行已属他租户必须 409 拒绝（放行会改写他租户 AS 行 + 本租户插孤儿 iam 行）").isNotNull();

    assertThat(ex.getMessage()).isEqualTo("plt.oauth2_client.tenant_mismatch");

    verifyNoInteractions(iamOauth2ClientRepository);
    verify(registeredClientRepository).findByClientId(CLIENT_ID);
    verifyNoMoreInteractions(registeredClientRepository);
  }

  private IamTeam rootTeam(String id) {
    IamTeam team = new IamTeam();
    team.setId(id);
    return team;
  }

  private IamOauth2Client existingRow() {
    IamOauth2Client row = new IamOauth2Client();
    row.setTenantId(TENANT);
    row.setClientId(CLIENT_ID);
    row.setClientSecretHash("old-bcrypt-hash");
    row.setClientName(CLIENT_ID + " (platform managed)");
    row.setScopes(new java.util.ArrayList<>(List.of("read", "write")));
    row.setStatus(AccountStatus.ACTIVE);
    row.setOwnerTeamId("team-existing");
    return row;
  }
}
