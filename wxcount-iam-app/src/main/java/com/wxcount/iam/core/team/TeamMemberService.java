/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.team;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.acl.AclCacheService;
import com.wxcount.iam.core.entity.IamPosition;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import com.wxcount.iam.sdk.dto.iam.team.MemberResponse;
import com.wxcount.iam.sdk.error.TeamErrorCode;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TeamMemberService {

  private final IamUserRepository userRepo;
  private final IamTeamRepository teamRepo;
  private final IamPositionRepository positionRepo;
  private final IamUserTeamRepository userTeamRepo;
  private final AclCacheService aclCacheService;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public TeamMemberService(
      IamUserRepository userRepo,
      IamTeamRepository teamRepo,
      IamPositionRepository positionRepo,
      IamUserTeamRepository userTeamRepo,
      AclCacheService aclCacheService,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.userRepo = userRepo;
    this.teamRepo = teamRepo;
    this.positionRepo = positionRepo;
    this.userTeamRepo = userTeamRepo;
    this.aclCacheService = aclCacheService;
    this.tenantContext = tenantContext;
  }

  public MemberResponse bindMember(
      String userId, String teamId, String positionId, boolean isPrimary) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug(
          "member.bind userId={} teamId={} positionId={} isPrimary={}",
          userId,
          teamId,
          positionId,
          isPrimary);
    }

    String tenantId = tenantContext.getCurrentTenantCode();
    IamUser user =
        userRepo
            .findById(userId)
            .filter(u -> tenantId.equals(u.getTenantId()))
            .orElseThrow(
                () -> new NotFoundException(TeamErrorCode.NOT_FOUND, "User not found: " + userId));
    IamTeam team =
        teamRepo
            .findById(teamId)
            .filter(t -> tenantId.equals(t.getTenantId()))
            .orElseThrow(
                () -> new NotFoundException(TeamErrorCode.NOT_FOUND, "Team not found: " + teamId));
    IamPosition position = null;
    if (positionId != null) {
      position =
          positionRepo
              .findById(positionId)
              .filter(p -> tenantId.equals(p.getTenantId()))
              .orElseThrow(
                  () ->
                      new NotFoundException(
                          TeamErrorCode.NOT_FOUND, "Position not found: " + positionId));
    }
    if (userTeamRepo
        .findByTenantIdAndUserIdAndTeamId(user.getTenantId(), userId, teamId)
        .isPresent()) {
      throw new ConflictException(TeamErrorCode.MEMBER_ALREADY_BOUND);
    }
    if (isPrimary
        && !userTeamRepo
            .findByTenantIdAndUserIdAndIsPrimary(user.getTenantId(), userId, true)
            .isEmpty()) {
      throw new ConflictException(
          TeamErrorCode.PRIMARY_TEAM_CONFLICT,
          "User already has a primary team (partial unique fallback)");
    }
    IamUserTeam ut = new IamUserTeam();
    ut.setTenantId(tenantContext.getCurrentTenantCode());
    ut.setUser(user);
    ut.setTeam(team);
    ut.setPosition(position);
    ut.setIsPrimary(isPrimary);
    ut.setJoinedAt(OffsetDateTime.now());
    if (debug) {
      log.debug("member.bound userId={} teamId={}", userId, teamId);
    }
    MemberResponse saved = toMemberResponse(userTeamRepo.save(ut));

    aclCacheService.invalidateOnTeamMembershipChange(userId, teamId);
    return saved;
  }

  public void unbindMember(String userId, String teamId) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("member.unbind userId={} teamId={}", userId, teamId);
    }
    IamUserTeam ut =
        userTeamRepo
            .findByTenantIdAndUserIdAndTeamId(tenantContext.getCurrentTenantCode(), userId, teamId)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        TeamErrorCode.MEMBER_NOT_FOUND, "Member binding not found"));
    ut.setDeletedAt(OffsetDateTime.now());
    userTeamRepo.save(ut);
    if (debug) {
      log.debug("member.unbound userId={} teamId={}", userId, teamId);
    }

    aclCacheService.invalidateOnTeamMembershipChange(userId, teamId);
  }

  public void setPrimary(String userId, String teamId) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("member.setPrimary userId={} teamId={}", userId, teamId);
    }
    IamUserTeam current =
        userTeamRepo
            .findByTenantIdAndUserIdAndTeamId(tenantContext.getCurrentTenantCode(), userId, teamId)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        TeamErrorCode.MEMBER_NOT_FOUND, "Member binding not found"));

    userTeamRepo.findByTenantIdAndUserIdAndIsPrimary(current.getTenantId(), userId, true).stream()
        .filter(old -> !old.getTeam().getId().equals(teamId))
        .forEach(
            old -> {
              old.setIsPrimary(false);
              userTeamRepo.saveAndFlush(old);
            });
    current.setIsPrimary(true);
    userTeamRepo.save(current);

    IamUser user = current.getUser();
    user.setOwnerTeamId(teamId);
    userRepo.save(user);
    log.info(
        "member.setPrimary userId={} teamId={} → owner_team_id synced={}", userId, teamId, teamId);

    aclCacheService.invalidateOnTeamMembershipChange(userId, teamId);
  }

  public List<MemberResponse> findByTeamSubtree(String teamId) {

    IamTeam root =
        teamRepo
            .findById(teamId)
            .filter(t -> tenantContext.getCurrentTenantCode().equals(t.getTenantId()))
            .orElseThrow(
                () -> new NotFoundException(TeamErrorCode.NOT_FOUND, "Team not found: " + teamId));

    List<MemberSummary> members;
    if (root.getPath() == null || root.getPath().isBlank()) {

      members = userTeamRepo.findMembersByTeamSubtree(root.getTenantId(), teamId);
    } else {

      members = userTeamRepo.findMembersByTeamSubtreeByPath(root.getTenantId(), root.getPath());
    }

    return members.stream().map(TeamMemberService::toMemberResponse).toList();
  }

  private static MemberResponse toMemberResponse(IamUserTeam ut) {
    IamPosition p = ut.getPosition();
    return new MemberResponse(
        ut.getUser().getId(),
        ut.getUser().getUsername(),
        ut.getUser().getDisplayName(),
        ut.getTeam().getId(),
        ut.getTeam().getCode(),
        p == null ? null : p.getId(),
        p == null ? null : p.getCode(),
        ut.getIsPrimary());
  }

  private static MemberResponse toMemberResponse(MemberSummary s) {
    return new MemberResponse(
        s.getUserId(),
        s.getUsername(),
        s.getDisplayName(),
        s.getTeamId(),
        s.getTeamCode(),
        s.getPositionId(),
        s.getPositionCode(),
        s.getIsPrimary());
  }
}
