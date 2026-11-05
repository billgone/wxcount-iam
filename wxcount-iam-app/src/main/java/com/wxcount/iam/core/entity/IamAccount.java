/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import com.wxcount.iam.core.converter.AccountStatusConverter;
import com.wxcount.iam.core.converter.AccountTypeConverter;
import com.wxcount.iam.core.converter.MfaTypeConverter;
import com.wxcount.iam.sdk.enums.AccountStatus;
import com.wxcount.iam.sdk.enums.AccountType;
import com.wxcount.iam.sdk.enums.MfaType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "iam_account")
public class IamAccount extends IamBaseEntity {

  @Column(name = "tenant_id", nullable = false, length = 64)
  private String tenantId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private IamUser user;

  @Column(name = "account_type", nullable = false, length = 32)
  @Convert(converter = AccountTypeConverter.class)
  private AccountType accountType;

  @Column(name = "identifier", nullable = false, length = 255)
  private String identifier;

  @Column(name = "password_hash", length = 255)
  private String passwordHash;

  @Column(name = "password_changed_at")
  private OffsetDateTime passwordChangedAt;

  @Column(name = "last_login_at")
  private OffsetDateTime lastLoginAt;

  @Column(name = "mfa_type", nullable = false, length = 32)
  @Convert(converter = MfaTypeConverter.class)
  private MfaType mfaType = MfaType.NONE;

  @Column(name = "mfa_secret", length = 255)
  private String mfaSecret;

  @Type(JsonType.class)
  @Column(name = "mfa_recovery_codes", columnDefinition = "jsonb")
  private List<String> mfaRecoveryCodes = new ArrayList<>();

  @Column(name = "status", nullable = false, length = 32)
  @Convert(converter = AccountStatusConverter.class)
  private AccountStatus status = AccountStatus.ACTIVE;

  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public IamUser getUser() {
    return user;
  }

  public void setUser(IamUser user) {
    this.user = user;
  }

  public AccountType getAccountType() {
    return accountType;
  }

  public void setAccountType(AccountType accountType) {
    this.accountType = accountType;
  }

  public String getIdentifier() {
    return identifier;
  }

  public void setIdentifier(String identifier) {
    this.identifier = identifier;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }

  public OffsetDateTime getPasswordChangedAt() {
    return passwordChangedAt;
  }

  public void setPasswordChangedAt(OffsetDateTime passwordChangedAt) {
    this.passwordChangedAt = passwordChangedAt;
  }

  public OffsetDateTime getLastLoginAt() {
    return lastLoginAt;
  }

  public void setLastLoginAt(OffsetDateTime lastLoginAt) {
    this.lastLoginAt = lastLoginAt;
  }

  public MfaType getMfaType() {
    return mfaType;
  }

  public void setMfaType(MfaType mfaType) {
    this.mfaType = mfaType;
  }

  public String getMfaSecret() {
    return mfaSecret;
  }

  public void setMfaSecret(String mfaSecret) {
    this.mfaSecret = mfaSecret;
  }

  public List<String> getMfaRecoveryCodes() {
    return mfaRecoveryCodes;
  }

  public void setMfaRecoveryCodes(List<String> mfaRecoveryCodes) {
    this.mfaRecoveryCodes = mfaRecoveryCodes;
  }

  public AccountStatus getStatus() {
    return status;
  }

  public void setStatus(AccountStatus status) {
    this.status = status;
  }
}
