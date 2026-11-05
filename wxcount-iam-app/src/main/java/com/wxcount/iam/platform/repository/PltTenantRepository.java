/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltTenant;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PltTenantRepository extends JpaRepository<PltTenant, Long> {

  Optional<PltTenant> findByCode(String code);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select t from PltTenant t where t.code = :code")
  Optional<PltTenant> findForUpdate(@Param("code") String code);

  List<PltTenant> findByStatus(String status);

  boolean existsByCode(String code);
}
