/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.acl;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.tenant.TenantContext;
import com.wxcount.iam.app.event.EventSigningService;
import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.type.TypeReference;

@Component
@ConditionalOnProperty(
    prefix = "wxcount.iam.acl.kb-category-view",
    name = "enabled",
    havingValue = "true")
@Slf4j
public class RemoteKbCategoryAclViewApi implements KbCategoryAclViewApi, DisposableBean {

  private static final String VIEWS_PATH = "/internal/acl/kb-category-views";

  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);

  private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

  private static final TypeReference<List<KbCategoryAclView>> VIEW_LIST = new TypeReference<>() {};

  private final TenantContext tenantContext;

  private final EventSigningService signingService;

  private final String viewsUri;

  private final HttpClient httpClient;

  private final RestClient restClient;

  public RemoteKbCategoryAclViewApi(
      TenantContext tenantContext,
      EventSigningService signingService,
      KbCategoryViewProperties properties) {
    String baseUrl = properties.getTangkaBaseUrl();
    if (baseUrl == null || baseUrl.isBlank()) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "wxcount.iam.acl.kb-category-view.tangka-base-url must not be blank: pull mode falls back to origin tangka-app and requires a service address");
    }
    this.tenantContext = tenantContext;
    this.signingService = signingService;
    this.viewsUri = baseUrl.replaceAll("/$", "") + VIEWS_PATH;
    this.httpClient = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();
    JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
    requestFactory.setReadTimeout(READ_TIMEOUT);
    this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    log.info("[kb-category-view] pull-mode view client ready uri={}", viewsUri);
  }

  @Override
  public List<KbCategoryAclView> listAllForAcl() {
    String tenantCode = tenantContext.getCurrentTenantCode();
    byte[] body = ("{\"tenant\":\"" + tenantCode + "\"}").getBytes(StandardCharsets.UTF_8);
    String signature = signingService.sign(body);
    byte[] response;
    try {
      response =
          restClient
              .post()
              .uri(viewsUri)
              .header("X-Signature", signature)
              .contentType(MediaType.APPLICATION_JSON)
              .body(body)
              .retrieve()
              .onStatus(
                  HttpStatusCode::isError,
                  (req, res) -> {
                    byte[] errorBody = res.getBody().readAllBytes();
                    throw new SystemException(
                        SystemErrorCode.INTERNAL_ERROR,
                        "KB_CATEGORY view fetch returned non-2xx status="
                            + res.getStatusCode()
                            + " tenant="
                            + tenantCode
                            + " body="
                            + snippet(errorBody));
                  })
              .toEntity(byte[].class)
              .getBody();
    } catch (RestClientException e) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "KB_CATEGORY view fetch failed (tangka-app unreachable or IO error) uri="
              + viewsUri
              + " tenant="
              + tenantCode,
          e);
    }
    if (response == null) {

      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "KB_CATEGORY view fetch returned empty body uri=" + viewsUri + " tenant=" + tenantCode);
    }
    List<KbCategoryAclView> views = JacksonHelper.DEFAULT.from(response, VIEW_LIST);
    if (log.isDebugEnabled()) {
      log.debug(
          "[kb-category-view] view fetch completed tenant={} count={}", tenantCode, views.size());
    }
    return views;
  }

  private static String snippet(byte[] body) {
    String text = new String(body, StandardCharsets.UTF_8).strip();
    return text.length() <= 200 ? text : text.substring(0, 200) + "…";
  }

  @Override
  public void destroy() {
    httpClient.close();
  }
}
