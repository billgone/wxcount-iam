/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.acl.AclCacheService;
import com.wxcount.iam.core.acl.ResourceType;
import com.wxcount.iam.core.acl.SubjectType;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamOauth2ClientRepository;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.api.kb.KbOwnershipQueryApi;
import com.wxcount.iam.sdk.dto.iam.team.TeamResponse;
import com.wxcount.iam.sdk.dto.iam.team.TeamTreeNodeResponse;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.TeamErrorCode;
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

@SuppressWarnings({"PMD.TooManyMethods", "PMD.CouplingBetweenObjects"})
public class TeamTreeService {

  private final IamTeamRepository teamRepo;
  private final IamUserTeamRepository userTeamRepo;
  private final IamAclEntryRepository aclEntryRepo;
  private final IamUserRepository userRepo;
  private final IamPositionRepository positionRepo;
  private final IamRoleRepository roleRepo;
  private final IamOauth2ClientRepository oauth2ClientRepo;
  private final KbOwnershipQueryApi kbOwnershipQuery;
  private final AclCacheService aclCacheService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public TeamTreeService(
      IamTeamRepository teamRepo,
      IamUserTeamRepository userTeamRepo,
      IamAclEntryRepository aclEntryRepo,
      IamUserRepository userRepo,
      IamPositionRepository positionRepo,
      IamRoleRepository roleRepo,
      IamOauth2ClientRepository oauth2ClientRepo,
      KbOwnershipQueryApi kbOwnershipQuery,
      AclCacheService aclCacheService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.teamRepo = teamRepo;
    this.userTeamRepo = userTeamRepo;
    this.aclEntryRepo = aclEntryRepo;
    this.userRepo = userRepo;
    this.positionRepo = positionRepo;
    this.roleRepo = roleRepo;
    this.oauth2ClientRepo = oauth2ClientRepo;
    this.kbOwnershipQuery = kbOwnershipQuery;
    this.aclCacheService = aclCacheService;
    this.tenantContext = tenantContext;
  }

