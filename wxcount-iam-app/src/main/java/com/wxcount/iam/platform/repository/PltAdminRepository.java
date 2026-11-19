/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltAdmin;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface PltAdminRepository extends JpaRepository<PltAdmin, Long> {

  Optional<PltAdmin> findByUsername(String username);

  Optional<PltAdmin> findByEmail(String email);

  boolean existsByUsername(String username);

  boolean existsByEmail(String email);

  @Transactional
  @Modifying
  @Query("UPDATE PltAdmin p SET p.lastLoginAt = :lastLoginAt WHERE p.id = :id")
  int updateLastLoginAt(@Param("id") Long id, @Param("lastLoginAt") OffsetDateTime lastLoginAt);
}
