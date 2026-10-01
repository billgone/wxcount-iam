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
    logResolved("单点", subject, permission, target.node(), allowed);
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
    log.debug(
        "[acl-resolve-api] 批量判定 subject=USER:{} checks={} denied={}（同序返回）",
        subject.subjectId(),
        size,
        denied);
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
          "[acl-resolve-api] 可见集判定 subject=USER:{} views={} → is_super 不过滤",
          subject.subjectId(),
          request.views().size());
    } else {
      log.debug(
          "[acl-resolve-api] 可见集判定 subject=USER:{} views={} → visible={}（严格等价：可见 ⟺ resolve 含 READ）",
          subject.subjectId(),
          request.views().size(),
          response.visibleCategoryIds().size());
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
    log.debug(
        "[acl-resolve-api] 视图码集判定 subject=USER:{} views={} → 完成（同序码集，与本地 resolve 严格一致）",
        subject.subjectId(),
        request.views().size());
    return response;
  }

  private void requireTenantMatch(String tenantCode) {
    if (!tenantContext.getCurrentTenantCode().equals(tenantCode)) {
      log.info(
          "[acl-resolve-api] 租户不一致拒绝：请求 tenantCode={} 认证租户={}",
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
    throw new BadRequestException(SystemErrorCode.INVALID_ARGUMENT, "非法权限码: " + code);
  }

  private static ResourceType parseResourceType(String code) {
    for (ResourceType t : ResourceType.values()) {
      if (t.name().equals(code)) {
        return t;
      }
    }
    throw new BadRequestException(SystemErrorCode.INVALID_ARGUMENT, "非法资源类型: " + code);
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
          "权限码 " + permission.name() + " 不属于资源类型 " + resourceType);
    }
    boolean scopePresent = scopeResourceType != null || scopeResourceId != null;
    if (!scopePresent) {
      if (ChainNode.TYPE_ANCHOR_ID.equals(resourceId)) {
        throw new BadRequestException(
            SystemErrorCode.INVALID_ARGUMENT, "实例级判定 resourceId 不能为 0（锚点判定须携带 scope）");
      }
      return new ChainTarget(ChainNode.instance(resourceType, resourceId), false);
    }
    if (scopeResourceType == null || scopeResourceId == null) {
      throw new BadRequestException(
          SystemErrorCode.INVALID_ARGUMENT, "scopeResourceType/scopeResourceId 须成对携带");
    }
    if (!ChainNode.TYPE_ANCHOR_ID.equals(resourceId)) {
      throw new BadRequestException(SystemErrorCode.INVALID_ARGUMENT, "范围级判定 resourceId 必须为类型锚点 0");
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
            "视图 path 末段标签与 id 不一致（id=" + view.id() + ", path=" + path + "）");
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
      log.debug(
          "[acl-resolve-api] {}判定通过 subject=USER:{} target={} permission={}",
          scope,
          subject.subjectId(),
          target,
          permission.name());
    } else {
      log.info(
          "[acl-resolve-api] {}判定拒绝 subject=USER:{} target={} permission={}",
          scope,
          subject.subjectId(),
          target,
          permission.name());
    }
  }

  private record ChainTarget(ChainNode node, boolean anchor) {}
}
