/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.sdk.api.iam.AclChainBuilderApi;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import com.wxcount.iam.sdk.enums.ChainNode;
import com.wxcount.iam.sdk.error.kb.AclErrorCode;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(
    prefix = "wxcount.iam.acl.kb-category-view",
    name = "enabled",
    havingValue = "true")
public class KbCategoryChainBuilder implements AclChainBuilderApi {

  private final KbCategoryAclViewApi viewApi;

  private final AclCacheService cacheService;

  private final IamTeamChainApi teamChainApi;

  public KbCategoryChainBuilder(
      KbCategoryAclViewApi viewApi, AclCacheService cacheService, IamTeamChainApi teamChainApi) {
    this.viewApi = viewApi;
    this.cacheService = cacheService;
    this.teamChainApi = teamChainApi;
  }

  @Override
  public Set<String> supports() {
    return Set.of(ResourceType.KB_CATEGORY.name());
  }

  @Override
  public List<ChainNode> buildChain(String resourceType, String resourceId) {
    KbCategoryAclView view = viewOf(resourceId);
    List<ChainNode> chain = KbCategoryChainAssembler.build(view, teamChainApi);
    if (log.isDebugEnabled()) {
      log.debug(
          "[kb-acl-chain] pull-mode chain built id={} path={} → chainSize={}",
          resourceId,
          view.path(),
          chain.size());
    }
    return chain;
  }

  @Override
  public String ownerUserIdOf(String resourceType, String resourceId) {
    return viewOf(resourceId).ownerUserId();
  }

  private KbCategoryAclView viewOf(String resourceId) {
    long id = parseId(resourceId);
    List<KbCategoryAclView> views = cacheService.getCategoryAclView(viewApi::listAllForAcl);
    return views.stream()
        .filter(v -> v.id() != null && v.id() == id)
        .findFirst()
        .orElseThrow(
            () ->
                new NotFoundException(
                    AclErrorCode.ACL_RESOURCE_NOT_FOUND, "KB_CATEGORY not found: " + resourceId));
  }

  private static long parseId(String resourceId) {
    try {
      return Long.parseLong(resourceId);
    } catch (NumberFormatException e) {
      throw new NotFoundException(
          AclErrorCode.ACL_RESOURCE_NOT_FOUND, "KB_CATEGORY id not numeric: " + resourceId);
    }
  }
}
