/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IdpSigningKey;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IdpSigningKeyRepository extends JpaRepository<IdpSigningKey, String> {

  List<IdpSigningKey> findByRetiredAtIsNullOrRetiredAtAfterOrderByCreatedAtAsc(
      OffsetDateTime cutoff);

  List<IdpSigningKey> findByRetiredAtIsNull();
}
