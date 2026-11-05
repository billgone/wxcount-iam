/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.entity.IamAclEntry;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.sdk.api.iam.AclCascadeApi;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AclCascadeService implements AclCascadeApi {

  private final IamAclEntryRepository aclEntryRepository;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public AclCascadeService(
      IamAclEntryRepository aclEntryRepository,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.aclEntryRepository = aclEntryRepository;
    this.tenantContext = tenantContext;
  }

  @Override
  public int softDeleteByResource(String resourceType, String resourceId) {
    return softDeleteByResourceReturningEntries(resourceType, resourceId).count();
  }

  @Override
  public int restoreByResource(String resourceType, String resourceId) {
    return restoreByResourceReturningEntries(resourceType, resourceId).count();
  }

  public CascadedAclEntries softDeleteByResourceReturningEntries(
      String resourceType, String resourceId) {
    List<IamAclEntry> entries =
        aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            tenantContext.getCurrentTenantCode(),
            ResourceType.fromString(resourceType),
            resourceId);
    int cascaded =
        aclEntryRepository.softDeleteByResource(
            tenantContext.getCurrentTenantCode(),
            ResourceType.fromString(resourceType),
            resourceId,
            OffsetDateTime.now());
    log.info(
        "[acl-cascade] softDeleteByResource resourceType={} resourceId={} cascaded={}",
        resourceType,
        resourceId,
        cascaded);
    return new CascadedAclEntries(cascaded, entries);
  }

  public CascadedAclEntries restoreByResourceReturningEntries(
      String resourceType, String resourceId) {
    ResourceType parsed = ResourceType.fromString(resourceType);
    int restored =
        aclEntryRepository.restoreByResource(
            tenantContext.getCurrentTenantCode(), parsed.name(), resourceId);
    List<IamAclEntry> entries =
        aclEntryRepository.findByTenantIdAndResourceTypeAndResourceId(
            tenantContext.getCurrentTenantCode(), parsed, resourceId);
    log.info(
        "[acl-cascade] restoreByResource resourceType={} resourceId={} restored={}",
        resourceType,
        resourceId,
        restored);
    return new CascadedAclEntries(restored, entries);
  }

  public record CascadedAclEntries(int count, List<IamAclEntry> entries) {}
}
