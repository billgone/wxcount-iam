/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.common.exception.SystemException;
import com.wxcount.framework.infra.flyway.TenantFlywayMigrator;
import com.wxcount.framework.infra.minio.BucketInitializer;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.framework.tenant.resource.BucketResolver;
import com.wxcount.framework.tenant.routing.TenantDataSourceLookup;
import com.wxcount.hatchet.HatchetManagementClient;
import com.wxcount.hatchet.HatchetTenantWorkerManager;
import com.wxcount.hatchet.sdk.Step;
import com.wxcount.hatchet.sdk.StepContext;
import com.wxcount.hatchet.sdk.Workflow;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.platform.config.PlatformDbProperties;
import com.wxcount.iam.platform.dto.BusinessProvisionInput;
import com.wxcount.iam.platform.dto.ProvisionStepOutput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.TangkaInfraLocation;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.provisioner.EsIndexProvisioner;
import com.wxcount.iam.platform.provisioner.HatchetTenantProvisioner;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.repository.TangkaInfraLocationRepository;
import com.wxcount.iam.platform.seed.IamBuiltinDataSeeder;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.service.SysConfigProvisioningService;
import com.wxcount.iam.platform.service.SysQuotaProvisioningService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.output.MigrateResult;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnTenantRouting
@Workflow(name = ProvisioningService.BUSINESS_PROVISION_WORKFLOW_NAME, version = "v1")
@SuppressWarnings({
  "PMD.TooManyMethods",
  "PMD.CognitiveComplexity",
  "PMD.CyclomaticComplexity",
  "PMD.CouplingBetweenObjects",
  "PMD.ExcessiveParameterList"
})
public class BusinessProvisionWorkflow {

  private static final String TENANT_SCHEMA_PREFIX = "tenant_";
  private static final String WORKER_NAME_PREFIX = "tangka-worker-";

  private static final String REDIS_PREFIX_TEMPLATE = "t:%s:";

  private static final int LAST_STEP = 9;

  private final ProvisioningService provisioningService;
  private final TenantFlywayMigrator tenantFlywayMigrator;
  private final EsIndexProvisioner esIndexProvisioner;
  private final ObjectProvider<BucketInitializer> bucketInitializerProvider;
  private final HatchetTenantProvisioner hatchetTenantProvisioner;
  private final TangkaInfraLocationRepository infraLocationRepository;
  private final PltTenantRepository pltTenantRepository;
  private final IamBuiltinDataSeeder iamBuiltinDataSeeder;
  private final SysConfigProvisioningService sysConfigProvisioningService;
  private final SysQuotaProvisioningService sysQuotaProvisioningService;
  private final TenantContext tenantContext;
  private final BucketResolver bucketResolver;

  private final PlatformDbProperties platformDbProperties;

  private final ObjectProvider<HatchetManagementClient> hatchetManagementClientProvider;
  private final ObjectProvider<HatchetTenantWorkerManager> hatchetTenantWorkerManagerProvider;

  private final ObjectProvider<TenantDataSourceLookup> tenantDataSourceLookupProvider;

  public BusinessProvisionWorkflow(
      ProvisioningService provisioningService,
      TenantFlywayMigrator tenantFlywayMigrator,
      EsIndexProvisioner esIndexProvisioner,
      ObjectProvider<BucketInitializer> bucketInitializerProvider,
      HatchetTenantProvisioner hatchetTenantProvisioner,
      TangkaInfraLocationRepository infraLocationRepository,
      PltTenantRepository pltTenantRepository,
      IamBuiltinDataSeeder iamBuiltinDataSeeder,
      SysConfigProvisioningService sysConfigProvisioningService,
      SysQuotaProvisioningService sysQuotaProvisioningService,
      TenantContext tenantContext,
      BucketResolver bucketResolver,
      ObjectProvider<HatchetManagementClient> hatchetManagementClientProvider,
      ObjectProvider<HatchetTenantWorkerManager> hatchetTenantWorkerManagerProvider,
      ObjectProvider<TenantDataSourceLookup> tenantDataSourceLookupProvider,
      PlatformDbProperties platformDbProperties) {
    this.provisioningService = provisioningService;
    this.tenantFlywayMigrator = tenantFlywayMigrator;
    this.esIndexProvisioner = esIndexProvisioner;
    this.bucketInitializerProvider = bucketInitializerProvider;
    this.hatchetTenantProvisioner = hatchetTenantProvisioner;
    this.infraLocationRepository = infraLocationRepository;
    this.pltTenantRepository = pltTenantRepository;
    this.iamBuiltinDataSeeder = iamBuiltinDataSeeder;
    this.sysConfigProvisioningService = sysConfigProvisioningService;
    this.sysQuotaProvisioningService = sysQuotaProvisioningService;
    this.tenantContext = tenantContext;
    this.bucketResolver = bucketResolver;
    this.hatchetManagementClientProvider = hatchetManagementClientProvider;
    this.hatchetTenantWorkerManagerProvider = hatchetTenantWorkerManagerProvider;
    this.tenantDataSourceLookupProvider = tenantDataSourceLookupProvider;
    this.platformDbProperties = platformDbProperties;
  }

