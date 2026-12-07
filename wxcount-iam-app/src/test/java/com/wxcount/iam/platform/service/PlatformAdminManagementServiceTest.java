/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.BusinessException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.iam.platform.auth.PasswordPolicyValidator;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class PlatformAdminManagementServiceTest {

  @Mock private PltAdminRepository pltAdminRepository;
  @Mock private PasswordPolicyValidator passwordPolicyValidator;
  @Mock private BCryptPasswordEncoder passwordEncoder;

  private PlatformAdminManagementService service;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    service =
        new PlatformAdminManagementService(
            pltAdminRepository, passwordPolicyValidator, passwordEncoder);
  }

  @Test
  @DisplayName("create_ok：合法入参 → 新行落库（hash/role/status/改密时钟）")
  void create_ok() {
    when(pltAdminRepository.existsByUsername("newop")).thenReturn(false);
    when(pltAdminRepository.existsByEmail("newop@tangka.com")).thenReturn(false);
    when(passwordEncoder.encode("StrongPass123!@#")).thenReturn("bcrypt-hash");
    when(pltAdminRepository.save(any(PltAdmin.class))).thenAnswer(inv -> inv.getArgument(0));

    PltAdmin created =
        service.create("newop", "newop@tangka.com", "StrongPass123!@#", PltAdminRole.OPERATOR);

    assertThat(created.getUsername()).isEqualTo("newop");
    assertThat(created.getEmail()).isEqualTo("newop@tangka.com");
    assertThat(created.getPasswordHash()).isEqualTo("bcrypt-hash");
    assertThat(created.getPltAdminRole()).isEqualTo(PltAdminRole.OPERATOR);
    assertThat(created.getStatus()).isEqualTo("active");
    assertThat(created.getPasswordChangedAt()).as("建号即改密时钟起算（不做首登强制改密）").isNotNull();

    verify(pltAdminRepository).save(created);
  }

  @Test
  @DisplayName("create_conflict：username/email 预检撞 + save 真撞唯一索引（竞态）→ 409，两码不混")
  void create_conflict() {

    when(pltAdminRepository.existsByUsername("dup")).thenReturn(true);
    assertThatThrownBy(
            () -> service.create("dup", "dup@tangka.com", "StrongPass123!@#", PltAdminRole.ADMIN))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("username_conflict");

    when(pltAdminRepository.existsByUsername("dup2")).thenReturn(false);
    when(pltAdminRepository.existsByEmail("dup@tangka.com")).thenReturn(true);
    assertThatThrownBy(
            () -> service.create("dup2", "dup@tangka.com", "StrongPass123!@#", PltAdminRole.ADMIN))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("email_conflict");

    verify(pltAdminRepository).existsByUsername("dup");
    verify(pltAdminRepository).existsByUsername("dup2");
    verify(pltAdminRepository).existsByEmail("dup@tangka.com");
    verifyNoMoreInteractions(pltAdminRepository);

    when(pltAdminRepository.existsByUsername("race1")).thenReturn(false);
    when(pltAdminRepository.existsByEmail("race1@tangka.com")).thenReturn(false);
    when(pltAdminRepository.save(any(PltAdmin.class)))
        .thenThrow(
            new DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uk_plt_admin_username\""));
    assertThatThrownBy(
            () ->
                service.create(
                    "race1", "race1@tangka.com", "StrongPass123!@#", PltAdminRole.OPERATOR))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("username_conflict");

    when(pltAdminRepository.existsByUsername("race2")).thenReturn(false);
    when(pltAdminRepository.existsByEmail("race2@tangka.com")).thenReturn(false);
    when(pltAdminRepository.save(any(PltAdmin.class)))
        .thenThrow(
            new DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uk_plt_admin_email\""));
    assertThatThrownBy(
            () ->
                service.create(
                    "race2", "race2@tangka.com", "StrongPass123!@#", PltAdminRole.OPERATOR))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("email_conflict");

    org.mockito.ArgumentCaptor<PltAdmin> raceCaptor =
        org.mockito.ArgumentCaptor.forClass(PltAdmin.class);
    verify(pltAdminRepository, times(2)).save(raceCaptor.capture());
    assertThat(raceCaptor.getAllValues())
        .extracting(PltAdmin::getUsername)
        .containsExactly("race1", "race2");
    verify(pltAdminRepository).existsByUsername("race1");
    verify(pltAdminRepository).existsByUsername("race2");
    verify(pltAdminRepository).existsByEmail("race1@tangka.com");
    verify(pltAdminRepository).existsByEmail("race2@tangka.com");
    verifyNoMoreInteractions(pltAdminRepository);
  }

  @Test
  @DisplayName("disable_self_forbidden：acting==target → CANNOT_DISABLE_SELF，零落写")
  void disable_self_forbidden() {
    when(pltAdminRepository.findById(1L)).thenReturn(Optional.of(active(1L, "superadmin")));

    assertThatThrownBy(() -> service.disable(1L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("cannot_disable_self");

    verifyNoInteractions(pltAdminRepository);
  }

  @Test
  @DisplayName("disable_ok_and_idempotent：首次停用落库；重复停用直达终态不重复 save")
  void disable_ok_and_idempotent() {
    PltAdmin target = active(2L, "operator1");
    when(pltAdminRepository.findById(2L)).thenReturn(Optional.of(target));
    when(pltAdminRepository.save(any(PltAdmin.class))).thenAnswer(inv -> inv.getArgument(0));

    PltAdmin first = service.disable(2L, 1L);
    assertThat(first.getStatus()).isEqualTo("inactive");

    verify(pltAdminRepository, times(1)).save(target);

    PltAdmin alreadyInactive = active(2L, "operator1");
    alreadyInactive.setStatus("inactive");
    when(pltAdminRepository.findById(2L)).thenReturn(Optional.of(alreadyInactive));

    PltAdmin second = service.disable(2L, 1L);
    assertThat(second.getStatus()).isEqualTo("inactive");

    verify(pltAdminRepository, times(1)).save(target);
    verify(pltAdminRepository, times(2)).findById(2L);
    verifyNoMoreInteractions(pltAdminRepository);
  }

  @Test
  @DisplayName("enable_ok_and_idempotent：首次启用落库；重复启用直达终态不重复 save")
  void enable_ok_and_idempotent() {
    PltAdmin target = active(2L, "operator1");
    target.setStatus("inactive");
    when(pltAdminRepository.findById(2L)).thenReturn(Optional.of(target));
    when(pltAdminRepository.save(any(PltAdmin.class))).thenAnswer(inv -> inv.getArgument(0));

    PltAdmin first = service.enable(2L);
    assertThat(first.getStatus()).isEqualTo("active");

    verify(pltAdminRepository, times(1)).save(target);

    PltAdmin alreadyActive = active(2L, "operator1");
    when(pltAdminRepository.findById(2L)).thenReturn(Optional.of(alreadyActive));

    PltAdmin second = service.enable(2L);
    assertThat(second).isSameAs(alreadyActive);
    assertThat(second.getStatus()).isEqualTo("active");

    verify(pltAdminRepository, times(1)).save(target);
    verify(pltAdminRepository, times(2)).findById(2L);
    verifyNoMoreInteractions(pltAdminRepository);
  }

  @Test
  @DisplayName("reset_setsNewHash：重置写新 hash + 改密时钟重起 + 旧 hash 追加进 password_history")
  void reset_setsNewHash() {
    PltAdmin target = active(2L, "operator1");
    target.setPasswordHash("old-hash");
    when(pltAdminRepository.findById(2L)).thenReturn(Optional.of(target));
    when(passwordEncoder.encode("ResetPass123!@#")).thenReturn("new-hash");
    ArrayNode history = JsonNodeFactory.instance.arrayNode();
    history.add("old-hash");
    when(passwordPolicyValidator.appendToHistory("old-hash", null)).thenReturn(history);
    when(pltAdminRepository.save(any(PltAdmin.class))).thenAnswer(inv -> inv.getArgument(0));

    PltAdmin result = service.resetPassword(2L, "ResetPass123!@#");

    assertThat(result.getPasswordHash()).isEqualTo("new-hash");
    assertThat(result.getPasswordChangedAt()).as("重置即改密时钟重起").isNotNull();
    assertThat(result.getPasswordHistory())
        .as("覆盖旧 hash 前旧 hash 必须追加进 password_history（M-1）")
        .isEqualTo(history);
    verify(passwordPolicyValidator).appendToHistory("old-hash", null);

    verify(pltAdminRepository).save(result);
  }

  @Test
  @DisplayName("list_mapsRole：全量返回，role 列 String 经 parse 解三值")
  void list_mapsRole() {
    PltAdmin superAdmin = active(1L, "superadmin");
    PltAdmin operator = active(2L, "operator1");
    operator.setPltAdminRole(PltAdminRole.OPERATOR);
    when(pltAdminRepository.findAll()).thenReturn(List.of(superAdmin, operator));

    List<PltAdmin> all = service.list();

    assertThat(all).hasSize(2);
    assertThat(all.get(0).getPltAdminRole()).isEqualTo(PltAdminRole.SUPER_ADMIN);
    assertThat(all.get(1).getPltAdminRole()).isEqualTo(PltAdminRole.OPERATOR);
  }

  private PltAdmin active(long id, String username) {
    PltAdmin admin = new PltAdmin();
    admin.setId(id);
    admin.setUsername(username);
    admin.setEmail(username + "@tangka.com");
    admin.setPasswordHash("old-hash");
    admin.setStatus("active");
    return admin;
  }
}
