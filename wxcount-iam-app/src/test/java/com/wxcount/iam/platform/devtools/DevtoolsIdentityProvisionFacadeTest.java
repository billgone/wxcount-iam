/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.devtools;

import com.wxcount.common.json.Jackson;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.seed.IamBuiltinDataSeeder;
import com.wxcount.iam.platform.service.ProvisioningService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DevtoolsIdentityProvisionFacadeTest {

  @Mock private ProvisioningService provisioningService;
  @Mock private PltProvisioningRequestRepository requestRepository;
  @Mock private PltAdminRepository pltAdminRepository;
  @Mock private PltTenantRepository pltTenantRepository;
  @Mock private IamBuiltinDataSeeder iamBuiltinDataSeeder;
  @Mock private Jackson jackson;

  @InjectMocks private DevtoolsIdentityProvisionFacade facade;

  @Test
  void seedTenant_buildsIdentityWithoutProvisioningRequest() {
    when(pltTenantRepository.findByCode("guolian")).thenReturn(Optional.empty());

    facade.seedTenant("guolian", "国联", null);

    ArgumentCaptor<PltTenant> tenant = ArgumentCaptor.forClass(PltTenant.class);
    verify(pltTenantRepository).save(tenant.capture());
    assertThat(tenant.getValue().getCode()).isEqualTo("guolian");
    assertThat(tenant.getValue().getName()).isEqualTo("国联");
    assertThat(tenant.getValue().getStatus()).isEqualTo("active");
    verify(iamBuiltinDataSeeder).seed("guolian");
    verifyNoInteractions(provisioningService, requestRepository, pltAdminRepository);
  }
}
