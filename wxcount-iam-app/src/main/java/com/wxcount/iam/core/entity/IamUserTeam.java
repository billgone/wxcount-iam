/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "iam_user_team")
@SuppressWarnings("PMD.BooleanGetMethodName")
public class IamUserTeam extends IamBaseEntity {

  @Column(name = "tenant_id", nullable = false, length = 64)
  private String tenantId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private IamUser user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "team_id", nullable = false)
  private IamTeam team;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "position_id")
  private IamPosition position;

  @Column(name = "is_primary", nullable = false)
  private Boolean isPrimary = Boolean.FALSE;

  @Column(name = "joined_at", nullable = false)
  private OffsetDateTime joinedAt;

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

  public IamTeam getTeam() {
    return team;
  }

  public void setTeam(IamTeam team) {
    this.team = team;
  }

  public IamPosition getPosition() {
    return position;
  }

  public void setPosition(IamPosition position) {
    this.position = position;
  }

  public Boolean getIsPrimary() {
    return isPrimary;
  }

  public void setIsPrimary(Boolean isPrimary) {
    this.isPrimary = isPrimary;
  }

  public OffsetDateTime getJoinedAt() {
    return joinedAt;
  }

  public void setJoinedAt(OffsetDateTime joinedAt) {
    this.joinedAt = joinedAt;
  }
}
