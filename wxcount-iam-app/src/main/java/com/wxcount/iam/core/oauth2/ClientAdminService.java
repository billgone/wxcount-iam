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
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.dto.iam.client.ClientListResponse;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ClientAdminService {

  private final IamOauth2ClientRepository clientRepo;
  private final IamAclEntryRepository aclEntryRepo;
  private final IamUserTeamRepository userTeamRepo;
  private final AclCacheService aclCacheService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public ClientAdminService(
      IamOauth2ClientRepository clientRepo,
      IamAclEntryRepository aclEntryRepo,
      IamUserTeamRepository userTeamRepo,
      AclCacheService aclCacheService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.clientRepo = clientRepo;
    this.aclEntryRepo = aclEntryRepo;
    this.userTeamRepo = userTeamRepo;
    this.aclCacheService = aclCacheService;
    this.tenantContext = tenantContext;
  }

  public List<ClientListResponse> listClients() {
    return clientRepo
        .findByTenantId(tenantContext.getCurrentTenantCode(), Sort.by(Sort.Direction.ASC, "id"))
        .stream()
        .map(
            c ->
                new ClientListResponse(
                    c.getId(), c.getClientId(), c.getClientName(), c.getStatus()))
        .toList();
  }

  public void softDeleteByClientId(String id) {

    IamOauth2Client client =
        clientRepo
            .findById(id)
            .filter(c -> tenantContext.getCurrentTenantCode().equals(c.getTenantId()))
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.OAUTH2_CLIENT_NOT_FOUND, "client not found: " + id));
    OffsetDateTime now = OffsetDateTime.now();
    client.setDeletedAt(now);
    clientRepo.save(client);

    List<ChainNode> affectedNodes = new ArrayList<>();
    Set<String> affectedUsers = new HashSet<>();
    collectClientDeleteImpact(id, affectedNodes, affectedUsers);
    int cascadedSubject =
        aclEntryRepo.softDeleteBySubject(client.getTenantId(), SubjectType.CLIENT, id, now);
    int cascadedResource =
        aclEntryRepo.softDeleteByResource(
            client.getTenantId(), ResourceType.OAUTH2_CLIENT, id, now);
    log.info(
        "[client] softDeleted id={} cascadedSubjectAcl={} cascadedResourceAcl={}",
        id,
        cascadedSubject,
        cascadedResource);

    aclCacheService.invalidateOnDelete(affectedNodes, affectedUsers);
  }

  private void collectClientDeleteImpact(
      String clientId, List<ChainNode> affectedNodes, Set<String> affectedUsers) {
    String tenantId = tenantContext.getCurrentTenantCode();
    List<IamAclEntry> dual = new ArrayList<>();
    dual.addAll(
        aclEntryRepo.findByTenantIdAndSubjectTypeAndSubjectId(
            tenantId, SubjectType.CLIENT, clientId));
    dual.addAll(
        aclEntryRepo.findByTenantIdAndResourceTypeAndResourceId(
            tenantId, ResourceType.OAUTH2_CLIENT, clientId));
    for (IamAclEntry entry : dual) {
      affectedNodes.add(
          new ChainNode(
              entry.getScopeResourceType(),
              entry.getScopeResourceId(),
              entry.getResourceType().name(),
              entry.getResourceId()));
      SubjectType subjectType = entry.getSubjectType();
      if (subjectType == SubjectType.USER) {
        affectedUsers.add(entry.getSubjectId());
      } else if (subjectType == SubjectType.TEAM) {
        for (IamUserTeam member :
            userTeamRepo.findByTenantIdAndTeamId(tenantId, entry.getSubjectId())) {
          affectedUsers.add(member.getUser().getId());
        }
      }

    }
  }
}
