/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.bootstrap;

import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("初始超管启动注入")
class PlatformAdminBootstrapRunnerTest {

  private final PltAdminRepository repo = mock(PltAdminRepository.class);
  private final PlatformAdminBootstrapProperties props = new PlatformAdminBootstrapProperties();

  private PlatformAdminBootstrapRunner runner() {
    return new PlatformAdminBootstrapRunner(repo, props, new BCryptPasswordEncoder(10));
  }

  @Test
  void emptyTableAndConfigured_createsSuperAdmin() {
    when(repo.count()).thenReturn(0L);
    when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    props.setUsername("superadmin");
    props.setEmail("superadmin@tangka.com");
    props.setPassword("superadmin123!");

    runner().run(null);

    ArgumentCaptor<PltAdmin> captor = ArgumentCaptor.forClass(PltAdmin.class);
    verify(repo).save(captor.capture());
    assertThat(captor.getValue().getUsername()).isEqualTo("superadmin");
    assertThat(captor.getValue().getEmail()).isEqualTo("superadmin@tangka.com");
    assertThat(captor.getValue().getPltAdminRole()).isEqualTo(PltAdminRole.SUPER_ADMIN);
    assertThat(captor.getValue().getStatus()).isEqualTo("active");

    assertThat(
            new BCryptPasswordEncoder()
                .matches("superadmin123!", captor.getValue().getPasswordHash()))
        .isTrue();
  }

  @Test
  void nonEmptyTable_skips() {
    when(repo.count()).thenReturn(3L);
    runner().run(null);

    verify(repo).count();
    verifyNoMoreInteractions(repo);
  }

  @Test
  void missingConfig_warnsAndSkips() {
    when(repo.count()).thenReturn(0L);
    runner().run(null);

    verify(repo).count();
    verifyNoMoreInteractions(repo);
  }
}
