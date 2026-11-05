/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.framework.event.hub.EventHub;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.core.entity.IamUser;
import com.wxcount.iam.core.entity.IamUserTeam;
import com.wxcount.iam.core.framework.iam.event.AclChangedEvent;
import com.wxcount.iam.core.repository.IamUserTeamRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("AclChangedPublisher 单元测试")
class AclChangedPublisherTest {

  @Mock private EventHub eventHub;
  @Mock private TenantContext tenantContext;
  @Mock private IamUserTeamRepository userTeamRepository;

  private AclChangedPublisher publisher;

  @BeforeEach
  void setUp() {
    publisher = new AclChangedPublisher(eventHub, tenantContext, userTeamRepository);

    lenient().when(tenantContext.getCurrentTenantCode()).thenReturn("t1");
  }

  @Test
  @DisplayName("USER 主体：直接发布单条事件（subject=该用户）")
  void userSubject_publishesSingleEvent() {
    publisher.publishSubjectAffected("t1", SubjectType.USER, "u9");

    ArgumentCaptor<AclChangedEvent> captor = ArgumentCaptor.forClass(AclChangedEvent.class);
    verify(eventHub).publish(captor.capture());
    AclChangedEvent event = captor.getValue();
    assertEquals("t1", event.tenantCode());
    assertEquals("u9", event.subject());
  }

  @Test
  @DisplayName("TEAM 主体：展开全体成员逐个发布")
  void teamSubject_expandsMembers() {
    when(userTeamRepository.findByTenantIdAndTeamId("t1", "team7"))
        .thenReturn(List.of(member("u1"), member("u2"), member("u3")));

    publisher.publishSubjectAffected("t1", SubjectType.TEAM, "team7");

    ArgumentCaptor<AclChangedEvent> captor = ArgumentCaptor.forClass(AclChangedEvent.class);
    verify(eventHub, org.mockito.Mockito.times(3)).publish(captor.capture());
    List<String> subjects =
        captor.getAllValues().stream().map(AclChangedEvent::subject).collect(Collectors.toList());
    assertEquals(List.of("u1", "u2", "u3"), subjects);
    assertTrue(captor.getAllValues().stream().allMatch(e -> "t1".equals(e.tenantCode())));
  }

  @Test
  @DisplayName("TEAM 主体无成员：不发布")
  void teamSubject_noMembers_noEvent() {
    when(userTeamRepository.findByTenantIdAndTeamId("t1", "team7")).thenReturn(List.of());

    publisher.publishSubjectAffected("t1", SubjectType.TEAM, "team7");

    verify(eventHub, never()).publish(any());
  }

  @Test
  @DisplayName("CLIENT 主体：不发布（tangka 侧无 client 维度用户缓存面）")
  void clientSubject_noEvent() {
    publisher.publishSubjectAffected("t1", SubjectType.CLIENT, "c1");

    verify(eventHub, never()).publish(any());
    verify(userTeamRepository, never()).findByTenantIdAndTeamId(any(), any());
  }

  @Test
  @DisplayName("成员关系变更：受影响者即该成员本人")
  void membershipChanged_publishesForUser() {
    publisher.publishMembershipChanged("t1", "u42");

    ArgumentCaptor<AclChangedEvent> captor = ArgumentCaptor.forClass(AclChangedEvent.class);
    verify(eventHub).publish(captor.capture());
    assertEquals("u42", captor.getValue().subject());
    assertEquals("t1", captor.getValue().tenantCode());
  }

  @Test
  @DisplayName("发布窗口内置租户上下文、窗口后清理（信封 tenant 装配窗口边界）")
  void publishWindow_setsAndClearsTenantContext() {
    publisher.publishSubjectAffected("t1", SubjectType.USER, "u9");

    verify(tenantContext).setCurrentTenantCode("t1");
    verify(tenantContext).clear();
  }

  @Test
  @DisplayName("publishAffectedUsers 空集：不发布（P7 Task 2d D 腿——cascade/invalidate 反查无涉及主体）")
  void publishAffectedUsers_emptyCollection_noEvent() {
    publisher.publishAffectedUsers("t1", java.util.Set.of());

    verify(eventHub, never()).publish(any());
  }

  @Test
  @DisplayName("publishAffectedUsers 非空：逐用户发布（引擎反查已展开的 user 维度集合直通）")
  void publishAffectedUsers_nonEmpty_publishesForEach() {
    publisher.publishAffectedUsers("t1", java.util.List.of("u1", "u2"));

    ArgumentCaptor<AclChangedEvent> captor = ArgumentCaptor.forClass(AclChangedEvent.class);
    verify(eventHub, org.mockito.Mockito.times(2)).publish(captor.capture());
    List<String> subjects =
        captor.getAllValues().stream().map(AclChangedEvent::subject).collect(Collectors.toList());
    assertEquals(List.of("u1", "u2"), subjects);
    assertTrue(captor.getAllValues().stream().allMatch(e -> "t1".equals(e.tenantCode())));

    verify(userTeamRepository, never()).findByTenantIdAndTeamId(any(), any());
  }

  private static IamUserTeam member(String userId) {
    IamUser user = new IamUser();
    user.setId(userId);
    IamUserTeam ut = new IamUserTeam();
    ut.setUser(user);
    return ut;
  }
}
