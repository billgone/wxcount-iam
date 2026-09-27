package com.wxcount.iam.core.acl;

import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.sdk.api.iam.AclCascadeApi;
import java.time.OffsetDateTime;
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
    return cascaded;
  }

  @Override
  public int restoreByResource(String resourceType, String resourceId) {
    int restored =
        aclEntryRepository.restoreByResource(
            tenantContext.getCurrentTenantCode(),
            ResourceType.fromString(resourceType),
            resourceId);
    log.info(
        "[acl-cascade] restoreByResource resourceType={} resourceId={} restored={}",
        resourceType,
        resourceId,
        restored);
    return restored;
  }
}
