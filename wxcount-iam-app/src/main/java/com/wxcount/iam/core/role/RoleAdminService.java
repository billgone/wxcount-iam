/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.role;

import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.core.entity.IamRole;
import com.wxcount.iam.core.repository.IamAclEntryRepository;
import com.wxcount.iam.core.repository.IamRoleRepository;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.time.OffsetDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RoleAdminService {

  private final IamRoleRepository roleRepo;
  private final IamAclEntryRepository aclEntryRepo;
  private final com.wxcount.framework.tenant.TenantContext tenantContext;

  public RoleAdminService(
      IamRoleRepository roleRepo,
      IamAclEntryRepository aclEntryRepo,
      com.wxcount.framework.tenant.TenantContext tenantContext) {
    this.roleRepo = roleRepo;
    this.aclEntryRepo = aclEntryRepo;
    this.tenantContext = tenantContext;
  }

  public void deleteRole(String id) {

    IamRole role =
        roleRepo
            .findById(id)
            .filter(r -> tenantContext.getCurrentTenantCode().equals(r.getTenantId()))
            .orElseThrow(
                () -> new NotFoundException(IamErrorCode.ROLE_NOT_FOUND, "role not found: " + id));
    long referenced = aclEntryRepo.countActiveByRoleId(role.getTenantId(), id);
    if (referenced > 0) {
      throw new ConflictException(IamErrorCode.ROLE_REFERENCED, new Object[] {id, referenced});
    }
    role.setDeletedAt(OffsetDateTime.now());
    roleRepo.save(role);
    log.info("[role] softDeleted id={} code={}", id, role.getCode());
  }
}
