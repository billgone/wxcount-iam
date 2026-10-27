/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.devtools;

import com.wxcount.common.json.Jackson;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.entity.PltProvisioningRequest;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import com.wxcount.iam.platform.repository.PltProvisioningRequestRepository;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.seed.IamBuiltinDataSeeder;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.workflow.IdentityProvisionWorkflow;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@Slf4j
@Component
public class DevtoolsIdentityProvisionFacade {

  static final String DEVTOOLS_ADMIN_USERNAME = "devtools";

  private final ProvisioningService provisioningService;
  private final PltProvisioningRequestRepository requestRepository;
  private final PltAdminRepository pltAdminRepository;
  private final PltTenantRepository pltTenantRepository;
  private final IamBuiltinDataSeeder iamBuiltinDataSeeder;
  private final Jackson jackson;

  public DevtoolsIdentityProvisionFacade(
      ProvisioningService provisioningService,
      PltProvisioningRequestRepository requestRepository,
      PltAdminRepository pltAdminRepository,
      PltTenantRepository pltTenantRepository,
      IamBuiltinDataSeeder iamBuiltinDataSeeder,
      Jackson jackson) {
    this.provisioningService = provisioningService;
    this.requestRepository = requestRepository;
    this.pltAdminRepository = pltAdminRepository;
    this.pltTenantRepository = pltTenantRepository;
    this.iamBuiltinDataSeeder = iamBuiltinDataSeeder;
    this.jackson = jackson;
  }

  @Transactional("sharedTxManager")
  public void seedTenant(String tenantCode, String tenantName, JsonNode brandConfig) {
    upsertTenantRecord(tenantCode, tenantName, brandConfig);
    iamBuiltinDataSeeder.seed(tenantCode);
    log.info("[devtools-seed] identity-only tenant seed done: tenantCode={}", tenantCode);
  }

  @Transactional("sharedTxManager")
  public DevtoolsProvisionTenantResult provisionTenant(
      String tenantCode, String tenantName, JsonNode brandConfig) {
    long adminId = ensureDevtoolsAdmin();

    PltProvisioningRequest request =
        provisioningService.createProvisioningRequest(
            adminId,
            tenantCode,
            tenantName,
            PltProvisioningRequest.RequestType.CREATE_TENANT,
            buildPayload(brandConfig));
    request.setStatus(Status.APPROVED);
    request.setProcessedByAdminId(adminId);
    request.setProcessedAt(OffsetDateTime.now());
    request = requestRepository.save(request);

    provisioningService.updateProvisioningRequestStatus(
        request.getId(), Status.IN_PROGRESS, 1, null);

    upsertTenantRecord(tenantCode, tenantName, brandConfig);
    iamBuiltinDataSeeder.seed(tenantCode);
    provisioningService.updateProvisioningRequestStatus(
        request.getId(), Status.IN_PROGRESS, 2, null);
    log.info(
        "[devtools-provision] identity segment done: tenantCode={}, requestId={}",
        tenantCode,
        request.getId());

    provisioningService.updateProvisioningRequestStatus(
        request.getId(), Status.IN_PROGRESS, 3, null);
    return new DevtoolsProvisionTenantResult(
        request.getId(), tenantCode, IdentityProvisionWorkflow.DEFAULT_QUOTA_DEFAULTS);
  }

  private long ensureDevtoolsAdmin() {
    PltAdmin existing = pltAdminRepository.findByUsername(DEVTOOLS_ADMIN_USERNAME).orElse(null);
    if (existing != null) {
      return existing.getId();
    }
    PltAdmin admin = new PltAdmin();
    admin.setUsername(DEVTOOLS_ADMIN_USERNAME);
    admin.setEmail("devtools@wxcount-iam.invalid");

    admin.setPasswordHash(new BCryptPasswordEncoder(10).encode(UUID.randomUUID().toString()));
    admin.setStatus("active");
    PltAdmin saved = pltAdminRepository.save(admin);
    log.info(
        "[devtools-provision] bootstrap plt_admin '{}' id={}",
        DEVTOOLS_ADMIN_USERNAME,
        saved.getId());
    return saved.getId();
  }

  private JsonNode buildPayload(JsonNode brandConfig) {
    if (brandConfig == null) {
      return null;
    }
    ObjectNode node = jackson.objectMapper().createObjectNode();
    node.set("brandConfig", brandConfig);
    return node;
  }

  private void upsertTenantRecord(String tenantCode, String tenantName, JsonNode brandConfig) {
    PltTenant existing = pltTenantRepository.findByCode(tenantCode).orElse(null);
    if (existing != null) {
      existing.setName(tenantName);
      existing.setStatus("active");
      existing.setBrandConfig(brandConfig);
      pltTenantRepository.save(existing);
      log.info("[devtools-provision] upsert plt_tenant OK (updated existing): {}", tenantCode);
      return;
    }
    PltTenant tenant = new PltTenant();
    tenant.setCode(tenantCode);
    tenant.setName(tenantName);
    tenant.setStatus("active");
    tenant.setBrandConfig(brandConfig);
    pltTenantRepository.save(tenant);
    log.info("[devtools-provision] upsert plt_tenant OK (created new): {}", tenantCode);
  }

  public record DevtoolsProvisionTenantResult(
      Long requestId, String tenantCode, Map<String, String> quotaDefaults) {}
}
