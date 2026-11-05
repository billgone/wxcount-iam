/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AclAuthorizationTest {

  @Mock AclCallerResolver callerResolver;
  @Mock AclService aclService;
  @Mock AclResolver aclResolver;

  private AclAuthorization authorization;

  @BeforeEach
  void setUp() {
    authorization = new AclAuthorization(callerResolver, aclService, aclResolver);
  }

  @Test
  @DisplayName("hasOnUser：权限通过 → 返回 true")
  void hasOnUser_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_USER.name(), "10")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_MANAGE.name()));

    boolean result = authorization.hasOnUser("IAM_USER_MANAGE", "10");

    assertThat(result).isTrue();
  }

  @Test
  @DisplayName("hasOnUser：权限拒绝 → 抛 ForbiddenException")
  void hasOnUser_denied() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_USER.name(), "10")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_VIEW.name()));

    assertThatThrownBy(() -> authorization.hasOnUser("IAM_USER_MANAGE", "10"))
        .isInstanceOf(ForbiddenException.class)
        .extracting("errorCode")
        .isEqualTo(IamErrorCode.ACCESS_DENIED);
  }

  @Test
  @DisplayName("hasOnTeam：权限通过 → 返回 true")
  void hasOnTeam_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_TEAM.name(), "20")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_TEAM_MANAGE.name()));

    boolean result = authorization.hasOnTeam("IAM_TEAM_MANAGE", "20");

    assertThat(result).isTrue();
  }

  @Test
  @DisplayName("hasOnTeam：权限拒绝 → 抛 ForbiddenException")
  void hasOnTeam_denied() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_TEAM.name(), "20")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_TEAM_VIEW.name()));

    assertThatThrownBy(() -> authorization.hasOnTeam("IAM_TEAM_MANAGE", "20"))
        .isInstanceOf(ForbiddenException.class);
  }

  @Test
  @DisplayName("hasOnPosition：权限通过 → 返回 true")
  void hasOnPosition_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_POSITION.name(), "30")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_POSITION_MANAGE.name()));

    boolean result = authorization.hasOnPosition("IAM_POSITION_MANAGE", "30");

    assertThat(result).isTrue();
  }

  @Test
  @DisplayName("hasOnPosition：权限拒绝 → 抛 ForbiddenException")
  void hasOnPosition_denied() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_POSITION.name(), "30")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_POSITION_VIEW.name()));

    assertThatThrownBy(() -> authorization.hasOnPosition("IAM_POSITION_MANAGE", "30"))
        .isInstanceOf(ForbiddenException.class);
  }

  @Test
  @DisplayName("hasOnTeamScope：权限通过 → 返回 true")
  void hasOnTeamScope_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_USER.name(), "0")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_INVITE.name()));

    boolean result = authorization.hasOnTeamScope("IAM_USER_INVITE", ResourceType.IAM_USER, "20");

    assertThat(result).isTrue();
  }

  @Test
  @DisplayName("hasOnTeamScope：权限拒绝 → 抛 ForbiddenException")
  void hasOnTeamScope_denied() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.IAM_USER.name(), "0")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.IAM_USER_VIEW.name()));

    assertThatThrownBy(
            () -> authorization.hasOnTeamScope("IAM_USER_INVITE", ResourceType.IAM_USER, "20"))
        .isInstanceOf(ForbiddenException.class);
  }

  @Test
  @DisplayName("hasOnRoot：权限通过 → 返回 true")
  void hasOnRoot_success() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.getRootTeamId()).thenReturn("1");
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.SYS_CONFIG.name(), "0")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.SYS_CONFIG_LLM_MANAGE.name()));

    boolean result = authorization.hasOnRoot("SYS_CONFIG_LLM_MANAGE", ResourceType.SYS_CONFIG);

    assertThat(result).isTrue();
  }

  @Test
  @DisplayName("hasOnRoot：权限拒绝 → 抛 ForbiddenException")
  void hasOnRoot_denied() {
    AclSubject caller = AclSubject.user("1", Set.of());
    when(callerResolver.currentCaller()).thenReturn(caller);
    when(aclService.getRootTeamId()).thenReturn("1");
    when(aclService.buildChain(any(ChainNode.class)))
        .thenReturn(List.of(new ChainNode("NONE", "0", ResourceType.SYS_CONFIG.name(), "0")));
    when(aclResolver.resolve(eq(caller), any(), eq(null)))
        .thenReturn(Set.of(PermissionCode.SYS_CONFIG_VIEW.name()));

    assertThatThrownBy(
            () -> authorization.hasOnRoot("SYS_CONFIG_LLM_MANAGE", ResourceType.SYS_CONFIG))
        .isInstanceOf(ForbiddenException.class);
  }
}
