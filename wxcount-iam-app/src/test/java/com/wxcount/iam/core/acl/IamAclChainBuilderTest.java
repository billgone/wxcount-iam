/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import com.wxcount.iam.sdk.error.PositionErrorCode;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IamAclChainBuilderTest {

  @Mock IamUserRepository userRepository;
  @Mock IamTeamRepository teamRepository;
  @Mock IamPositionRepository positionRepository;
  @Mock IamRoleRepository roleRepository;
  @Mock IamOauth2ClientRepository oauth2ClientRepository;
  @Mock IamTeamChainApi teamChainApi;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private IamAclChainBuilder builder;

  @BeforeEach
  void setUp() {

    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    builder =
        new IamAclChainBuilder(
            userRepository,
            teamRepository,
            positionRepository,
            roleRepository,
            oauth2ClientRepository,
            teamChainApi,
            tenantContext);
  }

  @Test
  @DisplayName("supports：包含 6 个 iam 类型")
  void supports_returnsSixTypes() {
    assertThat(builder.supports())
        .containsExactlyInAnyOrder(
            ResourceType.IAM_USER.name(),
            ResourceType.IAM_TEAM.name(),
            ResourceType.IAM_POSITION.name(),
            ResourceType.IAM_ROLE.name(),
            ResourceType.OAUTH2_CLIENT.name(),
            ResourceType.SYS_CONFIG.name());
  }

  @Test
  @DisplayName("buildChain IAM_USER：实例段+范围段+根实例末端")
  void buildChain_iamUser() {
    IamUser user = new IamUser();
    user.setTenantId("t");
    user.setOwnerTeamId("5");
    when(userRepository.findById("10")).thenReturn(Optional.of(user));
    when(teamChainApi.getAncestorTeamIds("5")).thenReturn(List.of("5", "1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    List<ChainNode> chain = builder.buildChain(ResourceType.IAM_USER.name(), "10");

    assertThat(chain.get(0)).isEqualTo(ChainNode.instance(ResourceType.IAM_USER.name(), "10"));

    assertThat(chain.get(1)).isEqualTo(ChainNode.scoped("5", ResourceType.IAM_USER.name()));
    assertThat(chain.get(2)).isEqualTo(ChainNode.scoped("1", ResourceType.IAM_USER.name()));

    assertThat(chain.get(3)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "1"));
  }

  @Test
  @DisplayName("buildChain IAM_USER：用户不存在 → NotFoundException")
  void buildChain_iamUser_notFound() {
    when(userRepository.findById("10")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(
            NotFoundException.class, () -> builder.buildChain(ResourceType.IAM_USER.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.USER_NOT_FOUND);
  }

  @Test
  @DisplayName("buildChain IAM_POSITION：实例段+范围段+根实例末端")
  void buildChain_iamPosition() {
    var position = new com.wxcount.iam.core.entity.IamPosition();
    position.setTenantId("t");
    position.setOwnerTeamId("5");
    when(positionRepository.findById("10")).thenReturn(Optional.of(position));
    when(teamChainApi.getAncestorTeamIds("5")).thenReturn(List.of("5", "1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    List<ChainNode> chain = builder.buildChain(ResourceType.IAM_POSITION.name(), "10");
    assertThat(chain.get(0)).isEqualTo(ChainNode.instance(ResourceType.IAM_POSITION.name(), "10"));
    assertThat(chain.get(1)).isEqualTo(ChainNode.scoped("5", ResourceType.IAM_POSITION.name()));
    assertThat(chain.get(2)).isEqualTo(ChainNode.scoped("1", ResourceType.IAM_POSITION.name()));
    assertThat(chain.get(3)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "1"));
  }

  @Test
  @DisplayName("buildChain IAM_POSITION：岗位不存在 → NotFoundException")
  void buildChain_iamPosition_notFound() {
    when(positionRepository.findById("10")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(
            NotFoundException.class,
            () -> builder.buildChain(ResourceType.IAM_POSITION.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(PositionErrorCode.NOT_FOUND);
  }

  @Test
  @DisplayName("buildChain IAM_ROLE：实例段+范围段+根实例末端")
  void buildChain_iamRole() {
    var role = new com.wxcount.iam.core.entity.IamRole();
    role.setTenantId("t");
    role.setOwnerTeamId("5");
    when(roleRepository.findById("10")).thenReturn(Optional.of(role));
    when(teamChainApi.getAncestorTeamIds("5")).thenReturn(List.of("5", "1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    List<ChainNode> chain = builder.buildChain(ResourceType.IAM_ROLE.name(), "10");
    assertThat(chain.get(0)).isEqualTo(ChainNode.instance(ResourceType.IAM_ROLE.name(), "10"));
    assertThat(chain.get(1)).isEqualTo(ChainNode.scoped("5", ResourceType.IAM_ROLE.name()));
    assertThat(chain.get(2)).isEqualTo(ChainNode.scoped("1", ResourceType.IAM_ROLE.name()));
    assertThat(chain.get(3)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "1"));
  }

  @Test
  @DisplayName("buildChain IAM_ROLE：角色不存在 → NotFoundException")
  void buildChain_iamRole_notFound() {
    when(roleRepository.findById("10")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(
            NotFoundException.class, () -> builder.buildChain(ResourceType.IAM_ROLE.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.ROLE_NOT_FOUND);
  }

  @Test
  @DisplayName("buildChain OAUTH2_CLIENT：实例段+范围段+根实例末端")
  void buildChain_oauth2Client() {
    var client = new com.wxcount.iam.core.entity.IamOauth2Client();
    client.setTenantId("t");
    client.setOwnerTeamId("5");
    when(oauth2ClientRepository.findById("10")).thenReturn(Optional.of(client));
    when(teamChainApi.getAncestorTeamIds("5")).thenReturn(List.of("5", "1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    List<ChainNode> chain = builder.buildChain(ResourceType.OAUTH2_CLIENT.name(), "10");
    assertThat(chain.get(0)).isEqualTo(ChainNode.instance(ResourceType.OAUTH2_CLIENT.name(), "10"));
    assertThat(chain.get(1)).isEqualTo(ChainNode.scoped("5", ResourceType.OAUTH2_CLIENT.name()));
    assertThat(chain.get(2)).isEqualTo(ChainNode.scoped("1", ResourceType.OAUTH2_CLIENT.name()));
    assertThat(chain.get(3)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "1"));
  }

  @Test
  @DisplayName("buildChain OAUTH2_CLIENT：客户端不存在 → NotFoundException")
  void buildChain_oauth2Client_notFound() {
    when(oauth2ClientRepository.findById("10")).thenReturn(Optional.empty());
    NotFoundException ex =
        assertThrows(
            NotFoundException.class,
            () -> builder.buildChain(ResourceType.OAUTH2_CLIENT.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.OAUTH2_CLIENT_NOT_FOUND);
  }

  @Test
  @DisplayName("buildChain IAM_TEAM：实例段（树祖先）+范围段（parent 祖先）+根实例末端")
  void buildChain_iamTeam() {
    when(teamChainApi.getAncestorTeamIds("10")).thenReturn(List.of("10", "5", "1"));
    when(teamChainApi.getRootTeamId()).thenReturn("1");

    List<ChainNode> chain = builder.buildChain(ResourceType.IAM_TEAM.name(), "10");

    assertThat(chain.get(0)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "10"));
    assertThat(chain.get(1)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "5"));
    assertThat(chain.get(2)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "1"));

    assertThat(chain.get(3)).isEqualTo(ChainNode.scoped("5", ResourceType.IAM_TEAM.name()));
    assertThat(chain.get(4)).isEqualTo(ChainNode.scoped("1", ResourceType.IAM_TEAM.name()));

    assertThat(chain.get(5)).isEqualTo(ChainNode.instance(ResourceType.IAM_TEAM.name(), "1"));
  }

  @Test
  @DisplayName("buildChain IAM_TEAM：团队不存在 → NotFoundException")
  void buildChain_iamTeam_notFound() {
    when(teamChainApi.getAncestorTeamIds("10")).thenReturn(List.of());
    NotFoundException ex =
        assertThrows(
            NotFoundException.class, () -> builder.buildChain(ResourceType.IAM_TEAM.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(TeamErrorCode.NOT_FOUND);
  }

  @Test
  @DisplayName("buildChain SYS_CONFIG：抛 SystemException")
  void buildChain_sysConfig_throws() {
    SystemException ex =
        assertThrows(
            SystemException.class, () -> builder.buildChain(ResourceType.SYS_CONFIG.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }

  @Test
  @DisplayName("buildChain：owner_team_id 悬空（团队不存在）→ SystemException")
  void buildChain_ownerTeamDangling_throws() {
    IamUser user = new IamUser();
    user.setTenantId("t");
    user.setOwnerTeamId("99");
    when(userRepository.findById("10")).thenReturn(Optional.of(user));
    when(teamChainApi.getAncestorTeamIds("99")).thenReturn(List.of());

    SystemException ex =
        assertThrows(
            SystemException.class, () -> builder.buildChain(ResourceType.IAM_USER.name(), "10"));
    assertThat(ex.getErrorCode()).isEqualTo(SystemErrorCode.INTERNAL_ERROR);
  }
}
