/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltAdmin;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PltAdminRepository extends JpaRepository<PltAdmin, Long> {

  Optional<PltAdmin> findByUsername(String username);

  Optional<PltAdmin> findByEmail(String email);

  List<PltAdmin> findByRoleAndStatus(String role, String status);

  boolean existsByUsername(String username);

  boolean existsByEmail(String email);
}
