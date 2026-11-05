/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.InternalErrorException;
import com.wxcount.iam.core.entity.IamOauth2Client;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.core.framework.web.UserContext;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AclCallerResolverTest {

  private static final String USER_ID = "101";
  private static final String CLIENT_PK = "301";
  private static final String CLIENT_ID = "guolian.dev-client";

  @Mock private UserTeamLookup userTeamLookup;
  @Mock private IamOauth2ClientRepository oauth2ClientRepository;
  @Mock private com.wxcount.framework.tenant.TenantContext tenantContext;
  @Mock private Authentication authentication;

  private AclCallerResolver resolver;

  @BeforeEach
  void setUp() {
    resolver = new AclCallerResolver(userTeamLookup, oauth2ClientRepository, tenantContext);
    SecurityContextHolder.clearContext();
    UserContext.clear();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
    UserContext.clear();
  }

  @Test
  @DisplayName("JWT 含 user_id → USER（teamIds 经 UserTeamLookup）；即便有 UserContext 也以 JWT 为准")
  void jwtUser_takesPrecedenceOverUserContext() {
    Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("user_id", USER_ID).build();
    when(authentication.getPrincipal()).thenReturn(jwt);
    SecurityContextHolder.getContext().setAuthentication(authentication);
    when(userTeamLookup.findTeamIdsOfUser(USER_ID)).thenReturn(Set.of("201", "202"));

    UserContext.set(new IamUserContext("t1", "999"));

    AclSubject subject = resolver.currentCaller();

    assertThat(subject.subjectType()).isEqualTo(AclSubject.TYPE_USER);
    assertThat(subject.subjectId()).isEqualTo(USER_ID);
    assertThat(subject.teamIds()).containsExactlyInAnyOrder("201", "202");
  }

  @Test
  @DisplayName("JWT 无 user_id 含 client_id → CLIENT（teamIds 恒空）")
  void jwtClient_constructsClientSubject() {
    Jwt jwt = Jwt.withTokenValue("t").header("alg", "none").claim("client_id", CLIENT_ID).build();
    when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    when(authentication.getPrincipal()).thenReturn(jwt);
    SecurityContextHolder.getContext().setAuthentication(authentication);
    IamOauth2Client client = org.mockito.Mockito.mock(IamOauth2Client.class);
    when(client.getId()).thenReturn(CLIENT_PK);
    when(oauth2ClientRepository.findByTenantIdAndClientId("t", CLIENT_ID))
        .thenReturn(Optional.of(client));

    AclSubject subject = resolver.currentCaller();

    assertThat(subject.subjectType()).isEqualTo(AclSubject.TYPE_CLIENT);
    assertThat(subject.subjectId()).isEqualTo(CLIENT_PK);
    assertThat(subject.teamIds()).isEmpty();
  }

  @Test
  @DisplayName("无 JWT 有 UserContext → USER（UserContext seam，teamIds 经 UserTeamLookup）")
  void noJwt_userContextSeam_constructsUserSubject() {

    UserContext.set(new IamUserContext("t1", USER_ID));
    when(userTeamLookup.findTeamIdsOfUser(USER_ID)).thenReturn(Set.of("201"));

    AclSubject subject = resolver.currentCaller();

    assertThat(subject.subjectType()).isEqualTo(AclSubject.TYPE_USER);
    assertThat(subject.subjectId()).isEqualTo(USER_ID);
    assertThat(subject.teamIds()).containsExactlyInAnyOrder("201");
  }

  @Test
  @DisplayName("无 JWT 且无 UserContext → InternalErrorException（no fallback，不返回默认主体）")
  void noJwtNoUserContext_throws() {
    assertThatThrownBy(() -> resolver.currentCaller()).isInstanceOf(InternalErrorException.class);
  }

  @Test
  @DisplayName(
      "无 JWT 且 UserContext.userId 为 null → InternalErrorException（CLIENT 无 UserContext 通道）")
  void noJwt_nullUserId_throws() {
    UserContext.set(new IamUserContext("t1", null));
    assertThatThrownBy(() -> resolver.currentCaller()).isInstanceOf(InternalErrorException.class);
  }
}
