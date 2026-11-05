/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.iam.sdk.dto.iam.acl.KbRootBootstrapGrantRequest;
import com.wxcount.iam.sdk.dto.iam.acl.KbRootBootstrapPrimaryTeamResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AclKbRootBootstrapController {

  private final AclKbRootBootstrapFacade facade;

  public AclKbRootBootstrapController(AclKbRootBootstrapFacade facade) {
    this.facade = facade;
  }

  @Operation(operationId = "aclKbRootBootstrapGrantManager")
  @PostMapping("/api/acl/kb-root-bootstrap/grant-manager")
  public void grantManagerEndpoint(@Valid @RequestBody KbRootBootstrapGrantRequest request) {
    facade.grantCreatorManager(request);
  }

  @Operation(operationId = "aclKbRootBootstrapPrimaryTeam")
  @GetMapping("/api/acl/kb-root-bootstrap/primary-team")
  public KbRootBootstrapPrimaryTeamResponse primaryTeamEndpoint(
      @RequestParam @NotBlank String userId) {
    return facade.resolvePrimaryTeam(userId);
  }
}
