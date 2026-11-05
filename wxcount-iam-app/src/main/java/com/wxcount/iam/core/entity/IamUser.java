/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import com.wxcount.iam.core.converter.UserStatusConverter;
import com.wxcount.iam.sdk.enums.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "iam_user")

@SuppressWarnings("PMD.BooleanGetMethodName")
public class IamUser extends IamBaseEntity {

  @Column(name = "tenant_id", nullable = false, length = 64)
  private String tenantId;

  @Column(name = "username", nullable = false, length = 64)
  private String username;

  @Column(name = "display_name", length = 255)
  private String displayName;

  @Column(name = "avatar_url", length = 512)
  private String avatarUrl;

  @Column(name = "primary_email", length = 255)
  private String primaryEmail;

  @Column(name = "status", nullable = false, length = 32)
  @Convert(converter = UserStatusConverter.class)
  private UserStatus status = UserStatus.ACTIVE;

  @Column(name = "owner_team_id", nullable = false, length = 21)
  private String ownerTeamId;

  @Column(name = "is_builtin", nullable = false)
  private Boolean isBuiltin = Boolean.FALSE;

  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
  private List<IamAccount> accounts = new ArrayList<>();

  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getDisplayName() {
    return displayName;
  }

  public void setDisplayName(String displayName) {
    this.displayName = displayName;
  }

  public String getAvatarUrl() {
    return avatarUrl;
  }

  public void setAvatarUrl(String avatarUrl) {
    this.avatarUrl = avatarUrl;
  }

  public String getPrimaryEmail() {
    return primaryEmail;
  }

  public void setPrimaryEmail(String primaryEmail) {
    this.primaryEmail = primaryEmail;
  }

  public UserStatus getStatus() {
    return status;
  }

  public void setStatus(UserStatus status) {
    this.status = status;
  }

  public String getOwnerTeamId() {
    return ownerTeamId;
  }

  public void setOwnerTeamId(String ownerTeamId) {
    this.ownerTeamId = ownerTeamId;
  }

  public Boolean getIsBuiltin() {
    return isBuiltin;
  }

  public void setIsBuiltin(Boolean isBuiltin) {
    this.isBuiltin = isBuiltin;
  }

  public List<IamAccount> getAccounts() {
    return accounts;
  }

  public void setAccounts(List<IamAccount> accounts) {
    this.accounts = accounts;
  }
}
