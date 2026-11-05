/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamRole;
import com.wxcount.iam.core.entity.IamRolePermission;
import com.wxcount.iam.core.repository.IamRolePermissionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.role.RoleAdminService;
import com.wxcount.iam.sdk.api.iam.AclApi;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.dto.iam.acl.AclBatchOperation;
import com.wxcount.iam.sdk.dto.iam.acl.AclBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclDenyRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclEntryResponse;
import com.wxcount.iam.sdk.dto.iam.acl.AclEntrySource;
import com.wxcount.iam.sdk.dto.iam.acl.AclGrantRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclResolveResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleCreateRequest;
import com.wxcount.iam.sdk.dto.iam.role.RoleResponse;
import com.wxcount.iam.sdk.dto.iam.role.RoleUpdatePermissionsRequest;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Primary
@Slf4j

@SuppressWarnings({
  "PMD.CouplingBetweenObjects",
  "PMD.TooManyMethods",
  "PMD.GodClass",
  "PMD.UseConcurrentHashMap"
})
public class AclFacade implements AclApi {

  private final AclService aclService;
  private final RoleAdminService roleAdminService;
  private final AclResolver aclResolver;
  private final AclEntryLookup entryLookup;
  private final AclCallerResolver callerResolver;
  private final UserTeamLookup userTeamLookup;
  private final IamRoleRepository roleRepository;
  private final IamRolePermissionRepository rolePermissionRepository;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;
  private final AclChangedPublisher aclChangedPublisher;

  public AclFacade(
      AclService aclService,
      RoleAdminService roleAdminService,
      AclResolver aclResolver,
      AclEntryLookup entryLookup,
      AclCallerResolver callerResolver,
      UserTeamLookup userTeamLookup,
      IamRoleRepository roleRepository,
      IamRolePermissionRepository rolePermissionRepository,
      com.wxcount.framework.tenant.TenantContext tenantContext,
      AclChangedPublisher aclChangedPublisher) {
    this.aclService = aclService;
    this.roleAdminService = roleAdminService;
    this.aclResolver = aclResolver;
    this.entryLookup = entryLookup;
    this.callerResolver = callerResolver;
    this.userTeamLookup = userTeamLookup;
    this.roleRepository = roleRepository;
    this.rolePermissionRepository = rolePermissionRepository;
    this.tenantContext = tenantContext;
    this.aclChangedPublisher = aclChangedPublisher;
  }

  @Override
  @Transactional("iamTransactionManager")
  public void grant(AclGrantRequest request) {
    AclSubject caller = callerResolver.currentCaller();
    SubjectType subjectType = parseClientSubjectType(request.subjectType());
    ChainNode target =
        nodeOf(
            request.scopeResourceType(),
            request.scopeResourceId(),
            request.resourceType(),
            request.resourceId());
    aclService.grant(caller, target, subjectType, request.subjectId(), request.roleId());
    publishAclChanged(subjectType, request.subjectId());
  }

  @Override
  @Transactional("iamTransactionManager")
  public void deny(AclDenyRequest request) {
    AclSubject caller = callerResolver.currentCaller();
    SubjectType subjectType = parseClientSubjectType(request.subjectType());
    ChainNode target =
        nodeOf(
            request.scopeResourceType(),
            request.scopeResourceId(),
            request.resourceType(),
            request.resourceId());
    aclService.deny(caller, target, subjectType, request.subjectId());
    publishAclChanged(subjectType, request.subjectId());
  }

