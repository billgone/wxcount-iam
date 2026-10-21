/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.workflow;

import com.wxcount.framework.infra.flyway.TenantFlywayMigrator;
import com.wxcount.framework.infra.minio.BucketInitializer;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.hatchet.HatchetManagementClient;
import com.wxcount.hatchet.HatchetTenantWorkerManager;
import com.wxcount.hatchet.sdk.Action;
import com.wxcount.hatchet.sdk.PojoStructMapper;
import com.wxcount.hatchet.sdk.StepContext;
import com.wxcount.iam.platform.config.PlatformDbProperties;
import com.wxcount.iam.platform.dto.BusinessProvisionInput;
import com.wxcount.iam.platform.dto.ProvisionStepOutput;
import com.wxcount.iam.platform.entity.PltProvisioningRequest.Status;
import com.wxcount.iam.platform.entity.TangkaInfraLocation;
import com.wxcount.iam.platform.provisioner.EsIndexProvisioner;
import com.wxcount.iam.platform.provisioner.HatchetTenantProvisioner;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.repository.TangkaInfraLocationRepository;
import com.wxcount.iam.platform.seed.IamBuiltinDataSeeder;
import com.wxcount.iam.platform.service.ProvisioningService;
import com.wxcount.iam.platform.service.SysConfigProvisioningService;
import com.wxcount.iam.platform.service.SysQuotaProvisioningService;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.flywaydb.core.api.output.MigrateResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.beans.factory.ObjectProvider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BusinessProvisionWorkflowTest {

  private static final String TENANT_CODE = "guolian";
  private static final Long REQUEST_ID = 42L;
  private static final String HATCHET_TENANT_UUID = "uuid-12345678-1234-1234-1234-123456789abc";
  private static final String MINTED_TOKEN = "jwt-token-for-testing";

  private final PojoStructMapper mapper = new PojoStructMapper();

  private ProvisioningService provisioningService;
  private TenantFlywayMigrator tenantFlywayMigrator;
  private IamBuiltinDataSeeder iamBuiltinDataSeeder;
  private EsIndexProvisioner esIndexProvisioner;
  private BucketInitializer bucketInitializer;
  private final ObjectProvider<BucketInitializer> bucketInitializerProvider =
      mock(ObjectProvider.class);
  private HatchetTenantProvisioner hatchetTenantProvisioner;
  private TangkaInfraLocationRepository infraLocationRepository;
  private PltTenantRepository pltTenantRepository;
  private SysConfigProvisioningService sysConfigProvisioningService;
  private SysQuotaProvisioningService sysQuotaProvisioningService;
  private TenantContext tenantContext;

  private final com.wxcount.framework.tenant.resource.BucketResolver bucketResolver =
      new com.wxcount.framework.tenant.resource.BucketResolver(
          null, new com.wxcount.framework.infra.minio.MinioProperties());
  private HatchetManagementClient hatchetManagementClient;
  private HatchetTenantWorkerManager hatchetTenantWorkerManager;

  @SuppressWarnings("unchecked")
  private final ObjectProvider<HatchetManagementClient> hatchetManagementClientProvider =
      mock(ObjectProvider.class);

  @SuppressWarnings("unchecked")
  private final ObjectProvider<HatchetTenantWorkerManager> hatchetTenantWorkerManagerProvider =
      mock(ObjectProvider.class);

  @SuppressWarnings("unchecked")
  private final ObjectProvider<com.wxcount.framework.tenant.routing.TenantDataSourceLookup>
      tenantDataSourceLookupProvider = mock(ObjectProvider.class);

  private com.wxcount.framework.tenant.routing.TenantDataSourceLookup tenantDataSourceLookup;

  private BusinessProvisionWorkflow workflow;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    provisioningService = mock(ProvisioningService.class);
    tenantFlywayMigrator = mock(TenantFlywayMigrator.class);
    iamBuiltinDataSeeder = mock(IamBuiltinDataSeeder.class);
    esIndexProvisioner = mock(EsIndexProvisioner.class);
    bucketInitializer = mock(BucketInitializer.class);
    when(bucketInitializerProvider.getIfAvailable()).thenReturn(bucketInitializer);
    hatchetTenantProvisioner = mock(HatchetTenantProvisioner.class);
    infraLocationRepository = mock(TangkaInfraLocationRepository.class);
    pltTenantRepository = mock(PltTenantRepository.class);
    sysConfigProvisioningService = mock(SysConfigProvisioningService.class);
    sysQuotaProvisioningService = mock(SysQuotaProvisioningService.class);
    tenantContext = mock(TenantContext.class);
    hatchetManagementClient = mock(HatchetManagementClient.class);
    hatchetTenantWorkerManager = mock(HatchetTenantWorkerManager.class);
    when(hatchetManagementClientProvider.getIfAvailable()).thenReturn(hatchetManagementClient);
    when(hatchetTenantWorkerManagerProvider.getIfAvailable())
        .thenReturn(hatchetTenantWorkerManager);
    tenantDataSourceLookup =
        mock(com.wxcount.framework.tenant.routing.TenantDataSourceLookup.class);
    when(tenantDataSourceLookupProvider.getIfAvailable()).thenReturn(tenantDataSourceLookup);
    workflow =
        new BusinessProvisionWorkflow(
            provisioningService,
            tenantFlywayMigrator,
            esIndexProvisioner,
            bucketInitializerProvider,
            hatchetTenantProvisioner,
            infraLocationRepository,
            pltTenantRepository,
            iamBuiltinDataSeeder,
            sysConfigProvisioningService,
            sysQuotaProvisioningService,
            tenantContext,
            bucketResolver,
            hatchetManagementClientProvider,
            hatchetTenantWorkerManagerProvider,
            tenantDataSourceLookupProvider,

            new PlatformDbProperties());
  }

  private BusinessProvisionInput input() {
    return new BusinessProvisionInput(TENANT_CODE, REQUEST_ID, Map.of("max_users", "50"));
  }

  private StepContext ctxStep1() {
    String payload = mapper.toJson(input());
    Action action = new Action("provision-business:markInProgress", "run-1", "task-1", payload);
    return new StepContext(action, mapper, new HashMap<>(), new HashMap<>());
  }

  private StepContext ctxStep(int order, String parentId, ProvisionStepOutput parentOutput) {
    String inputJson = mapper.toJson(input());
    HashMap<String, String> parents = new HashMap<>();
    parents.put(parentId, mapper.toJson(parentOutput));
    Action action = new Action("provision-business:step" + order, "run-1", "task-1", inputJson);
    return new StepContext(action, mapper, new HashMap<>(), parents);
  }

  private ProvisionStepOutput step5Output() {
    return new ProvisionStepOutput(
        TENANT_CODE,
        null,
        8,
        "tenant_" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        "tenant-" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        HATCHET_TENANT_UUID);
  }

  private ProvisionStepOutput step6Output() {
    return new ProvisionStepOutput(
        TENANT_CODE,
        null,
        9,
        "tenant_" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        "tenant-" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        HATCHET_TENANT_UUID,
        MINTED_TOKEN);
  }

  @Test
  @DisplayName("Step 1 markInProgress: IN_PROGRESS + 进度 4（身份段 1-3 之后续写）")
  void step1_marksInProgressProgress4() {
    ProvisionStepOutput out = workflow.markInProgress(ctxStep1());

    assertThat(out.currentStep()).isEqualTo(4);
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.IN_PROGRESS), eq(4), eq(null));
  }

  @Test
  @DisplayName("Step 2 createTenantSchema: migrate 调用 + 不再做身份种子（种子已上移身份段）")
  void step2_migrates_withoutIdentitySeed() {
    when(tenantFlywayMigrator.migrate(eq(TENANT_CODE), eq("tenant_" + TENANT_CODE)))
        .thenReturn(new MigrateResult());

    ProvisionStepOutput out =
        workflow.createTenantSchema(
            ctxStep(
                2,
                "markInProgress",
                new ProvisionStepOutput(TENANT_CODE, null, 4, null, null, null, null)));

    assertThat(out.dbSchema()).isEqualTo("tenant_" + TENANT_CODE);
    assertThat(out.currentStep()).isEqualTo(5);
    verify(tenantFlywayMigrator).migrate(TENANT_CODE, "tenant_" + TENANT_CODE);
    verify(iamBuiltinDataSeeder, never()).seed(anyString());
  }

  @Test
  @DisplayName("Step 3 失败回滚: 业务段产物 + 身份段产物连带清理（schema DROP + seed 删 + plt_tenant 删）")
  void step3_failure_rollsBackBusinessAndIdentityArtifacts() {
    when(tenantFlywayMigrator.migrate(anyString(), anyString())).thenReturn(new MigrateResult());
    doThrow(new RuntimeException("ES unavailable"))
        .when(esIndexProvisioner)
        .createTenantIndices(anyString());

    StepContext ctx = ctxStep(3, "createTenantSchema", workflowStep2Output());

    assertThatThrownBy(() -> workflow.createEsIndices(ctx))
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("ES unavailable");

    verify(tenantFlywayMigrator).dropSchema("tenant_" + TENANT_CODE);
    verify(iamBuiltinDataSeeder).delete(TENANT_CODE);
    verify(pltTenantRepository).findByCode(TENANT_CODE);
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(6), anyString());
  }

  private ProvisionStepOutput workflowStep2Output() {
    return new ProvisionStepOutput(TENANT_CODE, null, 5, "tenant_" + TENANT_CODE, null, null, null);
  }

  @Test
  @DisplayName("Step 4 createMinioBucket: bucket=tenant-<code>（BucketResolver 单一源）")
  void step4_createsBucket() {
    ProvisionStepOutput out =
        workflow.createMinioBucket(
            ctxStep(
                4,
                "createEsIndices",
                new ProvisionStepOutput(
                    TENANT_CODE,
                    null,
                    6,
                    "tenant_" + TENANT_CODE,
                    "tenant_" + TENANT_CODE,
                    null,
                    null)));

    assertThat(out.minioBucket()).isEqualTo("tenant-" + TENANT_CODE);
    verify(bucketInitializer).createBucket("tenant-" + TENANT_CODE);
  }

  @Test
  @DisplayName("Step 4 createMinioBucket: MinIO 未配置 → SystemException + FAILED")
  void step4_minioMissing_failsFast() {
    when(bucketInitializerProvider.getIfAvailable()).thenReturn(null);

    StepContext ctx =
        ctxStep(
            4,
            "createEsIndices",
            new ProvisionStepOutput(
                TENANT_CODE,
                null,
                6,
                "tenant_" + TENANT_CODE,
                "tenant_" + TENANT_CODE,
                null,
                null));

    assertThatThrownBy(() -> workflow.createMinioBucket(ctx))
        .isInstanceOf(com.wxcount.common.exception.SystemException.class);

    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(7), anyString());
  }

  @Test
  @DisplayName("Step 5 createHatchetTenant: slug 与 dbSchema 同源 + uuid 透传")
  void step5_createsHatchetTenant() {
    when(hatchetManagementClient.createTenantOrGetExisting(
            "tenant_" + TENANT_CODE, "tenant_" + TENANT_CODE))
        .thenReturn(HATCHET_TENANT_UUID);

    ProvisionStepOutput out =
        workflow.createHatchetTenant(
            ctxStep(
                5,
                "createMinioBucket",
                new ProvisionStepOutput(
                    TENANT_CODE,
                    null,
                    7,
                    "tenant_" + TENANT_CODE,
                    "tenant_" + TENANT_CODE,
                    "tenant-" + TENANT_CODE,
                    null)));

    assertThat(out.hatchetTenantKey()).isEqualTo("tenant_" + TENANT_CODE);
    assertThat(out.hatchetTenantUuid()).isEqualTo(HATCHET_TENANT_UUID);
  }

  @Test
  @DisplayName("Step 6: mint→attach 序列；不再回写 plt_tenant（token 进 step output）")
  void step6_mintsAndAttaches_withoutPltTenantWrite() {
    when(hatchetManagementClient.mintToken(HATCHET_TENANT_UUID, "tangka-worker-" + TENANT_CODE))
        .thenReturn(MINTED_TOKEN);

    ProvisionStepOutput out =
        workflow.mintHatchetTokenAndAttachWorker(ctxStep(6, "createHatchetTenant", step5Output()));

    assertThat(out.hatchetToken()).isEqualTo(MINTED_TOKEN);
    InOrder inOrder = inOrder(hatchetManagementClient, hatchetTenantWorkerManager);
    inOrder
        .verify(hatchetManagementClient)
        .mintToken(HATCHET_TENANT_UUID, "tangka-worker-" + TENANT_CODE);
    inOrder
        .verify(hatchetTenantWorkerManager)
        .attach(TENANT_CODE, HATCHET_TENANT_UUID, MINTED_TOKEN);
    verify(pltTenantRepository, never()).save(any());
    verify(pltTenantRepository, never()).findByCode(anyString());
  }

  @Test
  @DisplayName("Step 6 mint 失败: 标 FAILED")
  void step6_mintFailure_marksFailed() {
    when(hatchetManagementClient.mintToken(anyString(), anyString()))
        .thenThrow(new RuntimeException("hatchet management API unavailable"));

    StepContext ctx = ctxStep(6, "createHatchetTenant", step5Output());

    assertThatThrownBy(() -> workflow.mintHatchetTokenAndAttachWorker(ctx))
        .hasMessageContaining("hatchet management API unavailable");

    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(9), anyString());
  }

  @Test
  @DisplayName("Step 7 upsertInfraLocation: 七列全写 tangka_infra_location + 路由 reload")
  void step7_upsertsInfraLocation_andReloadsRouting() {
    when(infraLocationRepository.findById(TENANT_CODE)).thenReturn(Optional.empty());

    ProvisionStepOutput out =
        workflow.upsertInfraLocation(ctxStep(7, "mintHatchetTokenAndAttachWorker", step6Output()));

    ArgumentCaptor<TangkaInfraLocation> captor = ArgumentCaptor.forClass(TangkaInfraLocation.class);
    verify(infraLocationRepository).save(captor.capture());
    TangkaInfraLocation saved = captor.getValue();
    assertThat(saved.getTenantId()).isEqualTo(TENANT_CODE);
    assertThat(saved.getDbSchema()).isEqualTo("tenant_" + TENANT_CODE);
    assertThat(saved.getEsIndexPrefix()).isEqualTo("tenant_" + TENANT_CODE);
    assertThat(saved.getMinioBucket()).isEqualTo("tenant-" + TENANT_CODE);
    assertThat(saved.getRedisPrefix()).isEqualTo("t:" + TENANT_CODE + ":");
    assertThat(saved.getHatchetTenantKey()).isEqualTo("tenant_" + TENANT_CODE);
    assertThat(saved.getHatchetTenantId()).isEqualTo(HATCHET_TENANT_UUID);
    assertThat(saved.getHatchetToken()).isEqualTo(MINTED_TOKEN);
    verify(tenantDataSourceLookup).reload();
    assertThat(out.currentStep()).isEqualTo(10);
  }

  @Test
  @DisplayName("Step 8 provisionSysConfig: TenantContext set/clear + facade 复制")
  void step8_copiesSysConfig_withTenantContext() {
    workflow.provisionSysConfig(ctxStep(8, "upsertInfraLocation", step7Output()));

    InOrder inOrder = inOrder(tenantContext, sysConfigProvisioningService);
    inOrder.verify(tenantContext).setCurrentTenantCode(TENANT_CODE);
    inOrder.verify(sysConfigProvisioningService).initFromPlatformDefault();
    inOrder.verify(tenantContext).clear();
  }

  private ProvisionStepOutput step7Output() {
    return new ProvisionStepOutput(
        TENANT_CODE,
        null,
        10,
        "tenant_" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        "tenant-" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        HATCHET_TENANT_UUID,
        MINTED_TOKEN);
  }

  @Test
  @DisplayName("Step 9: quotaDefaults 应用到 sys_quota + 标 COMPLETED")
  void step9_appliesQuotaAndCompletes() {
    workflow.provisionQuotaAndComplete(ctxStep(9, "provisionSysConfig", step8Output()));

    verify(sysQuotaProvisioningService).applyDefaults(Map.of("max_users", "50"));
    InOrder inOrder = inOrder(tenantContext, sysQuotaProvisioningService);
    inOrder.verify(tenantContext).setCurrentTenantCode(TENANT_CODE);
    inOrder.verify(sysQuotaProvisioningService).applyDefaults(any());
    inOrder.verify(tenantContext).clear();
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.COMPLETED), eq(12), eq(null));
  }

  private ProvisionStepOutput step8Output() {
    return new ProvisionStepOutput(
        TENANT_CODE,
        null,
        11,
        "tenant_" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        "tenant-" + TENANT_CODE,
        "tenant_" + TENANT_CODE,
        HATCHET_TENANT_UUID,
        MINTED_TOKEN);
  }

  @Test
  @DisplayName("Step 9 quotaDefaults 空: 跳过应用（Flyway V001.003 默认兜底）仍标 COMPLETED")
  void step9_emptyQuota_skipsApplyStillCompletes() {
    BusinessProvisionInput emptyQuotaInput =
        new BusinessProvisionInput(TENANT_CODE, REQUEST_ID, Map.of());
    String inputJson = mapper.toJson(emptyQuotaInput);
    HashMap<String, String> parents = new HashMap<>();
    parents.put("provisionSysConfig", mapper.toJson(step8Output()));
    StepContext ctx =
        new StepContext(
            new Action("provision-business:step9", "run-1", "task-1", inputJson),
            mapper,
            new HashMap<>(),
            parents);

    workflow.provisionQuotaAndComplete(ctx);

    verify(sysQuotaProvisioningService, never()).applyDefaults(any());
    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.COMPLETED), eq(12), eq(null));
  }

  @Test
  @DisplayName("Step 9 失败: 标 FAILED（末步失败同样进补偿）")
  void step9_failure_marksFailed() {
    doThrow(new RuntimeException("quota apply failed"))
        .when(sysQuotaProvisioningService)
        .applyDefaults(any());

    StepContext ctx = ctxStep(9, "provisionSysConfig", step8Output());

    assertThatThrownBy(() -> workflow.provisionQuotaAndComplete(ctx))
        .hasMessageContaining("quota apply failed");

    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.FAILED), eq(12), anyString());
  }

  @Test
  @DisplayName("进度号全局序：中间步 runStep 以全局 progress 推进 IN_PROGRESS（如 step8 → 11）")
  void middleStep_advancesGlobalProgress() {
    workflow.provisionSysConfig(ctxStep(8, "upsertInfraLocation", step7Output()));

    verify(provisioningService)
        .updateProvisioningRequestStatus(eq(REQUEST_ID), eq(Status.IN_PROGRESS), eq(11), eq(null));
    verify(provisioningService, never())
        .updateProvisioningRequestStatus(any(), eq(Status.COMPLETED), anyInt(), any());
  }
}
