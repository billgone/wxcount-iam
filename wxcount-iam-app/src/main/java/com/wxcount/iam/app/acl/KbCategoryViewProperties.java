/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.acl;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wxcount.iam.acl.kb-category-view")
public class KbCategoryViewProperties {

  private boolean enabled;

  private String tangkaBaseUrl;

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public String getTangkaBaseUrl() {
    return tangkaBaseUrl;
  }

  public void setTangkaBaseUrl(String tangkaBaseUrl) {
    this.tangkaBaseUrl = tangkaBaseUrl;
  }
}
