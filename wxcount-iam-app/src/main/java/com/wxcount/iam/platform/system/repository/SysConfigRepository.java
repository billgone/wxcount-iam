/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.system.repository;

import com.wxcount.iam.platform.system.entity.SysConfig;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SysConfigRepository extends JpaRepository<SysConfig, Long> {

  Optional<SysConfig> findByConfigKey(String configKey);

  boolean existsByConfigKey(String configKey);

  List<SysConfig> findAllBySource(String source);
}