  public TeamResponse createNode(String code, String name, String parentId) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("team.create code={} name={} parentId={}", code, name, parentId);
    }
    String tenantId = tenantContext.getCurrentTenantCode();
    if (teamRepo.findByTenantIdAndCode(tenantId, code).isPresent()) {
      throw new ConflictException(TeamErrorCode.CODE_CONFLICT, new Object[] {code});
    }

    if (teamRepo.existsByParentIdAndName(tenantId, parentId, name)) {
      throw new ConflictException(TeamErrorCode.NAME_CONFLICT, new Object[] {name});
    }
    IamTeam node = new IamTeam();
    node.setTenantId(tenantId);
    node.setCode(code);
    node.setName(name);
    node.setIsBuiltin(Boolean.FALSE);
    IamTeam saved;
    try {
      if (parentId == null) {

        node.setParent(null);
        node.setPath(null);
        saved = teamRepo.saveAndFlush(node);
        saved.setPath(saved.getId());
        saved = teamRepo.saveAndFlush(saved);
      } else {

        IamTeam parent =
            teamRepo
                .findById(parentId)
                .filter(p -> tenantId.equals(p.getTenantId()))
                .orElseThrow(
                    () ->
                        new NotFoundException(
                            TeamErrorCode.NOT_FOUND, "parent node not found: " + parentId));
        String parentPath = parent.getPath();
        node.setParent(parent);
        node.setPath(null);
        saved = teamRepo.saveAndFlush(node);

        String newPath = parentPath == null ? saved.getId() : parentPath + "." + saved.getId();
        saved.setPath(newPath);

        saved.setParent(parent);
        saved = teamRepo.saveAndFlush(saved);
      }
    } catch (DataIntegrityViolationException e) {

      throw new ConflictException(
          TeamErrorCode.NAME_CONFLICT,
          "name already exists under the same parent team: " + name,
          e);
    }
    if (debug) {
      log.debug("team.created id={} code={} parentId={}", saved.getId(), code, parentId);
    }
    return toResponse(saved);
  }

  public TeamResponse updateNode(String id, String code, String name) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("team.update id={} newCode={} newName={}", id, code, name);
    }
    IamTeam node = findNodeOrThrow(id);
    if (Boolean.TRUE.equals(node.getIsBuiltin()) && !node.getCode().equals(code)) {
      throw new ForbiddenException(TeamErrorCode.IS_BUILTIN);
    }
    if (!node.getCode().equals(code)
        && teamRepo.findByTenantIdAndCode(node.getTenantId(), code).isPresent()) {
      throw new ConflictException(TeamErrorCode.CODE_CONFLICT, new Object[] {code});
    }

    String parentId = node.getParent() == null ? null : node.getParent().getId();
    if (!node.getName().equals(name)
        && teamRepo.existsByParentIdAndName(node.getTenantId(), parentId, name)) {
      throw new ConflictException(TeamErrorCode.NAME_CONFLICT, new Object[] {name});
    }
    node.setCode(code);
    node.setName(name);
    final IamTeam saved;
    try {
      saved = teamRepo.save(node);
    } catch (DataIntegrityViolationException e) {

      throw new ConflictException(
          TeamErrorCode.NAME_CONFLICT,
          "name already exists under the same parent team: " + name,
          e);
    }
    return toResponse(saved);
  }

  public void moveNode(String nodeId, String targetParentId) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("team.move id={} targetParentId={}", nodeId, targetParentId);
    }
    IamTeam self = findNodeOrThrow(nodeId);

    if (Boolean.TRUE.equals(self.getIsBuiltin())) {
      throw new ForbiddenException(TeamErrorCode.IS_BUILTIN);
    }

    IamTeam target = findNodeOrThrow(targetParentId);
    if (target.getId().equals(self.getId())) {
      throw new BadRequestException(TeamErrorCode.CYCLE);
    }

    if (isDescendant(target.getPath(), self.getPath())) {
      throw new BadRequestException(TeamErrorCode.CYCLE);
    }
    String oldPrefix = self.getPath();

    String newPrefix = target.getPath() + "." + self.getId();
    teamRepo.moveSubtree(self.getTenantId(), oldPrefix, newPrefix);
    self.setParent(target);
    self.setPath(newPrefix);
    teamRepo.saveAndFlush(self);
    if (debug) {
      log.debug("team.moved id={} oldPath={} newPath={}", nodeId, oldPrefix, newPrefix);
    }

    List<String> subtreeIds = new ArrayList<>();
    for (TeamResponse descendant : getDescendants(nodeId)) {
      subtreeIds.add(descendant.id());
    }
    aclCacheService.invalidateOnTeamTreeChange(subtreeIds);
  }

  public void deleteNode(String nodeId) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("team.delete id={}", nodeId);
    }
    IamTeam node = findNodeOrThrow(nodeId);
    if (Boolean.TRUE.equals(node.getIsBuiltin())) {
      throw new ForbiddenException(TeamErrorCode.IS_BUILTIN);
    }
    if (!teamRepo.findChildren(node.getTenantId(), nodeId).isEmpty()) {
      throw new ConflictException(TeamErrorCode.HAS_CHILDREN);
    }

    assertNoOwnedResources(nodeId);

    List<ChainNode> affectedNodes = new ArrayList<>();
    Set<String> affectedUsers = new HashSet<>();
    collectDeleteImpact(nodeId, affectedNodes, affectedUsers);

    Set<String> memberUserIds = new HashSet<>();
    for (IamUserTeam member : userTeamRepo.findByTenantIdAndTeamId(node.getTenantId(), nodeId)) {
      memberUserIds.add(member.getUser().getId());
    }

    OffsetDateTime now = OffsetDateTime.now();
    node.setDeletedAt(now);
    teamRepo.save(node);
    userTeamRepo.softDeleteByTeamId(node.getTenantId(), nodeId, now);

    int asResource =
        aclEntryRepo.softDeleteByResource(node.getTenantId(), ResourceType.IAM_TEAM, nodeId, now);
    int asSubject =
        aclEntryRepo.softDeleteBySubject(node.getTenantId(), SubjectType.TEAM, nodeId, now);
    int asScope =
        aclEntryRepo.softDeleteByScope(
            node.getTenantId(), ResourceType.IAM_TEAM.name(), nodeId, now);
    log.info(
        "team.deleted id={} cascadedAcl asResource={} asSubject={} asScope={}",
        nodeId,
        asResource,
        asSubject,
        asScope);

    aclCacheService.invalidateTeamAncestors(nodeId);
    aclCacheService.invalidateTeamMembers(nodeId);
    for (String memberUserId : memberUserIds) {
      aclCacheService.invalidateUserTeams(memberUserId);
    }
    aclCacheService.invalidateOnDelete(affectedNodes, affectedUsers);
  }

  private void collectDeleteImpact(
      String teamId, List<ChainNode> affectedNodes, Set<String> affectedUsers) {
    String tenantId = tenantContext.getCurrentTenantCode();
    List<IamAclEntry> triple = new ArrayList<>();
    triple.addAll(
        aclEntryRepo.findByTenantIdAndResourceTypeAndResourceId(
            tenantId, ResourceType.IAM_TEAM, teamId));
    triple.addAll(
        aclEntryRepo.findByTenantIdAndSubjectTypeAndSubjectId(tenantId, SubjectType.TEAM, teamId));
    triple.addAll(
        aclEntryRepo.findByTenantIdAndScopeResourceTypeAndScopeResourceId(
            tenantId, ResourceType.IAM_TEAM.name(), teamId));
    for (IamAclEntry entry : triple) {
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

  private void assertNoOwnedResources(String teamId) {
    String tenantId = tenantContext.getCurrentTenantCode();
    if (userRepo.existsByOwnerTeamId(tenantId, teamId)
        || positionRepo.existsByTenantIdAndOwnerTeamId(tenantId, teamId)
        || roleRepo.existsByOwnerTeamId(tenantId, teamId)
        || oauth2ClientRepo.existsByOwnerTeamId(tenantId, teamId)) {
      throw new ConflictException(TeamErrorCode.HAS_OWNED_RESOURCES, new Object[] {teamId});
    }

    if (kbOwnershipQuery.hasOwnedCategory(teamId)) {
      throw new ConflictException(TeamErrorCode.HAS_OWNED_RESOURCES, new Object[] {teamId});
    }
  }

  public TeamResponse getNode(String id) {
    return toResponse(findNodeOrThrow(id));
  }

  public List<TeamResponse> getRoots() {
    return teamRepo.findRoots(tenantContext.getCurrentTenantCode()).stream()
        .map(TeamTreeService::toResponse)
        .toList();
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  public List<TeamTreeNodeResponse> getTree() {
    List<IamTeam> allTeams = teamRepo.findAllActive(tenantContext.getCurrentTenantCode());

    Map<String, List<IamTeam>> byParent = new HashMap<>();
    for (IamTeam t : allTeams) {
      String parentId = t.getParent() == null ? null : t.getParent().getId();
      byParent.computeIfAbsent(parentId, k -> new ArrayList<>()).add(t);
    }

    List<TeamTreeNodeResponse> roots = new ArrayList<>();
    for (IamTeam root : byParent.getOrDefault(null, List.of())) {
      roots.add(buildTree(root, byParent));
    }
    return roots;
  }

  private TeamTreeNodeResponse buildTree(IamTeam node, Map<String, List<IamTeam>> byParent) {
    List<TeamTreeNodeResponse> children = new ArrayList<>();
    List<IamTeam> childList = byParent.getOrDefault(node.getId(), List.of());
    for (IamTeam child : childList) {
      children.add(buildTree(child, byParent));
    }
    return new TeamTreeNodeResponse(
        node.getId(),
        node.getCode(),
        node.getName(),
        node.getParent() == null ? null : node.getParent().getId(),
        node.getPath(),
        node.getIsBuiltin(),
        children);
  }

  public List<TeamResponse> getChildren(String parentId) {

    IamTeam parent = findNodeOrThrow(parentId);
    return teamRepo.findChildren(parent.getTenantId(), parentId).stream()
        .map(TeamTreeService::toResponse)
        .toList();
  }

  public List<TeamResponse> getDescendants(String rootId) {
    IamTeam root = findNodeOrThrow(rootId);
    if (root.getPath() == null) {

      return List.of();
    }
    return teamRepo.findDescendantsByPath(root.getTenantId(), root.getPath()).stream()
        .map(TeamTreeService::toResponse)
        .toList();
  }

  private IamTeam findNodeOrThrow(String id) {
    return teamRepo
        .findById(id)
        .filter(n -> tenantContext.getCurrentTenantCode().equals(n.getTenantId()))
        .orElseThrow(() -> new NotFoundException(TeamErrorCode.NOT_FOUND, "node not found: " + id));
  }

  private static TeamResponse toResponse(IamTeam t) {
    return new TeamResponse(
        t.getId(),
        t.getCode(),
        t.getName(),
        t.getParent() == null ? null : t.getParent().getId(),
        t.getPath(),
        t.getIsBuiltin());
  }

  private static boolean isDescendant(String candidatePath, String ancestorPath) {
    if (candidatePath == null || ancestorPath == null) {
      return false;
    }
    return candidatePath.equals(ancestorPath) || candidatePath.startsWith(ancestorPath + ".");
  }
}
