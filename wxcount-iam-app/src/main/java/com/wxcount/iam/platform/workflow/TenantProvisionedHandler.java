package com.wxcount.iam.platform.workflow;

import com.wxcount.framework.event.hub.ExecMode;
import com.wxcount.framework.event.hub.Subscribe;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.platform.dto.BusinessProvisionInput;
import com.wxcount.iam.platform.event.TenantProvisionedEvent;
import com.wxcount.iam.platform.service.ProvisioningService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnTenantRouting
public class TenantProvisionedHandler {

  private final ProvisioningService provisioningService;

  public TenantProvisionedHandler(ProvisioningService provisioningService) {
    this.provisioningService = provisioningService;
  }

  @Subscribe(exec = ExecMode.ASYNC)
  public void on(TenantProvisionedEvent event) {
    Long requestId = provisioningService.findOpenRequestIdByTenantCode(event.tenantCode());
    if (requestId == null) {
      log.info(
          "[tenant-provisioned] 无 open request（终态重放/非开通路径），跳过业务段触发: tenantCode={}",
          event.tenantCode());
      return;
    }
    BusinessProvisionInput input =
        new BusinessProvisionInput(event.tenantCode(), requestId, event.quotaDefaults());
    log.info(
        "[tenant-provisioned] 触发业务段 workflow: tenantCode={}, requestId={}",
        event.tenantCode(),
        requestId);
    provisioningService.triggerBusinessWorkflow(input);
  }
}
