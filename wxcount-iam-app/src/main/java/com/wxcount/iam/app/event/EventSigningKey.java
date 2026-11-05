/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "event_signing_key")
public class EventSigningKey {

  @Id
  @Column(name = "kid", length = 64, updatable = false)
  private String kid;

  @Column(name = "kty", nullable = false, length = 16)
  private String kty;

  @Column(name = "crv", nullable = false, length = 16)
  private String crv;

  @Column(name = "public_x", nullable = false, length = 128)
  private String publicX;

  @Column(name = "private_key", nullable = false, length = 128)
  private String privateKey;

  @Column(name = "alg", nullable = false, length = 16)
  private String alg;

  @Column(name = "enabled", nullable = false)
  private boolean enabled;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  public String getKid() {
    return kid;
  }

  public void setKid(String kid) {
    this.kid = kid;
  }

  public String getKty() {
    return kty;
  }

  public void setKty(String kty) {
    this.kty = kty;
  }

  public String getCrv() {
    return crv;
  }

  public void setCrv(String crv) {
    this.crv = crv;
  }

  public String getPublicX() {
    return publicX;
  }

  public void setPublicX(String publicX) {
    this.publicX = publicX;
  }

  public String getPrivateKey() {
    return privateKey;
  }

  public void setPrivateKey(String privateKey) {
    this.privateKey = privateKey;
  }

  public String getAlg() {
    return alg;
  }

  public void setAlg(String alg) {
    this.alg = alg;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }
}
