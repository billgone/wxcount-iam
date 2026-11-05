/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.api;

import com.wxcount.iam.app.event.SyncRequestService;
import com.wxcount.iam.sdk.api.SyncRequestApi;
import com.wxcount.iam.sdk.dto.SyncRequestRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SyncRequestController implements SyncRequestApi {

  private final SyncRequestService syncRequestService;

  public SyncRequestController(SyncRequestService syncRequestService) {
    this.syncRequestService = syncRequestService;
  }

  @Override
  @PostMapping("/admin/events/sync")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public void requestSync(@RequestBody SyncRequestRequest request) {
    syncRequestService.requestSync(request);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<String> onValidationFailure(IllegalArgumentException e) {
    return ResponseEntity.badRequest()
        .body(e.getMessage() == null ? "invalid request" : e.getMessage());
  }
}
