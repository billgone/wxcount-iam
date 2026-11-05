/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web.internal;

import com.wxcount.common.exception.BusinessException;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.facade.TenantLifecycleFacade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/internal/deprovision", produces = MediaType.APPLICATION_JSON_VALUE)
public class DeprovisionReportController {

  private final TenantLifecycleFacade tenantLifecycleFacade;

  public DeprovisionReportController(TenantLifecycleFacade tenantLifecycleFacade) {
    this.tenantLifecycleFacade = tenantLifecycleFacade;
  }

  @PostMapping(path = "/{requestId}/report", consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void report(
      @PathVariable Long requestId, @Valid @RequestBody DeprovisionReportRequest request) {
    String status = request.status().trim();
    if ("DONE".equalsIgnoreCase(status)) {
      tenantLifecycleFacade.reportDone(requestId, request.source(), request.detail());
      return;
    }
    if ("FAILED".equalsIgnoreCase(status)) {
      tenantLifecycleFacade.reportFailed(requestId, request.source(), request.detail());
      return;
    }
    throw new BusinessException(
        PlatformErrorCode.DEPROVISION_REPORT_INVALID,
        "unknown report status: " + request.status() + " (only DONE/FAILED)");
  }

  public record DeprovisionReportRequest(
      @NotBlank String source, @NotBlank String status, String detail) {}
}
