/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.common.misc.NanoIdGenerator;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamRole;
import com.wxcount.iam.core.entity.IamRolePermission;
import com.wxcount.iam.core.entity.IamRolePermissionId;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamRolePermissionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.iam.AclChainBuilderApi;
import com.wxcount.iam.sdk.api.iam.AclResolver;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import com.wxcount.iam.sdk.error.kb.AclErrorCode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@Slf4j

@SuppressWarnings({
  "PMD.CouplingBetweenObjects",
  "PMD.GodClass",
  "PMD.TooManyMethods",
  "PMD.UseConcurrentHashMap",
  "PMD.ExcessiveParameterList"
})
public class AclService {

  private final IamAclEntryRepository aclEntryRepository;
  private final IamRoleRepository roleRepository;
  private final IamRolePermissionRepository rolePermissionRepository;
  private final IamUserRepository userRepository;
  private final IamTeamRepository teamRepository;
  private final IamOauth2ClientRepository oauth2ClientRepository;
  private final IamUserTeamRepository userTeamRepository;
  private final AclResolver aclResolver;
  private final AclEntryLookup entryLookup;
  private final AclCacheService cacheService;
  private final IamTeamChainApi teamChainApi;
  private final Map<String, AclChainBuilderApi> chainBuilders;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public AclService(
      IamAclEntryRepository aclEntryRepository,
      IamRoleRepository roleRepository,
      IamRolePermissionRepository rolePermissionRepository,
      IamUserRepository userRepository,
      IamTeamRepository teamRepository,
      IamOauth2ClientRepository oauth2ClientRepository,
      IamUserTeamRepository userTeamRepository,
      AclResolver aclResolver,
      AclEntryLookup entryLookup,
      AclCacheService cacheService,
      IamTeamChainApi teamChainApi,
      List<AclChainBuilderApi> chainBuilderList,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.aclEntryRepository = aclEntryRepository;
    this.roleRepository = roleRepository;
    this.rolePermissionRepository = rolePermissionRepository;
    this.userRepository = userRepository;
    this.teamRepository = teamRepository;
    this.oauth2ClientRepository = oauth2ClientRepository;
    this.userTeamRepository = userTeamRepository;
    this.aclResolver = aclResolver;
    this.entryLookup = entryLookup;
    this.cacheService = cacheService;
    this.teamChainApi = teamChainApi;
    this.tenantContext = tenantContext;

    Map<String, AclChainBuilderApi> index = new HashMap<>();
    for (AclChainBuilderApi builder : chainBuilderList) {
      for (String type : builder.supports()) {
        index.put(type, builder);
      }
    }
    this.chainBuilders = index;
  }

  public void grant(
      AclSubject caller,
      ChainNode target,
      SubjectType subjectType,
      String subjectId,
      String roleId) {
    requireEditAdmin(caller, target, "grant");
    requireSubjectExists(subjectType, subjectId);
    IamRole role = requireValidRole(target, roleId);
    if (Boolean.TRUE.equals(role.getIsSuper())) {
      requireSuperToGrantSuper(caller, target);
    }
    aclEntryRepository.upsert(
        NanoIdGenerator.next(),
        tenantContext.getCurrentTenantCode(),
        target.scopeResourceType(),
        target.scopeResourceId(),
        target.resourceType(),
        target.resourceId(),
        subjectType.name(),
        subjectId,
        roleId,
        false);
    invalidateAfterEdit(target, subjectType, subjectId);
    log.info(
        "[acl] grant caller={}:{} target={} subject={}:{} roleId={}（is_super={}）",
        caller.subjectType(),
        caller.subjectId(),
        target,
        subjectType,
        subjectId,
        roleId,
        role.getIsSuper());
  }

