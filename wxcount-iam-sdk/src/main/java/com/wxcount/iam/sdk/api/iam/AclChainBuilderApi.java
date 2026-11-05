/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.iam;

import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.List;
import java.util.Set;

public interface AclChainBuilderApi {

  Set<String> supports();

  List<ChainNode> buildChain(String resourceType, String resourceId);

  default String ownerUserIdOf(String resourceType, String resourceId) {
    return null;
  }
}
