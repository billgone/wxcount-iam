/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.facade;

import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.platform.service.PlatformAdminManagementService;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PlatformAdminManagementFacade {

  private final PlatformAdminManagementService managementService;

  public PlatformAdminManagementFacade(PlatformAdminManagementService managementService) {
    this.managementService = managementService;
  }

  @Transactional("sharedTxManager")
  public PltAdmin create(String username, String email, String password, PltAdminRole role) {
    return managementService.create(username, email, password, role);
  }

  @Transactional(value = "sharedTxManager", readOnly = true)
  public List<PltAdmin> list() {
    return managementService.list();
  }

  @Transactional("sharedTxManager")
  public PltAdmin disable(long targetId, long actingAdminId) {
    return managementService.disable(targetId, actingAdminId);
  }

  @Transactional("sharedTxManager")
  public PltAdmin enable(long targetId) {
    return managementService.enable(targetId);
  }

  @Transactional("sharedTxManager")
  public PltAdmin resetPassword(long targetId, String newPassword) {
    return managementService.resetPassword(targetId, newPassword);
  }
}
