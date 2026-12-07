/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.repository.IamUserRepository;
import com.wxcount.iam.sdk.api.iam.AclResolveApi;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveBatchRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveCheck;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveResponse;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveViewsRequest;
import com.wxcount.iam.sdk.dto.iam.acl.ResolveViewsResponse;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesRequest;
import com.wxcount.iam.sdk.dto.iam.acl.VisibleCategoriesResponse;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j

@SuppressWarnings("PMD.CouplingBetweenObjects")
public class AclResolveFacade implements AclResolveApi {

  private final AclService aclService;
  private final AclResolveBatchService batchService;
  private final UserTeamLookup userTeamLookup;
  private final IamUserRepository userRepository;
  private final TenantContext tenantContext;

  public AclResolveFacade(
      AclService aclService,
      AclResolveBatchService batchService,
      UserTeamLookup userTeamLookup,
      IamUserRepository userRepository,
      TenantContext tenantContext) {
    this.aclService = aclService;
    this.batchService = batchService;
    this.userTeamLookup = userTeamLookup;
    this.userRepository = userRepository;
    this.tenantContext = tenantContext;
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public ResolveResponse resolve(ResolveRequest request) {
    requireTenantMatch(request.tenantCode());
    PermissionCode permission = parsePermission(request.permission());
    AclSubject subject = subjectOf(request.subjectUserId());
    ChainTarget target = targetOf(permission, request);
    List<ChainNode> chain = aclService.buildChain(target.node());
    String ownerUserId =
        target.anchor()
            ? null
            : aclService.ownerUserIdOf(request.resourceType(), request.resourceId());

    boolean allowed =
        batchService
            .resolve(subject, List.of(new AclResolveBatchService.OwnedChain(chain, ownerUserId)))
            .get(0)
            .contains(permission.name());
    logResolved("single", subject, permission, target.node(), allowed);
    return new ResolveResponse(allowed);
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public List<ResolveResponse> resolveBatch(ResolveBatchRequest request) {
    requireTenantMatch(request.tenantCode());
    AclSubject subject = subjectOf(request.subjectUserId());

    int size = request.checks().size();
    List<PermissionCode> permissions = new ArrayList<>(size);
    List<AclResolveBatchService.OwnedChain> chains = new ArrayList<>(size);
    for (ResolveCheck check : request.checks()) {
      PermissionCode permission = parsePermission(check.permission());
      ChainTarget target = targetOf(permission, check);
      String ownerUserId =
          target.anchor()
              ? null
              : aclService.ownerUserIdOf(check.resourceType(), check.resourceId());
      chains.add(
          new AclResolveBatchService.OwnedChain(aclService.buildChain(target.node()), ownerUserId));
      permissions.add(permission);
    }

    List<Set<String>> codesPerCheck = batchService.resolve(subject, chains);
    List<ResolveResponse> result = new ArrayList<>(codesPerCheck.size());
    int denied = 0;
    for (int i = 0; i < codesPerCheck.size(); i++) {
      boolean allowed = codesPerCheck.get(i).contains(permissions.get(i).name());
      if (!allowed) {
        denied++;
      }
      result.add(new ResolveResponse(allowed));
    }
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve-api] batch resolve subject=USER:{} checks={} denied={} (returned in same order)",
          subject.subjectId(),
          size,
          denied);
    }
    return result;
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public VisibleCategoriesResponse resolveVisibleCategories(VisibleCategoriesRequest request) {
    requireTenantMatch(request.tenantCode());
    AclSubject subject = subjectOf(request.subjectUserId());
    validateViews(request.views());
    VisibleCategoriesResponse response = batchService.visibleCategories(subject, request.views());
    if (response.unfiltered()) {
      log.info(
          "[acl-resolve-api] visible set resolve subject=USER:{} views={} → is_super no filtering",
          subject.subjectId(),
          request.views().size());
    } else {
      if (log.isDebugEnabled()) {
        log.debug(
            "[acl-resolve-api] visible set resolve subject=USER:{} views={} → visible={} (strict equivalence: visible ⟺ resolve contains READ)",
            subject.subjectId(),
            request.views().size(),
            response.visibleCategoryIds().size());
      }
    }
    return response;
  }

