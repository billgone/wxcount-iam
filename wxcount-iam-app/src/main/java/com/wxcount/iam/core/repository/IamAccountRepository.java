/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.repository;

import com.wxcount.iam.core.entity.IamAccount;
import com.wxcount.iam.sdk.enums.AccountType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IamAccountRepository extends JpaRepository<IamAccount, String> {

  Optional<IamAccount> findByTenantIdAndAccountTypeAndIdentifier(
      String tenantId, AccountType accountType, String identifier);

  @Query(
      "SELECT a FROM IamAccount a JOIN FETCH a.user"
          + " WHERE a.tenantId = :tenantId AND a.accountType = :accountType AND a.identifier = :identifier")
  Optional<IamAccount> findWithUserByTenantIdAndAccountTypeAndIdentifier(
      @Param("tenantId") String tenantId,
      @Param("accountType") AccountType accountType,
      @Param("identifier") String identifier);

  List<IamAccount> findByTenantIdAndUserId(String tenantId, String userId);

  boolean existsByTenantIdAndAccountTypeAndIdentifier(
      String tenantId, AccountType accountType, String identifier);
}
