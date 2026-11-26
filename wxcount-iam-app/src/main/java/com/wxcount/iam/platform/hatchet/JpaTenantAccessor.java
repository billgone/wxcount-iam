/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.hatchet;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.hatchet.TenantAccessor;
import com.wxcount.iam.platform.entity.PltTenant;
import com.wxcount.iam.platform.entity.TangkaInfraLocation;
import com.wxcount.iam.platform.repository.PltTenantRepository;
import com.wxcount.iam.platform.repository.TangkaInfraLocationRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
    prefix = "wxcount.tenant.routing",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
public class JpaTenantAccessor implements TenantAccessor {

  private final PltTenantRepository pltTenantRepository;
  private final TangkaInfraLocationRepository infraLocationRepository;

  public JpaTenantAccessor(
      PltTenantRepository pltTenantRepository,
      TangkaInfraLocationRepository infraLocationRepository) {
    this.pltTenantRepository = pltTenantRepository;
    this.infraLocationRepository = infraLocationRepository;
  }

  @Override
  public List<TenantInfo> findActiveTenants() {

    Map<String, TangkaInfraLocation> infraByCode =
        infraLocationRepository.findAll().stream()
            .collect(Collectors.toMap(TangkaInfraLocation::getTenantId, Function.identity()));
    return pltTenantRepository.findByStatus("active").stream()
        .filter(tenant -> infraByCode.containsKey(tenant.getCode()))
        .map(tenant -> toInfo(tenant, infraByCode.get(tenant.getCode())))
        .toList();
  }

  @Override
  public Optional<TenantInfo> findByCode(String code) {

    return pltTenantRepository
        .findByCode(code)
        .map(tenant -> toInfo(tenant, infraLocationRepository.findById(code).orElse(null)));
  }

  @Override
  public void updateHatchetCredentials(String code, String hatchetTenantId, String hatchetToken) {
    PltTenant tenant =
        pltTenantRepository
            .findByCode(code)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        SystemErrorCode.RESOURCE_NOT_FOUND,
                        "updateHatchetCredentials: tenant not found by code: " + code));
    TangkaInfraLocation infra =
        infraLocationRepository
            .findById(code)
            .orElseThrow(
                () ->
                    new NotFoundException(
                        SystemErrorCode.RESOURCE_NOT_FOUND,
                        "updateHatchetCredentials: tangka_infra_location row not found by"
                            + " tenant_id: "
                            + code
                            + " (plt_tenant.code="
                            + tenant.getCode()
                            + ", business stage incomplete?)"));
    infra.setHatchetTenantId(hatchetTenantId);
    infra.setHatchetToken(hatchetToken);
    infraLocationRepository.save(infra);
  }

  private static TenantInfo toInfo(PltTenant tenant, TangkaInfraLocation infra) {
    return new TenantInfo(
        tenant.getCode(),
        tenant.getName(),
        tenant.getStatus(),
        infra != null ? infra.getHatchetTenantId() : null,
        infra != null ? infra.getHatchetToken() : null);
  }
}
