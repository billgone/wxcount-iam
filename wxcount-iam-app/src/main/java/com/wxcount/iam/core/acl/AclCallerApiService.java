/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.sdk.api.iam.AclCallerApi;
import com.wxcount.iam.sdk.api.iam.AclSubject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AclCallerApiService implements AclCallerApi {

  private final AclCallerResolver callerResolver;

  public AclCallerApiService(AclCallerResolver callerResolver) {
    this.callerResolver = callerResolver;
  }

  @Override
  public AclSubject currentCaller() {
    return callerResolver.currentCaller();
  }
}