  @Override
  @Transactional(value = "iamTransactionManager", readOnly = true)
  public ResolveViewsResponse resolveViews(ResolveViewsRequest request) {
    requireTenantMatch(request.tenantCode());
    AclSubject subject = subjectOf(request.subjectUserId());
    validateViews(request.views());
    ResolveViewsResponse response =
        ResolveViewsResponse.of(batchService.resolveViews(subject, request.views()));
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-resolve-api] view code-set resolve subject=USER:{} views={} → completed (same-order code sets, strictly identical to local resolve)",
          subject.subjectId(),
          request.views().size());
    }
    return response;
  }

  private void requireTenantMatch(String tenantCode) {
    if (!tenantContext.getCurrentTenantCode().equals(tenantCode)) {
      log.info(
          "[acl-resolve-api] tenant mismatch rejected: request tenantCode={} authenticated tenant={}",
          tenantCode,
          tenantContext.getCurrentTenantCode());
      throw new BadRequestException(IamErrorCode.TENANT_CODE_MISMATCH);
    }
  }

  private AclSubject subjectOf(String userId) {
    userRepository
        .findById(userId)
        .filter(u -> tenantContext.getCurrentTenantCode().equals(u.getTenantId()))
        .orElseThrow(
            () ->
                new NotFoundException(
                    IamErrorCode.USER_NOT_FOUND, "Subject user not found: " + userId));
    return AclSubject.user(userId, userTeamLookup.findTeamIdsOfUser(userId));
  }

  private static PermissionCode parsePermission(String code) {
    for (PermissionCode c : PermissionCode.values()) {
      if (c.name().equals(code)) {
        return c;
      }
    }
    throw new BadRequestException(
        SystemErrorCode.INVALID_ARGUMENT, "invalid permission code: " + code);
  }

  private static ResourceType parseResourceType(String code) {
    for (ResourceType t : ResourceType.values()) {
      if (t.name().equals(code)) {
        return t;
      }
    }
    throw new BadRequestException(
        SystemErrorCode.INVALID_ARGUMENT, "invalid resource type: " + code);
  }

  private static ChainTarget targetOf(
      PermissionCode permission,
      String resourceType,
      String resourceId,
      String scopeResourceType,
      String scopeResourceId) {
    ResourceType type = parseResourceType(resourceType);
    if (permission.getResourceType() != type) {
      throw new BadRequestException(
          SystemErrorCode.INVALID_ARGUMENT,
          "permission code "
              + permission.name()
              + " does not belong to resource type "
              + resourceType);
    }
    boolean scopePresent = scopeResourceType != null || scopeResourceId != null;
    if (!scopePresent) {
      if (ChainNode.TYPE_ANCHOR_ID.equals(resourceId)) {
        throw new BadRequestException(
            SystemErrorCode.INVALID_ARGUMENT,
            "instance-level resolution resourceId must not be 0 (anchor resolution must carry scope)");
      }
      return new ChainTarget(ChainNode.instance(resourceType, resourceId), false);
    }
    if (scopeResourceType == null || scopeResourceId == null) {
      throw new BadRequestException(
          SystemErrorCode.INVALID_ARGUMENT,
          "scopeResourceType/scopeResourceId must be provided as a pair");
    }
    if (!ChainNode.TYPE_ANCHOR_ID.equals(resourceId)) {
      throw new BadRequestException(
          SystemErrorCode.INVALID_ARGUMENT,
          "scope-level resolution resourceId must be type anchor 0");
    }
    return new ChainTarget(ChainNode.scoped(scopeResourceId, resourceType), true);
  }

  private static ChainTarget targetOf(PermissionCode permission, ResolveRequest request) {
    return targetOf(
        permission,
        request.resourceType(),
        request.resourceId(),
        request.scopeResourceType(),
        request.scopeResourceId());
  }

  private static ChainTarget targetOf(PermissionCode permission, ResolveCheck check) {
    return targetOf(
        permission,
        check.resourceType(),
        check.resourceId(),
        check.scopeResourceType(),
        check.scopeResourceId());
  }

  private static void validateViews(List<KbCategoryAclView> views) {
    for (KbCategoryAclView view : views) {
      String path = view.path();
      String selfLabel = path.substring(path.lastIndexOf('.') + 1);
      if (!selfLabel.equals(String.valueOf(view.id()))) {
        throw new BadRequestException(
            SystemErrorCode.INVALID_ARGUMENT,
            "view path last-segment label mismatch with id (id="
                + view.id()
                + ", path="
                + path
                + ")");
      }
    }
  }

  private void logResolved(
      String scope,
      AclSubject subject,
      PermissionCode permission,
      ChainNode target,
      boolean allowed) {
    if (allowed) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[acl-resolve-api] {} resolve allowed subject=USER:{} target={} permission={}",
            scope,
            subject.subjectId(),
            target,
            permission.name());
      }
    } else {
      log.info(
          "[acl-resolve-api] {} resolve denied subject=USER:{} target={} permission={}",
          scope,
          subject.subjectId(),
          target,
          permission.name());
    }
  }

  private record ChainTarget(ChainNode node, boolean anchor) {}
}
