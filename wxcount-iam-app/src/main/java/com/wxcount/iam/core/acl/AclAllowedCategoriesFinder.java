/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.sdk.api.iam.AclSubject;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

@Service

@ConditionalOnBean(KbCategoryAclViewApi.class)
@Slf4j
public class AclAllowedCategoriesFinder {

  private final KbCategoryAclViewApi categoryViewApi;
  private final AclResolveBatchService batchService;
  private final AclCacheService cacheService;

  public AclAllowedCategoriesFinder(
      KbCategoryAclViewApi categoryViewApi,
      AclResolveBatchService batchService,
      AclCacheService cacheService) {
    this.categoryViewApi = categoryViewApi;
    this.batchService = batchService;
    this.cacheService = cacheService;
  }

  @SuppressWarnings("PMD.ReturnEmptyCollectionRatherThanNull")
  public Set<Long> findAllowedCategories(AclSubject currentUser) {
    if (batchService.isSuper(currentUser)) {
      log.info(
          "[acl-find-allowed] is_super short-circuit subject={}:{} → no filtering (full visible set not materialized)",
          currentUser.subjectType(),
          currentUser.subjectId());
      return null;
    }
    return computeAllowedCategories(currentUser);
  }

  public boolean isSuper(AclSubject currentUser) {
    return batchService.isSuper(currentUser);
  }

  public Set<Long> computeAllowedCategories(AclSubject currentUser) {

    List<KbCategoryAclView> categories =
        cacheService.getCategoryAclView(categoryViewApi::listAllForAcl);
    Set<Long> allowed = Set.copyOf(batchService.visibleCategoryIds(currentUser, categories));
    if (log.isDebugEnabled()) {
      log.debug(
          "[acl-find-allowed] reverse lookup completed subject={}:{} candidates={} visible={}",
          currentUser.subjectType(),
          currentUser.subjectId(),
          categories.size(),
          allowed.size());
    }
    return allowed;
  }
}
