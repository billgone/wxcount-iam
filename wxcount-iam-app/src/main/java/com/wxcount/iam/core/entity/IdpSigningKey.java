/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "idp_signing_key")
public class IdpSigningKey {

  @Id
  @Column(name = "kid", length = 64, updatable = false)
  private String kid;

  @Column(name = "kty", nullable = false, length = 16)
  private String kty;

  @Column(name = "crv", nullable = false, length = 16)
  private String crv;

  @Column(name = "public_x", nullable = false, length = 128)
  private String publicX;

  @Column(name = "alg", nullable = false, length = 16)
  private String alg;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "retired_at")
  private OffsetDateTime retiredAt;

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

  public String getAlg() {
    return alg;
  }

  public void setAlg(String alg) {
    this.alg = alg;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public OffsetDateTime getRetiredAt() {
    return retiredAt;
  }

  public void setRetiredAt(OffsetDateTime retiredAt) {
    this.retiredAt = retiredAt;
  }
}
