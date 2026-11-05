/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.devtools;

import com.wxcount.framework.tenant.TenantContextNotSetException;
import com.wxcount.framework.tenant.ThreadLocalTenantContext;
import com.wxcount.iam.core.acl.AclCacheService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DevtoolsAclCacheControllerTest {

  @Mock private AclCacheService aclCacheService;

  private ThreadLocalTenantContext tenantContext;

  private DevtoolsAclCacheController controller;

  @BeforeEach
  void setUp() {

    tenantContext = new ThreadLocalTenantContext();
    controller = new DevtoolsAclCacheController(aclCacheService, tenantContext);
  }

  @AfterEach
  void tearDown() {
    tenantContext.clear();
  }

  @Test
  void evict_setsRequestTenantDuringServiceCallThenCleansUp() {

    String[] tenantAtCall = new String[1];
    doAnswer(
            invocation -> {
              tenantAtCall[0] = tenantContext.getCurrentTenantCode();
              return null;
            })
        .when(aclCacheService)
        .evictAllForCurrentTenant();

    DevtoolsAclCacheController.EvictAclCacheResponse response =
        controller.evictCache(new DevtoolsAclCacheController.EvictAclCacheRequest("guolian"));

    verify(aclCacheService).evictAllForCurrentTenant();
    assertThat(response.tenantCode()).isEqualTo("guolian");
    assertThat(tenantAtCall[0]).as("失效调用期间租户上下文 = 请求租户").isEqualTo("guolian");
    assertThatThrownBy(tenantContext::getCurrentTenantCode)
        .as("请求结束后上下文必须清理（ThreadLocal 泄漏防线）")
        .isInstanceOf(TenantContextNotSetException.class);
  }

  @Test
  void evict_secondTenant_usesItsOwnContext() {
    String[] tenantAtCall = new String[1];
    doAnswer(
            invocation -> {
              tenantAtCall[0] = tenantContext.getCurrentTenantCode();
              return null;
            })
        .when(aclCacheService)
        .evictAllForCurrentTenant();

    DevtoolsAclCacheController.EvictAclCacheResponse response =
        controller.evictCache(new DevtoolsAclCacheController.EvictAclCacheRequest("minsheng"));

    assertThat(response.tenantCode()).isEqualTo("minsheng");
    assertThat(tenantAtCall[0]).isEqualTo("minsheng");
  }
}
