/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "oauth2_authorization_consent")
@IdClass(OauthAuthorizationConsentId.class)
public class OauthAuthorizationConsent implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @Column(name = "registered_client_id", length = 100, updatable = false)
  private String registeredClientId;

  @Id
  @Column(name = "principal_name", length = 200, updatable = false)
  private String principalName;

  @Column(name = "authorities", nullable = false, length = 1000)
  private String authorities;

  public String getRegisteredClientId() {
    return registeredClientId;
  }

  public void setRegisteredClientId(String registeredClientId) {
    this.registeredClientId = registeredClientId;
  }

  public String getPrincipalName() {
    return principalName;
  }

  public void setPrincipalName(String principalName) {
    this.principalName = principalName;
  }

  public String getAuthorities() {
    return authorities;
  }

  public void setAuthorities(String authorities) {
    this.authorities = authorities;
  }
}
