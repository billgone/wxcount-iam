/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.framework.iam.event.AclChangedEvent;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AclChangedPublisher {

  private final EventHub eventHub;
  private final TenantContext tenantContext;
  private final IamUserTeamRepository userTeamRepository;

  public AclChangedPublisher(
      EventHub eventHub, TenantContext tenantContext, IamUserTeamRepository userTeamRepository) {
    this.eventHub = eventHub;
    this.tenantContext = tenantContext;
    this.userTeamRepository = userTeamRepository;
  }

  public void publishSubjectAffected(String tenantCode, SubjectType subjectType, String subjectId) {
    List<String> affectedUsers = expandSubject(tenantCode, subjectType, subjectId);
    publishEach(tenantCode, affectedUsers);
  }

  public void publishMembershipChanged(String tenantCode, String userId) {
    publishEach(tenantCode, List.of(userId));
  }

  public void publishAffectedUsers(String tenantCode, Collection<String> userIds) {
    publishEach(tenantCode, new ArrayList<>(userIds));
  }

  private List<String> expandSubject(String tenantCode, SubjectType subjectType, String subjectId) {
    return switch (subjectType) {
      case USER -> List.of(subjectId);
      case TEAM -> {
        List<String> members = new ArrayList<>();
        userTeamRepository
            .findByTenantIdAndTeamId(tenantCode, subjectId)
            .forEach(ut -> members.add(ut.getUser().getId()));
        yield members;
      }
      case CLIENT -> {

        if (log.isDebugEnabled()) {
          log.debug(
              "[acl-changed] CLIENT subject entry change not published (no user-facing cache): tenant={}, subjectId={}",
              tenantCode,
              subjectId);
        }
        yield List.of();
      }
    };
  }

  private void publishEach(String tenantCode, List<String> affectedUsers) {
    for (String userId : affectedUsers) {
      com.wxcount.iam.core.framework.iam.event.TenantPublishScope.withTenant(
          tenantContext,
          tenantCode,
          () -> eventHub.publish(new AclChangedEvent(tenantCode, userId)));
    }
    if (!affectedUsers.isEmpty()) {
      log.info(
          "[acl-changed] published acl.changed: tenant={}, affectedUsers={}",
          tenantCode,
          affectedUsers.size());
    }
  }
}