  public void grantSystemInternal(
      ChainNode target, SubjectType subjectType, String subjectId, String roleCode) {
    requireSubjectExists(subjectType, subjectId);
    IamRole role =
        roleRepository
            .findByTenantIdAndCode(tenantContext.getCurrentTenantCode(), roleCode)
            .orElseThrow(
                () ->
                    new BusinessException(
                        AclErrorCode.ACL_ROLE_INVALID,
                        new Object[] {"Role not found: " + roleCode}));

    if (Boolean.TRUE.equals(role.getIsSuper())) {
      log.info(
          "[acl] grantSystemInternal denied granting is_super role (code enforced) target={} subject={}:{} roleCode={}",
          target,
          subjectType,
          subjectId,
          roleCode);
      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "grantSystemInternal forbidden to grant is_super role (internal bootstrap channel only grants business roles): "
              + roleCode);
    }
    requireValidRole(target, role.getId());
    aclEntryRepository.upsert(
        NanoIdGenerator.next(),
        tenantContext.getCurrentTenantCode(),
        target.scopeResourceType(),
        target.scopeResourceId(),
        target.resourceType(),
        target.resourceId(),
        subjectType.name(),
        subjectId,
        role.getId(),
        false);
    invalidateAfterEdit(target, subjectType, subjectId);
    log.info(
        "[acl] grantSystemInternal (bootstrap system channel, skipping admin check) target={} subject={}:{} roleCode={}"
            + " (roleId={})",
        target,
        subjectType,
        subjectId,
        roleCode,
        role.getId());
  }

  public void deny(AclSubject caller, ChainNode target, SubjectType subjectType, String subjectId) {
    requireEditAdmin(caller, target, "deny");
    requireSubjectExists(subjectType, subjectId);
    if (subjectType == SubjectType.USER) {
      requireNotDenySuperHolder(subjectId);
    }
    aclEntryRepository.upsert(
        NanoIdGenerator.next(),
        tenantContext.getCurrentTenantCode(),
        target.scopeResourceType(),
        target.scopeResourceId(),
        target.resourceType(),
        target.resourceId(),
        subjectType.name(),
        subjectId,
        null,
        true);
    invalidateAfterEdit(target, subjectType, subjectId);
    log.info(
        "[acl] deny caller={}:{} target={} subject={}:{}",
        caller.subjectType(),
        caller.subjectId(),
        target,
        subjectType,
        subjectId);
  }

  public void clear(
      AclSubject caller, ChainNode target, SubjectType subjectType, String subjectId) {
    requireEditAdmin(caller, target, "clear");
    int affected =
        aclEntryRepository.softDeleteByKey(
            tenantContext.getCurrentTenantCode(),
            target.scopeResourceType(),
            target.scopeResourceId(),
            ResourceType.fromString(target.resourceType()),
            target.resourceId(),
            subjectType,
            subjectId,
            OffsetDateTime.now());
    invalidateAfterEdit(target, subjectType, subjectId);
    log.info(
        "[acl] clear caller={}:{} target={} subject={}:{} affected={}",
        caller.subjectType(),
        caller.subjectId(),
        target,
        subjectType,
        subjectId,
        affected);
  }

  public IamRole createRole(
      AclSubject caller,
      String code,
      String name,
      String ownerTeamId,
      Set<PermissionCode> perms,
      String description,
      boolean isSuperRequested) {

    requireRoleManageScope(caller, ownerTeamId, code);

    if (roleRepository.existsByTenantIdAndCodeAndOwnerTeamId(
        tenantContext.getCurrentTenantCode(), code, ownerTeamId)) {
      throw new ConflictException(AclErrorCode.ACL_ROLE_CODE_CONFLICT, new Object[] {code});
    }

    if (roleRepository.existsByTenantIdAndNameAndOwnerTeamId(
        tenantContext.getCurrentTenantCode(), name, ownerTeamId)) {
      throw new ConflictException(AclErrorCode.ACL_ROLE_NAME_CONFLICT, new Object[] {name});
    }
    IamRole role = new IamRole();
    role.setTenantId(tenantContext.getCurrentTenantCode());
    role.setCode(code);
    role.setName(name);
    role.setOwnerTeamId(ownerTeamId);

    role.setIsSuper(Boolean.FALSE);
    role.setIsBuiltin(Boolean.FALSE);
    role.setDescription(description);
    final IamRole saved;
    try {
      saved = roleRepository.save(role);
    } catch (DataIntegrityViolationException e) {

      throw new ConflictException(
          AclErrorCode.ACL_ROLE_CODE_CONFLICT, "Role code already exists: " + code, e);
    }
    saveRolePerms(saved.getId(), perms);
    log.info(
        "[acl] createRole caller={}:{} code={} ownerTeamId={} perms={} isSuperRequested={} (forced false) → id={}",
        caller.subjectType(),
        caller.subjectId(),
        code,
        ownerTeamId,
        perms == null ? 0 : perms.size(),
        isSuperRequested,
        saved.getId());
    return saved;
  }

  public void updateRolePerms(AclSubject caller, String roleId, Set<PermissionCode> perms) {
    IamRole role =
        roleRepository
            .findById(roleId)
            .filter(r -> tenantContext.getCurrentTenantCode().equals(r.getTenantId()))
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.ROLE_NOT_FOUND, "Role not found: " + roleId));
    requireRoleManageScope(caller, role.getOwnerTeamId(), role.getCode());
    rolePermissionRepository.deleteByRoleId(role.getTenantId(), roleId);
    saveRolePerms(roleId, perms);

    cacheService.invalidateRolePerms(roleId);
    Set<String> affectedUsers =
        collectSubjectUsers(aclEntryRepository.findByTenantIdAndRoleId(role.getTenantId(), roleId));
    for (String userId : affectedUsers) {
      cacheService.invalidateAllowedCategories(userId);
    }
    log.info(
        "[acl] updateRolePerms caller={}:{} roleId={} perms={} affectedUsers={}",
        caller.subjectType(),
        caller.subjectId(),
        roleId,
        perms == null ? 0 : perms.size(),
        affectedUsers.size());
  }

  public void requireAdmin(AclSubject caller, ChainNode target) {
    requireEditAdmin(caller, target, "query");
  }

  public List<ChainNode> buildChain(ChainNode target) {
    return buildTargetChain(target);
  }

  public String ownerUserIdOf(String resourceType, String resourceId) {
    ChainNode target = ChainNode.instance(resourceType, resourceId);
    return ownerUserIdOfTarget(target);
  }

  public String getRootTeamId() {
    return teamChainApi.getRootTeamId();
  }

  private void requireEditAdmin(AclSubject caller, ChainNode target, String operation) {
    ResourceType type = ResourceType.fromString(target.resourceType());
    List<ChainNode> chain = buildTargetChain(target);
    Set<String> resolved = aclResolver.resolve(caller, chain, ownerUserIdOfTarget(target));
    Set<PermissionCode> adminCodes = adminCodesOf(type);
    for (PermissionCode adminCode : adminCodes) {
      if (resolved.contains(adminCode.name())) {
        log.debug(
            "[acl] {} admin check passed caller={}:{} target={} matched {}",
            operation,
            caller.subjectType(),
            caller.subjectId(),
            target,
            adminCode);
        return;
      }
    }
    log.info(
        "[acl] {} admin check denied caller={}:{} target={} (no {})",
        operation,
        caller.subjectType(),
        caller.subjectId(),
        target,
        adminCodes);
    throw new ForbiddenException(AclErrorCode.ACL_FORBIDDEN);
  }

  private String ownerUserIdOfTarget(ChainNode target) {
    if (ChainNode.TYPE_ANCHOR_ID.equals(target.resourceId())) {
      return null;
    }
    AclChainBuilderApi builder = chainBuilders.get(target.resourceType());
    if (builder == null) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "No ACL chain builder (missing from assembly) resourceType=" + target.resourceType());
    }
    return builder.ownerUserIdOf(target.resourceType(), target.resourceId());
  }

  private List<ChainNode> buildTargetChain(ChainNode target) {
    String type = target.resourceType();
    if (ChainNode.TYPE_ANCHOR_ID.equals(target.resourceId())) {

      List<String> ancestorIds = teamChainApi.getAncestorTeamIds(target.scopeResourceId());
      if (ancestorIds.isEmpty()) {

        throw new NotFoundException(
            TeamErrorCode.NOT_FOUND, "Scope team not found: " + target.scopeResourceId());
      }
      List<ChainNode> chain = new ArrayList<>();
      for (String teamId : ancestorIds) {
        chain.add(ChainNode.scoped(teamId, type));
      }
      chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
      return chain;
    }

    AclChainBuilderApi builder = chainBuilders.get(type);
    if (builder == null) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "no ACL chain builder (missing wiring) resourceType=" + type);
    }
    return builder.buildChain(type, target.resourceId());
  }

  private Set<PermissionCode> adminCodesOf(ResourceType type) {
    return switch (type) {
      case KB_CATEGORY -> Set.of(PermissionCode.KB_CATEGORY_ADMIN);
      case IAM_USER -> Set.of(PermissionCode.IAM_USER_MANAGE);
      case IAM_TEAM -> Set.of(PermissionCode.IAM_TEAM_MANAGE);
      case IAM_POSITION -> Set.of(PermissionCode.IAM_POSITION_MANAGE);
      case IAM_ROLE -> Set.of(PermissionCode.IAM_ROLE_MANAGE);
      case OAUTH2_CLIENT -> Set.of(PermissionCode.OAUTH2_CLIENT_MANAGE);
      case SYS_CONFIG ->
          Set.of(
              PermissionCode.SYS_CONFIG_LLM_MANAGE,
              PermissionCode.SYS_CONFIG_SSO_MANAGE,
              PermissionCode.SYS_CONFIG_TOGGLE_MANAGE);
    };
  }

  private void requireSubjectExists(SubjectType subjectType, String subjectId) {
    String tenantId = tenantContext.getCurrentTenantCode();
    boolean exists =
        switch (subjectType) {
          case USER ->
              userRepository
                  .findById(subjectId)
                  .filter(u -> tenantId.equals(u.getTenantId()))
                  .isPresent();
          case TEAM ->
              teamRepository
                  .findById(subjectId)
                  .filter(t -> tenantId.equals(t.getTenantId()))
                  .isPresent();
          case CLIENT ->
              oauth2ClientRepository
                  .findById(subjectId)
                  .filter(c -> tenantId.equals(c.getTenantId()))
                  .isPresent();
        };
    if (!exists) {
      log.info("[acl] subject not found subject={}:{}", subjectType, subjectId);
      throw new BusinessException(
          AclErrorCode.ACL_SUBJECT_NOT_FOUND, new Object[] {subjectType + ":" + subjectId});
    }
  }

  private IamRole requireValidRole(ChainNode target, String roleId) {

    String tenantId = tenantContext.getCurrentTenantCode();
    IamRole role =
        roleRepository
            .findById(roleId)
            .filter(r -> tenantId.equals(r.getTenantId()))
            .orElseThrow(
                () ->
                    new BusinessException(
                        AclErrorCode.ACL_ROLE_INVALID, new Object[] {"Role not found: " + roleId}));
    if (Boolean.TRUE.equals(role.getIsSuper())) {
      return role;
    }
    List<IamRolePermission> relations =
        rolePermissionRepository.findByRoleId(role.getTenantId(), roleId);
    if (relations.isEmpty()) {
      log.info("[acl] role permission set empty roleId={}", roleId);
      throw new BusinessException(
          AclErrorCode.ACL_ROLE_INVALID, new Object[] {"Role permission set is empty: " + roleId});
    }
    ResourceType matchType = ResourceType.fromString(target.resourceType());
    for (IamRolePermission relation : relations) {
      PermissionCode code = PermissionCode.fromString(relation.getId().getPermissionCode());
      if (code.getResourceType() == matchType) {
        return role;
      }
    }
    log.info("[acl] role type mismatch roleId={} matchType={}", roleId, matchType);
    throw new BusinessException(
        AclErrorCode.ACL_ROLE_INVALID,
        new Object[] {"Role does not contain matching " + matchType + " code: " + roleId});
  }

  public void requireSuperCaller(AclSubject caller) {
    List<ChainNode> chain =
        List.of(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
    if (resolveHitsSuper(caller, chain)) {
      log.debug(
          "[acl] super caller check passed caller={}:{}", caller.subjectType(), caller.subjectId());
      return;
    }
    log.info(
        "[acl] super caller check rejected (not is_super) caller={}:{}",
        caller.subjectType(),
        caller.subjectId());
    throw new ForbiddenException(AclErrorCode.ACL_FORBIDDEN);
  }

  private void requireSuperToGrantSuper(AclSubject caller, ChainNode target) {
    List<ChainNode> chain = buildTargetChain(target);
    if (resolveHitsSuper(caller, chain)) {
      log.debug(
          "[acl] granting is_super role: caller hits is_super caller={}:{}",
          caller.subjectType(),
          caller.subjectId());
      return;
    }
    log.info(
        "[acl] granting is_super role rejected (not full permissions) caller={}:{} target={}",
        caller.subjectType(),
        caller.subjectId(),
        target);
    throw new ForbiddenException(AclErrorCode.ACL_FORBIDDEN);
  }

  private boolean resolveHitsSuper(AclSubject caller, List<ChainNode> chain) {
    if (chain.isEmpty()) {
      return false;
    }
    List<IamAclEntry> entries = entryLookup.findEntriesByNodes(new HashSet<>(chain));
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : entries) {
      if (Boolean.TRUE.equals(entry.getIsDenied()) || entry.getRoleId() == null) {
        continue;
      }
      if (matchesCaller(entry, caller)) {
        grantRoleIds.add(entry.getRoleId());
      }
    }

    return !grantRoleIds.isEmpty() && !entryLookup.findSuperRoleIds(grantRoleIds).isEmpty();
  }

  private boolean matchesCaller(IamAclEntry entry, AclSubject caller) {
    SubjectType entrySubjectType = entry.getSubjectType();
    boolean isSelf =
        entrySubjectType.name().equals(caller.subjectType())
            && entry.getSubjectId().equals(caller.subjectId());

    return isSelf
        || AclSubject.TYPE_USER.equals(caller.subjectType())
            && entrySubjectType == SubjectType.TEAM
            && caller.teamIds().contains(entry.getSubjectId());
  }

  private void requireNotDenySuperHolder(String subjectUserId) {
    String tenantId = tenantContext.getCurrentTenantCode();
    List<IamAclEntry> entries =
        aclEntryRepository.findByTenantIdAndSubjectTypeAndSubjectId(
            tenantId, SubjectType.USER, subjectUserId);
    Set<String> grantRoleIds = new HashSet<>();
    for (IamAclEntry entry : entries) {
      if (!Boolean.TRUE.equals(entry.getIsDenied()) && entry.getRoleId() != null) {
        grantRoleIds.add(entry.getRoleId());
      }
    }
    if (grantRoleIds.isEmpty()) {
      return;
    }
    Set<String> superRoleIds = roleRepository.findSuperRoleIds(tenantId, grantRoleIds);
    if (!superRoleIds.isEmpty()) {
      log.info("[acl] deny guard: forbidden to deny USER subjectUserId={}", subjectUserId);
      throw new ForbiddenException(AclErrorCode.ACL_FORBIDDEN);
    }
  }

  public void requireRoleManage(AclSubject caller, String roleId) {

    IamRole role =
        roleRepository
            .findById(roleId)
            .filter(r -> tenantContext.getCurrentTenantCode().equals(r.getTenantId()))
            .orElseThrow(
                () ->
                    new NotFoundException(
                        IamErrorCode.ROLE_NOT_FOUND, "Role not found: " + roleId));
    requireRoleManageScope(caller, role.getOwnerTeamId(), role.getCode());
  }

  private void requireRoleManageScope(AclSubject caller, String ownerTeamId, String code) {
    List<String> ancestorIds = teamChainApi.getAncestorTeamIds(ownerTeamId);
    if (ancestorIds.isEmpty()) {

      throw new NotFoundException(TeamErrorCode.NOT_FOUND, "Owner team not found: " + ownerTeamId);
    }
    List<ChainNode> chain = new ArrayList<>();
    for (String teamId : ancestorIds) {
      chain.add(ChainNode.scoped(teamId, ResourceType.IAM_ROLE.name()));
    }
    chain.add(ChainNode.instance(ResourceType.IAM_TEAM.name(), teamChainApi.getRootTeamId()));
    Set<String> resolved = aclResolver.resolve(caller, chain, null);
    if (resolved.contains(PermissionCode.IAM_ROLE_MANAGE.name())) {
      return;
    }
    log.info(
        "[acl] createRole/updatePerms ownership check rejected caller={}:{} ownerTeamId={} code={} (no IAM_ROLE_MANAGE scope)",
        caller.subjectType(),
        caller.subjectId(),
        ownerTeamId,
        code);
    throw new ForbiddenException(AclErrorCode.ACL_FORBIDDEN);
  }

  private void invalidateAfterEdit(ChainNode target, SubjectType subjectType, String subjectId) {
    cacheService.invalidateNodeEntries(target);
    if (subjectType == SubjectType.USER) {
      cacheService.invalidateAllowedCategories(subjectId);
    } else if (subjectType == SubjectType.TEAM) {
      List<IamUserTeam> members =
          userTeamRepository.findByTenantIdAndTeamId(
              tenantContext.getCurrentTenantCode(), subjectId);
      for (IamUserTeam member : members) {
        cacheService.invalidateAllowedCategories(member.getUser().getId());
      }
    }

  }

  private Set<String> collectSubjectUsers(List<IamAclEntry> entries) {
    Set<String> affectedUsers = new HashSet<>();
    for (IamAclEntry entry : entries) {
      if (entry.getSubjectType() == SubjectType.USER) {
        affectedUsers.add(entry.getSubjectId());
      } else if (entry.getSubjectType() == SubjectType.TEAM) {
        List<IamUserTeam> members =
            userTeamRepository.findByTenantIdAndTeamId(
                tenantContext.getCurrentTenantCode(), entry.getSubjectId());
        for (IamUserTeam member : members) {
          affectedUsers.add(member.getUser().getId());
        }
      }

    }
    return affectedUsers;
  }

  private void saveRolePerms(String roleId, Set<PermissionCode> perms) {
    if (perms == null || perms.isEmpty()) {
      return;
    }
    String tenantId = tenantContext.getCurrentTenantCode();
    List<IamRolePermission> relations = new ArrayList<>(perms.size());
    for (PermissionCode code : perms) {
      IamRolePermission relation = new IamRolePermission();
      relation.setId(new IamRolePermissionId(roleId, code.name()));
      relation.setTenantId(tenantId);
      relations.add(relation);
    }
    rolePermissionRepository.saveAll(relations);
  }
}
