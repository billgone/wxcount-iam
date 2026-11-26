/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.hatchet;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.hatchet.TenantAccessor;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.entity.TangkaInfraLocation;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.repository.TangkaInfraLocationRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JpaTenantAccessorTest {

  @Mock private PltTenantRepository pltTenantRepository;

  @Mock private TangkaInfraLocationRepository infraLocationRepository;

  private JpaTenantAccessor accessor;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    accessor = new JpaTenantAccessor(pltTenantRepository, infraLocationRepository);
  }

  @Test
  @DisplayName("findActiveTenants: 返回活跃租户（身份 + 五件套合并）列表")
  void findActiveTenants_returnsActiveTenants() {
    PltTenant t1 = createTenant("yuncui", "Yuncui");
    PltTenant t2 = createTenant("another", "Another");
    when(pltTenantRepository.findByStatus("active")).thenReturn(List.of(t1, t2));
    when(infraLocationRepository.findAll())
        .thenReturn(
            List.of(createInfra("yuncui", "ht1", "tok1"), createInfra("another", "ht2", "tok2")));

    List<TenantAccessor.TenantInfo> result = accessor.findActiveTenants();

    assertEquals(2, result.size());
    assertEquals("yuncui", result.get(0).code());
    assertEquals("Yuncui", result.get(0).name());
    assertEquals("ht1", result.get(0).hatchetTenantId());
    assertEquals("tok1", result.get(0).hatchetToken());
    assertEquals("another", result.get(1).code());
  }

  @Test
  @DisplayName("findActiveTenants: 五件套行缺失（provision 中途）的租户不可见（内连接语义）")
  void findActiveTenants_skipsTenantsWithoutInfraRow() {
    PltTenant midProvision = createTenant("wip", "Wip");
    PltTenant ready = createTenant("ready", "Ready");
    when(pltTenantRepository.findByStatus("active")).thenReturn(List.of(midProvision, ready));
    when(infraLocationRepository.findAll())
        .thenReturn(List.of(createInfra("ready", "ht2", "tok2")));

    List<TenantAccessor.TenantInfo> result = accessor.findActiveTenants();

    assertEquals(1, result.size());
    assertEquals("ready", result.get(0).code());
  }

  @Test
  @DisplayName("findActiveTenants: 无活跃租户 → 返回空列表")
  void findActiveTenants_empty() {
    when(pltTenantRepository.findByStatus("active")).thenReturn(List.of());

    List<TenantAccessor.TenantInfo> result = accessor.findActiveTenants();

    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("findByCode: 存在（含五件套行）→ 返回 TenantInfo")
  void findByCode_found() {
    when(pltTenantRepository.findByCode("yuncui"))
        .thenReturn(Optional.of(createTenant("yuncui", "Yuncui")));
    when(infraLocationRepository.findById("yuncui"))
        .thenReturn(Optional.of(createInfra("yuncui", "ht1", "tok1")));

    Optional<TenantAccessor.TenantInfo> result = accessor.findByCode("yuncui");

    assertTrue(result.isPresent());
    assertEquals("yuncui", result.get().code());
    assertEquals("ht1", result.get().hatchetTenantId());
    assertEquals("tok1", result.get().hatchetToken());
  }

  @Test
  @DisplayName("findByCode: 五件套行缺失 → uuid/token 为 null（消费方按 missing-token fail-fast）")
  void findByCode_withoutInfraRow_nullCredentials() {
    when(pltTenantRepository.findByCode("yuncui"))
        .thenReturn(Optional.of(createTenant("yuncui", "Yuncui")));
    when(infraLocationRepository.findById("yuncui")).thenReturn(Optional.empty());

    Optional<TenantAccessor.TenantInfo> result = accessor.findByCode("yuncui");

    assertTrue(result.isPresent());
    assertNull(result.get().hatchetTenantId());
    assertNull(result.get().hatchetToken());
  }

  @Test
  @DisplayName("findByCode: 不存在 → 返回 Optional.empty()")
  void findByCode_notFound() {
    when(pltTenantRepository.findByCode("unknown")).thenReturn(Optional.empty());

    Optional<TenantAccessor.TenantInfo> result = accessor.findByCode("unknown");

    assertFalse(result.isPresent());
  }

  @Test
  @DisplayName("updateHatchetCredentials: 成功 → 更新 tangka_infra_location 两列并保存")
  void updateHatchetCredentials_success() {
    TangkaInfraLocation infra = createInfra("yuncui", null, null);
    when(pltTenantRepository.findByCode("yuncui"))
        .thenReturn(Optional.of(createTenant("yuncui", "Yuncui")));
    when(infraLocationRepository.findById("yuncui")).thenReturn(Optional.of(infra));

    accessor.updateHatchetCredentials("yuncui", "new-ht-id", "new-token");

    assertEquals("new-ht-id", infra.getHatchetTenantId());
    assertEquals("new-token", infra.getHatchetToken());
    verify(infraLocationRepository).save(infra);
  }

  @Test
  @DisplayName("updateHatchetCredentials: 租户不存在 → NotFoundException")
  void updateHatchetCredentials_notFound() {
    when(pltTenantRepository.findByCode("unknown")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(
            NotFoundException.class,
            () -> accessor.updateHatchetCredentials("unknown", "ht", "tok"));
    assertTrue(ex.getMessage().contains("unknown"));

    verifyNoInteractions(infraLocationRepository);
  }

  @Test
  @DisplayName("updateHatchetCredentials: 五件套行缺失（provision 未完成）→ NotFoundException")
  void updateHatchetCredentials_infraRowMissing() {
    when(pltTenantRepository.findByCode("yuncui"))
        .thenReturn(Optional.of(createTenant("yuncui", "Yuncui")));
    when(infraLocationRepository.findById("yuncui")).thenReturn(Optional.empty());

    NotFoundException ex =
        assertThrows(
            NotFoundException.class,
            () -> accessor.updateHatchetCredentials("yuncui", "ht", "tok"));
    assertTrue(ex.getMessage().contains("tangka_infra_location"));

    verify(infraLocationRepository).findById("yuncui");
    verifyNoMoreInteractions(infraLocationRepository);
  }

  private PltTenant createTenant(String code, String name) {
    PltTenant tenant = new PltTenant();
    tenant.setCode(code);
    tenant.setName(name);
    tenant.setStatus("active");
    return tenant;
  }

  private TangkaInfraLocation createInfra(String tenantId, String hatchetId, String token) {
    TangkaInfraLocation infra = new TangkaInfraLocation();
    infra.setTenantId(tenantId);
    infra.setDbSchema("tenant_" + tenantId);
    infra.setEsIndexPrefix("tenant_" + tenantId);
    infra.setMinioBucket("tenant-" + tenantId);
    infra.setRedisPrefix("t:" + tenantId + ":");
    infra.setHatchetTenantKey("tenant_" + tenantId);
    infra.setHatchetTenantId(hatchetId);
    infra.setHatchetToken(token);
    return infra;
  }
}
