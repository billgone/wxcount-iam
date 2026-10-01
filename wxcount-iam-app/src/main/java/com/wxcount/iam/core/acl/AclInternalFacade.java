package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.sdk.dto.iam.acl.AclCascadeResponse;
import com.wxcount.iam.sdk.dto.iam.acl.AclInternalResourceRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateInstanceChainRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateOwnerChainRequest;
import com.wxcount.iam.sdk.dto.iam.acl.AclInvalidateViewRequest;
import com.wxcount.iam.sdk.dto.iam.acl.SysAdminResolveResponse;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class AclInternalFacade {

  private final AclCascadeService cascadeService;
  private final AclCacheInvalidateService invalidateService;
  private final SysAdminDirectoryService sysAdminDirectoryService;
  private final AclChangedPublisher aclChangedPublisher;
  private final AclService aclService;
  private final AclCallerResolver callerResolver;
  private final TenantContext tenantContext;

  public AclInternalFacade(
      AclCascadeService cascadeService,
      AclCacheInvalidateService invalidateService,
      SysAdminDirectoryService sysAdminDirectoryService,
      AclChangedPublisher aclChangedPublisher,
      AclService aclService,
      AclCallerResolver callerResolver,
      TenantContext tenantContext) {
    this.cascadeService = cascadeService;
    this.invalidateService = invalidateService;
    this.sysAdminDirectoryService = sysAdminDirectoryService;
    this.aclChangedPublisher = aclChangedPublisher;
    this.aclService = aclService;
    this.callerResolver = callerResolver;
    this.tenantContext = tenantContext;
  }

  @Transactional("iamTransactionManager")
  public AclCascadeResponse softDeleteCascade(AclInternalResourceRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    AclCascadeService.CascadedAclEntries cascaded =
        cascadeService.softDeleteByResourceReturningEntries(
            request.resourceType(), request.resourceId());
    publishSubjectsAffected(cascaded.entries());
    log.info(
        "[acl-internal-api] softDeleteCascade 完成（super caller 门禁通过）resourceType={} resourceId={}"
            + " count={} publishedSubjects={}",
        request.resourceType(),
        request.resourceId(),
        cascaded.count(),
        cascaded.entries().size());
    return new AclCascadeResponse(cascaded.count());
  }

  @Transactional("iamTransactionManager")
  public AclCascadeResponse restoreCascade(AclInternalResourceRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    AclCascadeService.CascadedAclEntries cascaded =
        cascadeService.restoreByResourceReturningEntries(
            request.resourceType(), request.resourceId());
    publishSubjectsAffected(cascaded.entries());
    log.info(
        "[acl-internal-api] restoreCascade 完成（super caller 门禁通过）resourceType={} resourceId={}"
            + " count={} publishedSubjects={}",
        request.resourceType(),
        request.resourceId(),
        cascaded.count(),
        cascaded.entries().size());
    return new AclCascadeResponse(cascaded.count());
  }

  @Transactional("iamTransactionManager")
  public void invalidateResourceDeleted(AclInternalResourceRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    invalidateService.onResourceDeleted(request.resourceType(), request.resourceId());
    log.info(
        "[acl-internal-api] invalidateResourceDeleted 完成（super caller 门禁通过）resourceType={}"
            + " resourceId={}",
        request.resourceType(),
        request.resourceId());
  }

  @Transactional("iamTransactionManager")
  public void invalidateResourceRestored(AclInternalResourceRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    invalidateService.onResourceRestored(request.resourceType(), request.resourceId());
    log.info(
        "[acl-internal-api] invalidateResourceRestored 完成（super caller 门禁通过）resourceType={}"
            + " resourceId={}",
        request.resourceType(),
        request.resourceId());
  }

  @Transactional("iamTransactionManager")
  public void invalidateOwnerChain(AclInvalidateOwnerChainRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    Set<String> affectedUsers =
        invalidateService.onResourceOwnerChainChangedReturningAffected(
            request.resourceType(),
            request.resourceId(),
            request.oldEffectiveTeamId(),
            request.newEffectiveTeamId());
    aclChangedPublisher.publishAffectedUsers(tenantContext.getCurrentTenantCode(), affectedUsers);
    log.info(
        "[acl-internal-api] invalidateOwnerChain 完成（super caller 门禁通过）resourceType={}"
            + " resourceId={} affectedUsers={}",
        request.resourceType(),
        request.resourceId(),
        affectedUsers.size());
  }

  @Transactional("iamTransactionManager")
  public void invalidateInstanceChain(AclInvalidateInstanceChainRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    Set<String> affectedUsers =
        invalidateService.onResourceInstanceChainChangedReturningAffected(
            request.resourceType(), request.oldAncestorIds(), request.newAncestorIds());
    aclChangedPublisher.publishAffectedUsers(tenantContext.getCurrentTenantCode(), affectedUsers);
    log.info(
        "[acl-internal-api] invalidateInstanceChain 完成（super caller 门禁通过）resourceType={}"
            + " affectedUsers={}",
        request.resourceType(),
        affectedUsers.size());
  }

  @Transactional("iamTransactionManager")
  public void invalidateCategoryAclView(AclInvalidateViewRequest request) {
    requireTenantMatch(request.tenantCode());
    aclService.requireSuperCaller(caller());
    invalidateService.onCategoryAclViewChanged();
    log.info("[acl-internal-api] invalidateCategoryAclView 完成（super caller 门禁通过）");
  }

  @Transactional(value = "iamTransactionManager", readOnly = true)
  public SysAdminResolveResponse resolveSysAdmin() {
    aclService.requireSuperCaller(caller());
    return new SysAdminResolveResponse(sysAdminDirectoryService.resolveSysAdminUserId());
  }

  private void publishSubjectsAffected(java.util.List<IamAclEntry> entries) {
    String tenantCode = tenantContext.getCurrentTenantCode();
    for (IamAclEntry entry : entries) {
      aclChangedPublisher.publishSubjectAffected(
          tenantCode, entry.getSubjectType(), entry.getSubjectId());
    }
  }

  private com.wxcount.iam.sdk.api.iam.AclSubject caller() {
    return callerResolver.currentCaller();
  }

  private void requireTenantMatch(String tenantCode) {
    if (!tenantContext.getCurrentTenantCode().equals(tenantCode)) {
      log.info(
          "[acl-internal-api] 租户不一致拒绝：请求 tenantCode={} 认证租户={}",
          tenantCode,
          tenantContext.getCurrentTenantCode());
      throw new BadRequestException(IamErrorCode.TENANT_CODE_MISMATCH);
    }
  }
}
