/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.api;

import com.wxcount.iam.sdk.api.PingApi;
import com.wxcount.iam.sdk.dto.PingResponse;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PingController implements PingApi {

  private final BuildProperties buildProperties;

  public PingController(BuildProperties buildProperties) {
    this.buildProperties = buildProperties;
  }

  @Override
  @GetMapping("/ping")
  public PingResponse ping() {
    return new PingResponse(true, buildProperties.getVersion());
  }
}
