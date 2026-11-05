/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import com.wxcount.iam.core.framework.data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

@Entity
@Table(name = "plt_admin")
public class PltAdmin extends BaseEntity {

  @Column(name = "username", nullable = false, length = 64, unique = true)
  private String username;

  @Column(name = "email", nullable = false, length = 255, unique = true)
  private String email;

  @Column(name = "password_hash", nullable = false, length = 255)
  private String passwordHash;

  @Column(name = "password_changed_at")
  private OffsetDateTime passwordChangedAt;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "password_history", columnDefinition = "jsonb")
  private JsonNode passwordHistory;

  @Column(name = "mfa_enabled", nullable = false)
  private Boolean mfaEnabled = false;

  @Column(name = "totp_secret", length = 255)
  private String totpSecret;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "totp_recovery_codes", columnDefinition = "jsonb")
  private JsonNode totpRecoveryCodes;

  @Column(name = "status", nullable = false, length = 32)
  private String status = "active";

  @Column(name = "role", nullable = false, length = 32)
  private String role = PltAdminRole.SUPER_ADMIN.name();

  @Column(name = "last_login_at")
  private OffsetDateTime lastLoginAt;

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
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

  public JsonNode getPasswordHistory() {
    return passwordHistory;
  }

  public void setPasswordHistory(JsonNode passwordHistory) {
    this.passwordHistory = passwordHistory;
  }

  @SuppressWarnings(
      "PMD.BooleanGetMethodName")
  public Boolean getMfaEnabled() {
    return mfaEnabled;
  }

  public void setMfaEnabled(Boolean mfaEnabled) {
    this.mfaEnabled = mfaEnabled;
  }

  public String getTotpSecret() {
    return totpSecret;
  }

  public void setTotpSecret(String totpSecret) {
    this.totpSecret = totpSecret;
  }

  public JsonNode getTotpRecoveryCodes() {
    return totpRecoveryCodes;
  }

  public void setTotpRecoveryCodes(JsonNode totpRecoveryCodes) {
    this.totpRecoveryCodes = totpRecoveryCodes;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public PltAdminRole getPltAdminRole() {
    return PltAdminRole.parse(role);
  }

  public void setPltAdminRole(PltAdminRole r) {
    this.role = r == null ? PltAdminRole.ADMIN.name() : r.name();
  }

  public OffsetDateTime getLastLoginAt() {
    return lastLoginAt;
  }

  public void setLastLoginAt(OffsetDateTime lastLoginAt) {
    this.lastLoginAt = lastLoginAt;
  }
}
