/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import java.io.Serializable;
import java.util.Objects;

public class OauthAuthorizationConsentId implements Serializable {

  private static final long serialVersionUID = 1L;

  private String registeredClientId;

  private String principalName;

  public OauthAuthorizationConsentId() {

  }

  public OauthAuthorizationConsentId(String registeredClientId, String principalName) {
    this.registeredClientId = registeredClientId;
    this.principalName = principalName;
  }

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

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof OauthAuthorizationConsentId that)) {
      return false;
    }
    return Objects.equals(registeredClientId, that.registeredClientId)
        && Objects.equals(principalName, that.principalName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(registeredClientId, principalName);
  }
}
