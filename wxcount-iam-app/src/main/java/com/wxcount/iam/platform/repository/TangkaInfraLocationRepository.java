/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.repository;

import com.wxcount.iam.platform.entity.TangkaInfraLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TangkaInfraLocationRepository extends JpaRepository<TangkaInfraLocation, String> {}
