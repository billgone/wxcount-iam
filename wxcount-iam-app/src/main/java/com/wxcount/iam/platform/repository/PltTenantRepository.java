/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltTenant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PltTenantRepository extends JpaRepository<PltTenant, Long> {

  Optional<PltTenant> findByCode(String code);

  List<PltTenant> findByStatus(String status);

  boolean existsByCode(String code);
}
