/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.bootstrap;

import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PlatformAdminBootstrapRunner implements ApplicationRunner {

  private final PltAdminRepository pltAdminRepository;
  private final PlatformAdminBootstrapProperties props;
  private final BCryptPasswordEncoder encoder;

  public PlatformAdminBootstrapRunner(
      PltAdminRepository pltAdminRepository,
      PlatformAdminBootstrapProperties props,
      BCryptPasswordEncoder encoder) {
    this.pltAdminRepository = pltAdminRepository;
    this.props = props;
    this.encoder = encoder;
  }

  @Override
  public void run(ApplicationArguments args) {
    long count = pltAdminRepository.count();
    if (count > 0) {
      log.info(
          "[platform-admin-bootstrap] plt_admin non-empty (count={}), bootstrap config ignored",
          count);
      return;
    }
    if (props.getUsername() == null || props.getEmail() == null || props.getPassword() == null) {
      log.warn(
          "[platform-admin-bootstrap] plt_admin empty and bootstrap config absent — set"
              + " wxcount.iam.platform-admin.bootstrap.username/email/password to create the"
              + " initial SUPER_ADMIN; platform request/approve endpoints need a loginable admin");
      return;
    }
    PltAdmin admin = new PltAdmin();
    admin.setUsername(props.getUsername());
    admin.setEmail(props.getEmail());
    admin.setPasswordHash(encoder.encode(props.getPassword()));
    admin.setPltAdminRole(PltAdminRole.SUPER_ADMIN);
    admin.setStatus("active");
    pltAdminRepository.save(admin);
    log.info(
        "[platform-admin-bootstrap] initial SUPER_ADMIN created: username={}", props.getUsername());
  }
}
