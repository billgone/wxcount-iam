/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltAuditLog;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PltAuditLogRepository extends JpaRepository<PltAuditLog, Long> {

  List<PltAuditLog> findByTenantCodeOrderByCreatedAtDesc(String tenantCode, Pageable pageable);

  List<PltAuditLog> findByActorAdminIdOrderByCreatedAtDesc(Long actorAdminId, Pageable pageable);

  List<PltAuditLog> findByCreatedAtBetweenOrderByCreatedAtDesc(
      OffsetDateTime from, OffsetDateTime to, Pageable pageable);
}
