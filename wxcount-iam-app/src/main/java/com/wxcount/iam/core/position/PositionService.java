/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.position;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.entity.IamPosition;
import com.wxcount.iam.core.entity.IamTeam;
import com.wxcount.iam.core.repository.IamPositionRepository;
import com.wxcount.iam.core.repository.IamTeamRepository;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.dto.iam.position.PositionResponse;
import com.wxcount.iam.sdk.error.PositionErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PositionService {

  private static final String ROOT_TEAM_CODE = IamTeamChainApi.ROOT_TEAM_CODE;

  private final IamPositionRepository positionRepo;
  private final IamTeamRepository teamRepo;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public PositionService(
      IamPositionRepository positionRepo,
      IamTeamRepository teamRepo,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.positionRepo = positionRepo;
    this.teamRepo = teamRepo;
    this.tenantContext = tenantContext;
  }

  public PositionResponse create(String code, String name, String description) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("position.create code={} name={}", code, name);
    }
    String tenantId = tenantContext.getCurrentTenantCode();
    if (positionRepo.existsByTenantIdAndCode(tenantId, code)) {
      throw new ConflictException(PositionErrorCode.CODE_CONFLICT, new Object[] {code});
    }
    IamPosition p = new IamPosition();
    p.setTenantId(tenantId);
    p.setCode(code);
    p.setName(name);
    p.setDescription(description);

    p.setOwnerTeamId(rootTeamId(tenantId));

    if (positionRepo.existsByTenantIdAndOwnerTeamIdAndName(tenantId, p.getOwnerTeamId(), name)) {
      throw new ConflictException(PositionErrorCode.NAME_CONFLICT, new Object[] {name});
    }
    final IamPosition saved;
    try {
      saved = positionRepo.save(p);
    } catch (DataIntegrityViolationException e) {

      throw new ConflictException(
          PositionErrorCode.NAME_CONFLICT,
          "position name already exists in the same team: " + name,
          e);
    }
    if (debug) {
      log.debug(
          "position.created id={} code={} ownerTeamId={}",
          saved.getId(),
          code,
          saved.getOwnerTeamId());
    }
    return toResponse(saved);
  }

  public PositionResponse update(String id, String code, String name, String description) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("position.update id={} code={}", id, code);
    }
    IamPosition p = findOrThrow(id);
    if (!p.getCode().equals(code) && positionRepo.existsByTenantIdAndCode(p.getTenantId(), code)) {
      throw new ConflictException(PositionErrorCode.CODE_CONFLICT, new Object[] {code});
    }

    if (!p.getName().equals(name)
        && positionRepo.existsByTenantIdAndOwnerTeamIdAndName(
            p.getTenantId(), p.getOwnerTeamId(), name)) {
      throw new ConflictException(PositionErrorCode.NAME_CONFLICT, new Object[] {name});
    }
    p.setCode(code);
    p.setName(name);
    p.setDescription(description);
    final IamPosition saved;
    try {
      saved = positionRepo.save(p);
    } catch (DataIntegrityViolationException e) {

      throw new ConflictException(
          PositionErrorCode.NAME_CONFLICT,
          "position name already exists in the same team: " + name,
          e);
    }
    if (debug) {
      log.debug("position.updated id={}", id);
    }
    return toResponse(saved);
  }

  public void delete(String id) {
    boolean debug = log.isDebugEnabled();
    if (debug) {
      log.debug("position.delete id={}", id);
    }
    IamPosition p = findOrThrow(id);
    if (positionRepo.isInUse(p.getTenantId(), id)) {
      throw new ConflictException(PositionErrorCode.IN_USE);
    }
    p.setDeletedAt(java.time.OffsetDateTime.now());
    positionRepo.save(p);
    if (debug) {
      log.debug("position.deleted id={}", id);
    }
  }

  public Page<PositionResponse> list(String keyword, Pageable pageable) {
    String kw = (keyword == null || keyword.isBlank()) ? null : keyword;
    return positionRepo
        .search(tenantContext.getCurrentTenantCode(), kw, pageable)
        .map(PositionService::toResponse);
  }

  public PositionResponse get(String id) {
    return toResponse(findOrThrow(id));
  }

  private IamPosition findOrThrow(String id) {

    return positionRepo
        .findById(id)
        .filter(p -> tenantContext.getCurrentTenantCode().equals(p.getTenantId()))
        .orElseThrow(
            () -> new NotFoundException(PositionErrorCode.NOT_FOUND, "position not found: " + id));
  }

  private String rootTeamId(String tenantId) {
    return teamRepo
        .findByTenantIdAndCode(tenantId, ROOT_TEAM_CODE)
        .map(IamTeam::getId)
        .orElseThrow(
            () ->
                new SystemException(
                    SystemErrorCode.INTERNAL_ERROR,
                    "root team "
                        + ROOT_TEAM_CODE
                        + " not found (built-in seed; original V001.011 seed issue)"));
  }

  private static PositionResponse toResponse(IamPosition p) {
    return new PositionResponse(p.getId(), p.getCode(), p.getName(), p.getDescription());
  }
}