  @Override
  @Transactional("iamTransactionManager")
  public void clear(
      String scopeResourceType,
      String scopeResourceId,
      String resourceType,
      String resourceId,
      String subjectType,
      String subjectId) {
    AclSubject caller = callerResolver.currentCaller();
    ChainNode target = nodeOf(scopeResourceType, scopeResourceId, resourceType, resourceId);
    SubjectType parsedSubjectType = parseClientSubjectType(subjectType);
    aclService.clear(caller, target, parsedSubjectType, subjectId);
    publishAclChanged(parsedSubjectType, subjectId);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<AclEntryResponse> listEntries(
      String scopeResourceType, String scopeResourceId, String resourceType, String resourceId) {
    AclSubject caller = callerResolver.currentCaller();
    ChainNode target = nodeOf(scopeResourceType, scopeResourceId, resourceType, resourceId);

    aclService.requireAdmin(caller, target);
    List<ChainNode> chain = aclService.buildChain(target);
    List<IamAclEntry> entries = entryLookup.findEntriesByNodes(new HashSet<>(chain));
    List<AclEntryResponse> result = assembleEntries(chain, entries);
    log.info(
        "[acl] listEntries caller={}:{} target={} → {} entries",
        caller.subjectType(),
        caller.subjectId(),
        target,
        result.size());
    return result;
  }

  private List<AclEntryResponse> assembleEntries(List<ChainNode> chain, List<IamAclEntry> entries) {
    Map<ChainNode, AclEntrySource> sourceByNode = annotateSources(chain);
    Map<ChainNode, List<IamAclEntry>> entriesByNode = groupEntriesByNode(entries);
    Map<String, IamRole> roleById = loadRolesOf(entries);
    List<AclEntryResponse> result = new ArrayList<>();
    for (Map.Entry<ChainNode, AclEntrySource> nodeEntry : sourceByNode.entrySet()) {
      ChainNode node = nodeEntry.getKey();
      AclEntrySource source = nodeEntry.getValue();

      List<IamAclEntry> nodeEntries = new ArrayList<>(entriesByNode.getOrDefault(node, List.of()));
      nodeEntries.sort(
          java.util.Comparator.comparing((IamAclEntry e) -> e.getSubjectType().name())
              .thenComparing(IamAclEntry::getSubjectId));
      for (IamAclEntry entry : nodeEntries) {
        result.add(toEntryResponse(entry, node, source, roleById));
      }
    }
    return result;
  }

  private Map<ChainNode, AclEntrySource> annotateSources(List<ChainNode> chain) {
    Map<ChainNode, AclEntrySource> sourceByNode = new LinkedHashMap<>();
    for (int i = 0; i < chain.size(); i++) {
      ChainNode node = chain.get(i);
      if (i == 0) {
        sourceByNode.put(node, AclEntrySource.DIRECT);
      } else if (ChainNode.TYPE_ANCHOR_ID.equals(node.resourceId())) {
        sourceByNode.put(node, AclEntrySource.SCOPE);
      } else {
        sourceByNode.put(node, AclEntrySource.INHERITED);
      }
    }
    return sourceByNode;
  }

  private Map<ChainNode, List<IamAclEntry>> groupEntriesByNode(List<IamAclEntry> entries) {
    Map<ChainNode, List<IamAclEntry>> entriesByNode = new HashMap<>();
    for (IamAclEntry entry : entries) {
      ChainNode node =
          nodeOf(
              entry.getScopeResourceType(),
              entry.getScopeResourceId(),
              entry.getResourceType().name(),
              entry.getResourceId());
      entriesByNode.computeIfAbsent(node, k -> new ArrayList<>()).add(entry);
    }
    return entriesByNode;
  }

  private Map<String, IamRole> loadRolesOf(List<IamAclEntry> entries) {
    Set<String> roleIds = new HashSet<>();
    for (IamAclEntry entry : entries) {
      if (entry.getRoleId() != null) {
        roleIds.add(entry.getRoleId());
      }
    }
    Map<String, IamRole> roleById = new HashMap<>();
    if (!roleIds.isEmpty()) {
      for (IamRole role : roleRepository.findAllById(roleIds)) {
        roleById.put(role.getId(), role);
      }
    }
    return roleById;
  }

  private AclEntryResponse toEntryResponse(
      IamAclEntry entry, ChainNode node, AclEntrySource source, Map<String, IamRole> roleById) {
    IamRole role = entry.getRoleId() == null ? null : roleById.get(entry.getRoleId());
    return new AclEntryResponse(
        entry.getScopeResourceType(),
        entry.getScopeResourceId(),
        entry.getResourceType().name(),
        entry.getResourceId(),
        entry.getSubjectType().name(),
        entry.getSubjectId(),
        entry.getRoleId(),
        role == null ? null : role.getCode(),
        role == null ? null : role.getName(),
        entry.getIsDenied(),
        source,
        source == AclEntrySource.SCOPE ? node.scopeResourceId() : null);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public AclResolveResponse resolve(
      String resourceType, String resourceId, String subjectType, String subjectId) {
    AclSubject caller = callerResolver.currentCaller();
    ChainNode target = ChainNode.instance(resourceType, resourceId);
    boolean isSelf =
        subjectType.equals(caller.subjectType()) && subjectId.equals(caller.subjectId());
    if (!isSelf) {

      aclService.requireAdmin(caller, target);
    }
    AclSubject queried = toQueriedSubject(subjectType, subjectId);
    List<ChainNode> chain = aclService.buildChain(target);

    String ownerUserId = aclService.ownerUserIdOf(resourceType, resourceId);
    Set<String> permissions = aclResolver.resolve(queried, chain, ownerUserId);
    log.info(
        "[acl] resolve caller={}:{} queried {}:{} target={} → {} codes",
        caller.subjectType(),
        caller.subjectId(),
        subjectType,
        subjectId,
        target,
        permissions.size());
    return new AclResolveResponse(subjectType, subjectId, resourceType, resourceId, permissions);
  }

  @Override
  @Transactional("iamTransactionManager")
  public void batch(AclBatchRequest request) {
    AclSubject caller = callerResolver.currentCaller();

    for (AclBatchOperation op : request.operations()) {
      ChainNode target =
          nodeOf(op.scopeResourceType(), op.scopeResourceId(), op.resourceType(), op.resourceId());
      SubjectType subjectType = parseClientSubjectType(op.subjectType());
      switch (op.operation()) {
        case "grant" -> {
          if (op.roleId() == null) {
            throw new BadRequestException(
                SystemErrorCode.INVALID_ARGUMENT, "batch grant missing roleId");
          }
          aclService.grant(caller, target, subjectType, op.subjectId(), op.roleId());
        }
        case "deny" -> aclService.deny(caller, target, subjectType, op.subjectId());
        case "clear" -> aclService.clear(caller, target, subjectType, op.subjectId());
        default ->
            throw new BadRequestException(
                SystemErrorCode.INVALID_ARGUMENT, "batch invalid operation: " + op.operation());
      }
      publishAclChanged(subjectType, op.subjectId());
    }
    log.info(
        "[acl] batch caller={}:{} all {} operations succeeded",
        caller.subjectType(),
        caller.subjectId(),
        request.operations().size());
  }

  @Override
  @Transactional("iamTransactionManager")
  public RoleResponse createRole(RoleCreateRequest request) {
    AclSubject caller = callerResolver.currentCaller();
    IamRole role =
        aclService.createRole(
            caller,
            request.code(),
            request.name(),
            request.ownerTeamId(),
            toPermissionCodes(request.permissionCodes()),
            request.description(),
            Boolean.TRUE.equals(request.isSuper()));
    return toRoleResponse(role);
  }

  @Override
  @Transactional("iamTransactionManager")
  public void updateRolePermissions(String id, RoleUpdatePermissionsRequest request) {
    AclSubject caller = callerResolver.currentCaller();
    aclService.updateRolePerms(caller, id, toPermissionCodes(request.permissionCodes()));
  }

  @Override
  @Transactional("iamTransactionManager")
  public void deleteRole(String id) {
    AclSubject caller = callerResolver.currentCaller();

    aclService.requireRoleManage(caller, id);
    roleAdminService.deleteRole(id);
    log.info(
        "[acl] deleteRole caller={}:{} roleId={}", caller.subjectType(), caller.subjectId(), id);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<RoleResponse> listRoles() {
    List<IamRole> roles = roleRepository.findByTenantId(tenantContext.getCurrentTenantCode());

    Set<String> roleIds = new HashSet<>();
    for (IamRole role : roles) {
      roleIds.add(role.getId());
    }
    Map<String, Set<String>> permsByRole = new HashMap<>();
    if (!roleIds.isEmpty()) {
      for (IamRolePermission relation :
          rolePermissionRepository.findByRoleIdIn(tenantContext.getCurrentTenantCode(), roleIds)) {
        permsByRole
            .computeIfAbsent(relation.getId().getRoleId(), k -> new HashSet<>())
            .add(PermissionCode.fromString(relation.getId().getPermissionCode()).name());
      }
    }
    List<RoleResponse> result = new ArrayList<>();
    for (IamRole role : roles) {
      result.add(toRoleResponse(role, permsByRole.getOrDefault(role.getId(), Set.of())));
    }
    result.sort(java.util.Comparator.comparing(RoleResponse::id));
    return result;
  }

  private void publishAclChanged(SubjectType subjectType, String subjectId) {
    aclChangedPublisher.publishSubjectAffected(
        tenantContext.getCurrentTenantCode(), subjectType, subjectId);
  }

  private static Set<PermissionCode> toPermissionCodes(Set<String> codes) {
    if (codes == null || codes.isEmpty()) {
      return Set.of();
    }
    Set<PermissionCode> result = EnumSet.noneOf(PermissionCode.class);
    for (String code : codes) {
      result.add(parseClientPermissionCode(code));
    }
    return result;
  }

  private static PermissionCode parseClientPermissionCode(String code) {
    for (PermissionCode c : PermissionCode.values()) {
      if (c.name().equals(code)) {
        return c;
      }
    }
    throw new BadRequestException(
        SystemErrorCode.INVALID_ARGUMENT, "invalid permission code: " + code);
  }

  private static SubjectType parseClientSubjectType(String subjectType) {
    if (AclSubject.TYPE_USER.equals(subjectType)) {
      return SubjectType.USER;
    }
    if (SubjectType.TEAM.name().equals(subjectType)) {
      return SubjectType.TEAM;
    }
    if (AclSubject.TYPE_CLIENT.equals(subjectType)) {
      return SubjectType.CLIENT;
    }
    throw new BadRequestException(
        SystemErrorCode.INVALID_ARGUMENT, "invalid subjectType: " + subjectType);
  }

  private static ChainNode nodeOf(
      String scopeResourceType, String scopeResourceId, String resourceType, String resourceId) {
    return new ChainNode(scopeResourceType, scopeResourceId, resourceType, resourceId);
  }

  private AclSubject toQueriedSubject(String subjectType, String subjectId) {
    if (AclSubject.TYPE_USER.equals(subjectType)) {
      return AclSubject.user(subjectId, userTeamLookup.findTeamIdsOfUser(subjectId));
    }
    if (AclSubject.TYPE_CLIENT.equals(subjectType)) {
      return AclSubject.client(subjectId);
    }
    throw new BadRequestException(
        SystemErrorCode.INVALID_ARGUMENT,
        "resolve not supported for subjectType="
            + subjectType
            + " (single TEAM intersection semantics along the chain undefined)");
  }

  private Set<String> currentPermsOfRole(String tenantId, String roleId) {
    Set<String> perms = new HashSet<>();
    for (IamRolePermission relation : rolePermissionRepository.findByRoleId(tenantId, roleId)) {
      perms.add(PermissionCode.fromString(relation.getId().getPermissionCode()).name());
    }
    return perms;
  }

  private RoleResponse toRoleResponse(IamRole role) {
    return toRoleResponse(role, currentPermsOfRole(role.getTenantId(), role.getId()));
  }

  private RoleResponse toRoleResponse(IamRole role, Set<String> perms) {
    return new RoleResponse(
        role.getId(),
        role.getCode(),
        role.getName(),
        role.getOwnerTeamId(),
        role.getIsSuper(),
        role.getIsBuiltin(),
        role.getDescription(),
        perms);
  }
}
