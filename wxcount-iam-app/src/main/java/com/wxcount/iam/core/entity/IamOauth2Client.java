/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import com.wxcount.iam.core.converter.AccountStatusConverter;
import com.wxcount.iam.sdk.enums.AccountStatus;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "iam_oauth2_client")
public class IamOauth2Client extends IamBaseEntity {

  @Column(name = "tenant_id", nullable = false, length = 64)
  private String tenantId;

  @Column(name = "client_id", nullable = false, length = 128)
  private String clientId;

  @Column(name = "client_secret_hash", nullable = false, length = 100)
  private String clientSecretHash;

  @Column(name = "client_name", length = 128)
  private String clientName;

  @Type(JsonType.class)
  @Column(name = "scopes", columnDefinition = "jsonb")
  private List<String> scopes = new ArrayList<>();

  @Column(name = "status", nullable = false, length = 16)
  @Convert(converter = AccountStatusConverter.class)
  private AccountStatus status = AccountStatus.ACTIVE;

  @Column(name = "owner_team_id", nullable = false, length = 21)
  private String ownerTeamId;

  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public String getClientId() {
    return clientId;
  }

  public void setClientId(String clientId) {
    this.clientId = clientId;
  }

  public String getClientSecretHash() {
    return clientSecretHash;
  }

  public void setClientSecretHash(String clientSecretHash) {
    this.clientSecretHash = clientSecretHash;
  }

  public String getClientName() {
    return clientName;
  }

  public void setClientName(String clientName) {
    this.clientName = clientName;
  }

  public List<String> getScopes() {
    return scopes;
  }

  public void setScopes(List<String> scopes) {
    this.scopes = scopes;
  }

  public AccountStatus getStatus() {
    return status;
  }

  public void setStatus(AccountStatus status) {
    this.status = status;
  }

  public String getOwnerTeamId() {
    return ownerTeamId;
  }

  public void setOwnerTeamId(String ownerTeamId) {
    this.ownerTeamId = ownerTeamId;
  }
}
