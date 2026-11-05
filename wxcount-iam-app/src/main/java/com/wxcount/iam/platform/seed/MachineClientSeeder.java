/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.seed;

import com.wxcount.common.misc.NanoIdGenerator;
import com.wxcount.iam.core.oauth2.as.IdpClientSeed;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@Profile({"dev", "e2e", "bench"})
public class MachineClientSeeder {

  private final IdpClientSeed idpClientSeed;

  private final RegisteredClientRepository registeredClientRepository;

  private final DataSource sharedDataSource;

  private final JdbcTemplate jdbc;

  private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

  public MachineClientSeeder(
      IdpClientSeed idpClientSeed,
      RegisteredClientRepository registeredClientRepository,
      @Qualifier("sharedDataSource") DataSource sharedDataSource) {
    this.idpClientSeed = idpClientSeed;
    this.registeredClientRepository = registeredClientRepository;
    this.sharedDataSource = sharedDataSource;
    this.jdbc = new JdbcTemplate(sharedDataSource);
  }

  public void seed(String tenantCode) {
    RegisteredClient client = idpClientSeed.machineClientFor(tenantCode);
    String clientId = client.getClientId();

    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCommit() {
              saveRegisteredClientOutsideSharedTx(client);
            }
          });
    } else {
      saveRegisteredClientOutsideSharedTx(client);
    }

    jdbc.update(
        "INSERT INTO "
            + "iam_oauth2_client(id, tenant_id, client_id, client_secret_hash, client_name, scopes,"
            + " status, owner_team_id)"
            + " VALUES (?, ?, ?, ?, ?, '[\"read\",\"write\"]'::jsonb, 'active',"
            + " (SELECT id FROM iam_team WHERE tenant_id = ? AND code = 'root'"
            + " AND deleted_at IS NULL))"
            + " ON CONFLICT (tenant_id, client_id) WHERE deleted_at IS NULL DO NOTHING",
        NanoIdGenerator.next(),
        tenantCode,
        clientId,
        bcrypt.encode(IdpClientSeed.TANGKA_SERVICE_SECRET),
        clientId + " (builtin machine)",
        tenantCode);

    jdbc.update(
        "INSERT INTO "
            + "iam_acl_entry(id, tenant_id, scope_resource_type, scope_resource_id, resource_type,"
            + " resource_id, subject_type, subject_id, role_id, is_denied)"
            + " SELECT ?, ?, 'NONE', '0', 'IAM_TEAM', t.id, 'CLIENT', c.id, r.id, FALSE"
            + " FROM iam_team t, iam_role r, iam_oauth2_client c"
            + " WHERE t.tenant_id = ? AND t.code = 'root' AND t.deleted_at IS NULL"
            + " AND r.tenant_id = ? AND r.code = 'tenant_admin_role' AND r.deleted_at IS NULL"
            + " AND c.tenant_id = ? AND c.client_id = ? AND c.deleted_at IS NULL"
            + " ON CONFLICT (tenant_id, scope_resource_type, scope_resource_id, resource_type,"
            + " resource_id, subject_type, subject_id) WHERE deleted_at IS NULL DO NOTHING",
        NanoIdGenerator.next(),
        tenantCode,
        tenantCode,
        tenantCode,
        tenantCode,
        clientId);
    log.info(
        "[machine-client-seed] ensured machine client trio for tenant {} (clientId={})",
        tenantCode,
        clientId);
  }

  private void saveRegisteredClientOutsideSharedTx(RegisteredClient client) {
    Object suspendedHolder =
        TransactionSynchronizationManager.hasResource(sharedDataSource)
            ? TransactionSynchronizationManager.unbindResource(sharedDataSource)
            : null;
    try {
      if (registeredClientRepository.findByClientId(client.getClientId()) == null) {
        registeredClientRepository.save(client);
      }
    } finally {
      if (suspendedHolder != null) {
        TransactionSynchronizationManager.bindResource(sharedDataSource, suspendedHolder);
      }
    }
  }

  public void delete(String tenantCode) {
    String clientId = tenantCode + "." + IdpClientSeed.TANGKA_SERVICE;
    jdbc.update(
        "DELETE FROM oauth2_authorization WHERE registered_client_id IN"
            + " (SELECT id FROM oauth2_registered_client WHERE client_id = ?)",
        clientId);
    jdbc.update("DELETE FROM oauth2_registered_client WHERE client_id = ?", clientId);
    log.info(
        "[machine-client-seed] deleted AS rows for tenant {} machine client (clientId={})",
        tenantCode,
        clientId);
  }
}
