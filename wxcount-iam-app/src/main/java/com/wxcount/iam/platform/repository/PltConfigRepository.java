/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.PltConfig;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PltConfigRepository extends JpaRepository<PltConfig, Long> {

  Optional<PltConfig> findByConfigKey(String configKey);

  boolean existsByConfigKey(String configKey);
}
