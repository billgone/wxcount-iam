/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.web;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.iam.core.entity.IamOauth2Client;
import com.wxcount.iam.platform.auth.PltAdminJwtSupport;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.facade.OAuth2ClientManagementFacade;
import com.wxcount.iam.platform.service.OAuth2ClientManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/platform/oauth2-clients", produces = MediaType.APPLICATION_JSON_VALUE)
public class PlatformOAuth2ClientController {

  private final OAuth2ClientManagementFacade oauth2ClientManagementFacade;

  private final PltAdminJwtSupport jwtSupport;

  public PlatformOAuth2ClientController(
      OAuth2ClientManagementFacade oauth2ClientManagementFacade, PltAdminJwtSupport jwtSupport) {
    this.oauth2ClientManagementFacade = oauth2ClientManagementFacade;
    this.jwtSupport = jwtSupport;
  }

  @Operation(
      operationId = "upsertOAuth2Client",
      summary = "建/更新机器流 OAuth2 client（仅 SUPER_ADMIN；201=新建，200=更新）")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "新建（clientId 此前不存在）",
        content = @Content(schema = @Schema(implementation = OAuth2ClientResponse.class))),
    @ApiResponse(
        responseCode = "200",
        description = "更新（clientId 已存在，换 secret/配置）",
        content = @Content(schema = @Schema(implementation = OAuth2ClientResponse.class)))
  })
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<OAuth2ClientResponse> upsert(
      @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpsertOAuth2ClientRequest request) {
    requireSuperAdmin(jwt);
    OAuth2ClientManagementService.UpsertOutcome outcome =
        oauth2ClientManagementFacade.upsert(
            request.tenantCode(),
            request.clientId(),
            request.clientSecret(),
            request.scopes(),
            request.grantTypes(),
            request.accessTokenTtlSeconds());
    return ResponseEntity.status(outcome.created() ? HttpStatus.CREATED : HttpStatus.OK)
        .body(OAuth2ClientResponse.from(outcome));
  }

  private void requireSuperAdmin(Jwt jwt) {
    if (!jwtSupport.isSuperAdmin(jwt)) {
      throw new ForbiddenException(PlatformErrorCode.ROLE_REQUIRED_SUPER);
    }
  }

  public record UpsertOAuth2ClientRequest(
      @NotBlank @Size(max = 64) String tenantCode,
      @NotBlank @Size(max = 128) String clientId,
      @NotBlank @Size(max = 128) String clientSecret,
      @Size(min = 1) List<String> scopes,
      @Size(min = 1) List<String> grantTypes,
      @Positive Long accessTokenTtlSeconds) {}

  public record OAuth2ClientResponse(
      String tenantCode,
      String clientId,
      String clientName,
      List<String> scopes,
      String status,
      List<String> grantTypes,
      Long accessTokenTtlSeconds) {

    public static OAuth2ClientResponse from(OAuth2ClientManagementService.UpsertOutcome outcome) {
      IamOauth2Client row = outcome.client();
      return new OAuth2ClientResponse(
          row.getTenantId(),
          row.getClientId(),
          row.getClientName(),
          row.getScopes(),
          row.getStatus().name(),
          outcome.grantTypes(),
          outcome.accessTokenTtlSeconds());
    }
  }
}
