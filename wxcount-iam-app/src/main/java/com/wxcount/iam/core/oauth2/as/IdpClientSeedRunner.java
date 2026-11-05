/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"dev", "e2e", "bench"})
@Slf4j
public class IdpClientSeedRunner implements ApplicationRunner {

  private final IdpClientSeed idpClientSeed;

  public IdpClientSeedRunner(IdpClientSeed idpClientSeed) {
    this.idpClientSeed = idpClientSeed;
  }

  @Override
  public void run(ApplicationArguments args) {
    int seeded = idpClientSeed.ensureSeeded();
    if (seeded == 0) {
      log.info(
          "[idp-client-seed] first-party clients already in place ({}), nothing to insert",
          idpClientSeed.firstPartyClients().size() + 1);
    }
  }
}