  @Step(actionId = "provision-business:markInProgress", order = 1, readableId = "markInProgress")
  public ProvisionStepOutput markInProgress(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    return runStep(
        1,
        4,
        input.requestId(),
        null,
        () -> {
          provisioningService.updateProvisioningRequestStatus(
              input.requestId(), Status.IN_PROGRESS, 4, null);
          return new ProvisionStepOutput(input.tenantCode(), null, 4, null, null, null, null);
        });
  }

  @Step(
      actionId = "provision-business:createTenantSchema",
      order = 2,
      readableId = "createTenantSchema",
      parents = {"markInProgress"})
  public ProvisionStepOutput createTenantSchema(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("markInProgress", ProvisionStepOutput.class);
    return runStep(
        2,
        5,
        input.requestId(),
        prev,
        () -> {
          String dbSchema = platformDbProperties.resolveTenantSchema(input.tenantCode());
          MigrateResult result = tenantFlywayMigrator.migrate(input.tenantCode(), dbSchema);
          log.info(
              "business Step 2 createTenantSchema OK: tenantCode={}, schema={}, migrations={}",
              input.tenantCode(),
              dbSchema,
              result == null ? 0 : result.migrationsExecuted);
          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              5,
              dbSchema,
              prev.esIndexPrefix(),
              prev.minioBucket(),
              prev.hatchetTenantKey(),
              prev.hatchetTenantUuid());
        });
  }

  @Step(
      actionId = "provision-business:createEsIndices",
      order = 3,
      readableId = "createEsIndices",
      parents = {"createTenantSchema"})
  public ProvisionStepOutput createEsIndices(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("createTenantSchema", ProvisionStepOutput.class);
    return runStep(
        3,
        6,
        input.requestId(),
        prev,
        () -> {
          esIndexProvisioner.createTenantIndices(input.tenantCode());
          log.info("business Step 3 createEsIndices OK: tenantCode={}", input.tenantCode());
          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              6,
              prev.dbSchema(),
              TENANT_SCHEMA_PREFIX + input.tenantCode(),
              prev.minioBucket(),
              prev.hatchetTenantKey(),
              prev.hatchetTenantUuid());
        });
  }

  @Step(
      actionId = "provision-business:createMinioBucket",
      order = 4,
      readableId = "createMinioBucket",
      parents = {"createEsIndices"})
  public ProvisionStepOutput createMinioBucket(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("createEsIndices", ProvisionStepOutput.class);
    return runStep(
        4,
        7,
        input.requestId(),
        prev,
        () -> {
          String bucket = bucketResolver.resolveBucketName(input.tenantCode());
          BucketInitializer initializer = bucketInitializerProvider.getIfAvailable();
          if (initializer == null) {
            throw new SystemException(
                PlatformErrorCode.MINIO_BUCKET_CREATE_FAILED,
                "MinIO not configured (wxcount.infra.minio.endpoint missing), cannot create"
                    + " tenant bucket: "
                    + bucket);
          }
          initializer.createBucket(bucket);
          log.info(
              "business Step 4 createMinioBucket OK: tenantCode={}, bucket={}",
              input.tenantCode(),
              bucket);
          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              7,
              prev.dbSchema(),
              prev.esIndexPrefix(),
              bucket,
              prev.hatchetTenantKey(),
              prev.hatchetTenantUuid());
        });
  }

  @Step(
      actionId = "provision-business:createHatchetTenant",
      order = 5,
      readableId = "createHatchetTenant",
      parents = {"createMinioBucket"})
  public ProvisionStepOutput createHatchetTenant(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("createMinioBucket", ProvisionStepOutput.class);
    return runStep(
        5,
        8,
        input.requestId(),
        prev,
        () -> {
          HatchetManagementClient managementClient =
              hatchetManagementClientProvider.getIfAvailable();
          if (managementClient == null) {
            throw new SystemException(
                PlatformErrorCode.HATCHET_TENANT_CREATE_FAILED,
                "business Step 5 requires the hatchet admin plane (wxcount.hatchet.rest-api-url"
                    + " + admin-email/admin-password not configured), cannot create tenant");
          }

          String tenantKey = platformDbProperties.resolveTenantSchema(input.tenantCode());
          String tenantUuid = managementClient.createTenantOrGetExisting(tenantKey, tenantKey);
          log.info(
              "business Step 5 createHatchetTenant OK: tenantCode={}, key={}, uuid={}",
              input.tenantCode(),
              tenantKey,
              tenantUuid);
          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              8,
              prev.dbSchema(),
              prev.esIndexPrefix(),
              prev.minioBucket(),
              tenantKey,
              tenantUuid);
        });
  }

  @Step(
      actionId = "provision-business:mintHatchetTokenAndAttachWorker",
      order = 6,
      readableId = "mintHatchetTokenAndAttachWorker",
      parents = {"createHatchetTenant"})
  public ProvisionStepOutput mintHatchetTokenAndAttachWorker(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("createHatchetTenant", ProvisionStepOutput.class);
    return runStep(
        6,
        9,
        input.requestId(),
        prev,
        () -> {

          HatchetManagementClient managementClient =
              hatchetManagementClientProvider.getIfAvailable();
          if (managementClient == null) {
            throw new SystemException(
                PlatformErrorCode.HATCHET_TENANT_CREATE_FAILED,
                "business Step 6 requires the hatchet admin plane (wxcount.hatchet.rest-api-url"
                    + " + admin-email/admin-password not configured), cannot mint token");
          }
          HatchetTenantWorkerManager workerManager =
              hatchetTenantWorkerManagerProvider.getIfAvailable();
          if (workerManager == null) {
            throw new SystemException(
                PlatformErrorCode.HATCHET_TENANT_CREATE_FAILED,
                "business Step 6 requires the HatchetTenantWorkerManager bean (depends on"
                    + " TenantAccessor + admin plane config), cannot attach worker");
          }

          String workerName = WORKER_NAME_PREFIX + input.tenantCode();
          String token = managementClient.mintToken(prev.hatchetTenantUuid(), workerName);
          log.info(
              "business Step 6 mintHatchetToken OK: tenantCode={}, workerName={}",
              input.tenantCode(),
              workerName);

          workerManager.attach(input.tenantCode(), prev.hatchetTenantUuid(), token);
          log.info(
              "business Step 6 attachWorker OK: tenantCode={}, workerName={}",
              input.tenantCode(),
              workerName);

          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              9,
              prev.dbSchema(),
              prev.esIndexPrefix(),
              prev.minioBucket(),
              prev.hatchetTenantKey(),
              prev.hatchetTenantUuid(),
              token);
        });
  }

  @Step(
      actionId = "provision-business:upsertInfraLocation",
      order = 7,
      readableId = "upsertInfraLocation",
      parents = {"mintHatchetTokenAndAttachWorker"})
  public ProvisionStepOutput upsertInfraLocation(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev =
        ctx.taskOutput("mintHatchetTokenAndAttachWorker", ProvisionStepOutput.class);
    return runStep(
        7,
        10,
        input.requestId(),
        prev,
        () -> {
          String redisPrefix = REDIS_PREFIX_TEMPLATE.formatted(input.tenantCode());
          TangkaInfraLocation infra =
              infraLocationRepository
                  .findById(input.tenantCode())
                  .orElseGet(TangkaInfraLocation::new);
          infra.setTenantId(input.tenantCode());
          infra.setDbSchema(prev.dbSchema());
          infra.setEsIndexPrefix(prev.esIndexPrefix());
          infra.setMinioBucket(prev.minioBucket());
          infra.setRedisPrefix(redisPrefix);
          infra.setHatchetTenantKey(prev.hatchetTenantKey());
          infra.setHatchetTenantId(prev.hatchetTenantUuid());
          infra.setHatchetToken(prev.hatchetToken());
          infraLocationRepository.save(infra);
          log.info("business Step 7 upsertInfraLocation OK: tenantCode={}", input.tenantCode());

          TenantDataSourceLookup lookup = tenantDataSourceLookupProvider.getIfAvailable();
          if (lookup != null) {
            lookup.reload();
            log.info("business Step 7 tenant routing reloaded: tenantCode={}", input.tenantCode());
          } else {
            log.info(
                "business Step 7 skip tenant routing reload (lookup absent): tenantCode={}",
                input.tenantCode());
          }
          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              10,
              prev.dbSchema(),
              prev.esIndexPrefix(),
              prev.minioBucket(),
              prev.hatchetTenantKey(),
              prev.hatchetTenantUuid(),
              prev.hatchetToken());
        });
  }

  @Step(
      actionId = "provision-business:provisionSysConfig",
      order = 8,
      readableId = "provisionSysConfig",
      parents = {"upsertInfraLocation"})
  public ProvisionStepOutput provisionSysConfig(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("upsertInfraLocation", ProvisionStepOutput.class);
    return runStep(
        8,
        11,
        input.requestId(),
        prev,
        () -> {
          tenantContext.setCurrentTenantCode(input.tenantCode());
          try {
            sysConfigProvisioningService.initFromPlatformDefault();
          } finally {
            tenantContext.clear();
          }
          log.info("business Step 8 provisionSysConfig OK: tenantCode={}", input.tenantCode());
          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              11,
              prev.dbSchema(),
              prev.esIndexPrefix(),
              prev.minioBucket(),
              prev.hatchetTenantKey(),
              prev.hatchetTenantUuid(),
              prev.hatchetToken());
        });
  }

  @Step(
      actionId = "provision-business:provisionQuotaAndComplete",
      order = 9,
      readableId = "provisionQuotaAndComplete",
      parents = {"provisionSysConfig"})
  public ProvisionStepOutput provisionQuotaAndComplete(StepContext ctx) {
    BusinessProvisionInput input = ctx.input(BusinessProvisionInput.class);
    ProvisionStepOutput prev = ctx.taskOutput("provisionSysConfig", ProvisionStepOutput.class);
    return runStep(
        9,
        12,
        input.requestId(),
        prev,
        () -> {
          if (input.quotaDefaults() != null && !input.quotaDefaults().isEmpty()) {
            tenantContext.setCurrentTenantCode(input.tenantCode());
            try {
              sysQuotaProvisioningService.applyDefaults(input.quotaDefaults());
            } finally {
              tenantContext.clear();
            }
          }
          log.info(
              "business Step 9 provisionQuotaAndComplete OK: tenantCode={}, quotaKeys={}",
              input.tenantCode(),
              input.quotaDefaults() == null ? 0 : input.quotaDefaults().size());
          provisioningService.updateProvisioningRequestStatus(
              input.requestId(), Status.COMPLETED, 12, null);
          return new ProvisionStepOutput(
              input.tenantCode(),
              null,
              12,
              prev.dbSchema(),
              prev.esIndexPrefix(),
              prev.minioBucket(),
              prev.hatchetTenantKey(),
              prev.hatchetTenantUuid(),
              prev.hatchetToken());
        });
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  @SuppressFBWarnings("THROWS_METHOD_THROWS_RUNTIMEEXCEPTION")
  private ProvisionStepOutput runStep(
      int stepNo,
      int progress,
      Long requestId,
      ProvisionStepOutput cumulativeOutput,
      StepAction action) {
    try {
      ProvisionStepOutput out = action.run();
      if (stepNo != 1 && stepNo != LAST_STEP && requestId != null) {
        provisioningService.updateProvisioningRequestStatus(
            requestId, Status.IN_PROGRESS, progress, null);
      }
      return out;
    } catch (RuntimeException e) {
      log.error(
          "business Step {} FAILED: requestId={}, error={}", stepNo, requestId, e.getMessage(), e);
      if (requestId != null) {

        if (cumulativeOutput != null) {
          rollbackStep(cumulativeOutput.tenantCode());
        } else {
          log.warn(
              "Rollback skipped: no cumulative output available for step={}, requestId={}",
              stepNo,
              requestId);
        }
        try {
          provisioningService.updateProvisioningRequestStatus(
              requestId, Status.FAILED, progress, e.getMessage());
        } catch (RuntimeException sup) {
          log.warn(
              "Failed to mark request FAILED: requestId={}, cause={}", requestId, sup.getMessage());
        }
      }
      throw e;
    }
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  private void rollbackStep(String tenantCode) {
    if (tenantCode == null) {
      return;
    }
    log.warn("business rollback started: tenantCode={}", tenantCode);

    try {
      infraLocationRepository.findById(tenantCode).ifPresent(infraLocationRepository::delete);
      log.info(
          "business rollback Step 7: deleted tangka_infra_location for tenantCode={}", tenantCode);
    } catch (Exception e) {
      log.warn(
          "business rollback Step 7 FAILED: tenantCode={}, error={}", tenantCode, e.getMessage());
    }

    try {
      hatchetTenantProvisioner.compensateRollback(tenantCode, TENANT_SCHEMA_PREFIX + tenantCode);
      log.info(
          "business rollback Step 5: compensated Hatchet tenant for tenantCode={}", tenantCode);
    } catch (Exception e) {
      log.warn(
          "business rollback Step 5 FAILED: tenantCode={}, error={}", tenantCode, e.getMessage());
    }

    try {
      BucketInitializer initializer = bucketInitializerProvider.getIfAvailable();
      if (initializer != null) {
        initializer.deleteBucket(bucketResolver.resolveBucketName(tenantCode));
        log.info("business rollback Step 4: deleted bucket for tenantCode={}", tenantCode);
      }
    } catch (Exception e) {
      log.warn(
          "business rollback Step 4 FAILED: tenantCode={}, error={}", tenantCode, e.getMessage());
    }

    try {
      esIndexProvisioner.deleteTenantIndices(tenantCode);
      log.info("business rollback Step 3: deleted ES indices for tenantCode={}", tenantCode);
    } catch (Exception e) {
      log.warn(
          "business rollback Step 3 FAILED: tenantCode={}, error={}", tenantCode, e.getMessage());
    }

    try {
      tenantFlywayMigrator.dropSchema(platformDbProperties.resolveTenantSchema(tenantCode));
      log.info("business rollback Step 2: dropped schema for tenantCode={}", tenantCode);
    } catch (Exception e) {
      log.warn(
          "business rollback Step 2 FAILED: tenantCode={}, error={}", tenantCode, e.getMessage());
    }

    try {
      iamBuiltinDataSeeder.delete(tenantCode);
      log.info(
          "business rollback identity comp: deleted iam seed rows for tenantCode={}", tenantCode);
    } catch (Exception e) {
      log.warn(
          "business rollback identity comp (iam seed) FAILED: tenantCode={}, error={}",
          tenantCode,
          e.getMessage());
    }
    try {
      pltTenantRepository
          .findByCode(tenantCode)
          .ifPresent(
              tenant -> {
                pltTenantRepository.delete(tenant);
                log.info(
                    "business rollback identity comp: deleted plt_tenant for tenantCode={}",
                    tenantCode);
              });
    } catch (Exception e) {
      log.warn(
          "business rollback identity comp (plt_tenant) FAILED: tenantCode={}, error={}",
          tenantCode,
          e.getMessage());
    }

    log.warn("business rollback completed: tenantCode={}", tenantCode);
  }

  @FunctionalInterface
  interface StepAction {
    ProvisionStepOutput run();
  }
}
