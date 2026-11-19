/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.acl.AclCacheService;
import com.wxcount.iam.core.acl.ResourceType;
import com.wxcount.iam.core.acl.SubjectType;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamOauth2Client;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.dto.iam.client.ClientListResponse;
import com.wxcount.iam.sdk.enums.AccountStatus;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientAdminServiceTest {

  @Mock IamOauth2ClientRepository clientRepo;
  @Mock IamAclEntryRepository aclEntryRepo;
  @Mock IamUserTeamRepository userTeamRepo;
  @Mock AclCacheService aclCacheService;
  @Mock com.wxcount.framework.tenant.TenantContext tenantContext;

  private ClientAdminService clientAdminService;

  @BeforeEach
  void setUp() {
    org.mockito.Mockito.lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t");
    clientAdminService =
        new ClientAdminService(
            clientRepo, aclEntryRepo, userTeamRepo, aclCacheService, tenantContext);
  }

  @Test
  @DisplayName("listClients：返回未软删 client 列表")
  void listClients_returnsClients() {
    IamOauth2Client client1 = new IamOauth2Client();
    client1.setId("1");
    client1.setClientId("client-1");
    client1.setClientName("Client 1");
    client1.setStatus(AccountStatus.ACTIVE);

    IamOauth2Client client2 = new IamOauth2Client();
    client2.setId("2");
    client2.setClientId("client-2");
    client2.setClientName("Client 2");
    client2.setStatus(AccountStatus.ACTIVE);

    when(clientRepo.findByTenantId(
            "t",
            org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.ASC, "id")))
        .thenReturn(List.of(client1, client2));

    List<ClientListResponse> result = clientAdminService.listClients();

    assertThat(result).hasSize(2);
    assertThat(result.get(0).id()).isEqualTo("1");
    assertThat(result.get(0).clientId()).isEqualTo("client-1");
    assertThat(result.get(0).name()).isEqualTo("Client 1");
    assertThat(result.get(1).id()).isEqualTo("2");
  }

  @Test
  @DisplayName("softDeleteByClientId：正常 → 软删 client + 级联软删双重身份 ACL + 缓存失效")
  void softDeleteByClientId_success() {
    IamOauth2Client client = new IamOauth2Client();
    client.setId("1");
    client.setTenantId("t");
    when(clientRepo.findById("1")).thenReturn(Optional.of(client));

    IamAclEntry subjectEntry = new IamAclEntry();
    subjectEntry.setScopeResourceType("NONE");
    subjectEntry.setScopeResourceId("0");
    subjectEntry.setResourceType(ResourceType.KB_CATEGORY);
    subjectEntry.setResourceId("10");
    subjectEntry.setSubjectType(SubjectType.USER);
    subjectEntry.setSubjectId("100");
    subjectEntry.setRoleId("200");
    subjectEntry.setIsDenied(Boolean.FALSE);

    IamAclEntry resourceEntry = new IamAclEntry();
    resourceEntry.setScopeResourceType("NONE");
    resourceEntry.setScopeResourceId("0");
    resourceEntry.setResourceType(ResourceType.OAUTH2_CLIENT);
    resourceEntry.setResourceId("1");
    resourceEntry.setSubjectType(SubjectType.TEAM);
    resourceEntry.setSubjectId("30");
    resourceEntry.setRoleId("200");
    resourceEntry.setIsDenied(Boolean.FALSE);

    when(aclEntryRepo.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.CLIENT, "1"))
        .thenReturn(List.of(subjectEntry));
    when(aclEntryRepo.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.OAUTH2_CLIENT, "1"))
        .thenReturn(List.of(resourceEntry));

    IamUserTeam member = new IamUserTeam();
    IamUser memberUser = new IamUser();
    memberUser.setId("200");
    member.setUser(memberUser);
    when(userTeamRepo.findByTenantIdAndTeamId("t", "30")).thenReturn(List.of(member));

    when(aclEntryRepo.softDeleteBySubject(eq("t"), eq(SubjectType.CLIENT), eq("1"), any()))
        .thenReturn(1);
    when(aclEntryRepo.softDeleteByResource(eq("t"), eq(ResourceType.OAUTH2_CLIENT), eq("1"), any()))
        .thenReturn(1);

    clientAdminService.softDeleteByClientId("1");

    verify(clientRepo).save(client);
    assertThat(client.getDeletedAt()).isNotNull();

    verify(aclEntryRepo).softDeleteBySubject(eq("t"), eq(SubjectType.CLIENT), eq("1"), any());
    verify(aclEntryRepo)
        .softDeleteByResource(eq("t"), eq(ResourceType.OAUTH2_CLIENT), eq("1"), any());

    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<ChainNode>> nodesCaptor = ArgumentCaptor.forClass(List.class);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<Set<String>> usersCaptor = ArgumentCaptor.forClass(Set.class);
    verify(aclCacheService).invalidateOnDelete(nodesCaptor.capture(), usersCaptor.capture());
    org.assertj.core.api.Assertions.assertThat(nodesCaptor.getValue()).hasSize(2);
    org.assertj.core.api.Assertions.assertThat(usersCaptor.getValue())
        .containsExactlyInAnyOrder("100", "200");
  }

  @Test
  @DisplayName("softDeleteByClientId：client 不存在 → NotFoundException")
  void softDeleteByClientId_notFound() {
    when(clientRepo.findById("1")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(NotFoundException.class, () -> clientAdminService.softDeleteByClientId("1"));
    assertThat(ex.getErrorCode()).isEqualTo(IamErrorCode.OAUTH2_CLIENT_NOT_FOUND);
    verify(clientRepo).findById("1");
    verifyNoMoreInteractions(clientRepo);
  }

  @Test
  @DisplayName("softDeleteByClientId：无双重身份 ACL → 只软删 client")
  void softDeleteByClientId_noAclEntries() {
    IamOauth2Client client = new IamOauth2Client();
    client.setId("1");
    client.setTenantId("t");
    when(clientRepo.findById("1")).thenReturn(Optional.of(client));
    when(aclEntryRepo.findByTenantIdAndSubjectTypeAndSubjectId("t", SubjectType.CLIENT, "1"))
        .thenReturn(List.of());
    when(aclEntryRepo.findByTenantIdAndResourceTypeAndResourceId(
            "t", ResourceType.OAUTH2_CLIENT, "1"))
        .thenReturn(List.of());
    when(aclEntryRepo.softDeleteBySubject(eq("t"), eq(SubjectType.CLIENT), eq("1"), any()))
        .thenReturn(0);
    when(aclEntryRepo.softDeleteByResource(eq("t"), eq(ResourceType.OAUTH2_CLIENT), eq("1"), any()))
        .thenReturn(0);

    clientAdminService.softDeleteByClientId("1");

    verify(clientRepo).save(client);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<List<ChainNode>> nodesCaptor = ArgumentCaptor.forClass(List.class);
    @SuppressWarnings("unchecked")
    ArgumentCaptor<Set<String>> usersCaptor = ArgumentCaptor.forClass(Set.class);
    verify(aclCacheService).invalidateOnDelete(nodesCaptor.capture(), usersCaptor.capture());
    org.assertj.core.api.Assertions.assertThat(nodesCaptor.getValue()).isEmpty();
    org.assertj.core.api.Assertions.assertThat(usersCaptor.getValue()).isEmpty();
  }
}
