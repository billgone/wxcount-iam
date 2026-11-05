/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.provisioner;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ElasticsearchIndicesClient;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.framework.condition.ConditionalOnTenantRouting;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.kb.index.KbEsIndexProperties;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnTenantRouting
public class EsIndexProvisioner {

  public static final List<String> TENANT_LOGICAL_INDICES = List.of("knowledge", "wiki");

  private final ObjectProvider<ElasticsearchClient> esClientProvider;

  private final KbEsIndexProperties esIndexProperties;

  public EsIndexProvisioner(
      ObjectProvider<ElasticsearchClient> esClientProvider, KbEsIndexProperties esIndexProperties) {
    this.esClientProvider = esClientProvider;
    this.esIndexProperties = esIndexProperties;
  }

  private List<String> physicalIndexNames(String tenantCode) {
    return List.of(
        esIndexProperties.resolveIndexName(tenantCode),
        esIndexProperties.resolveWikiIndexName(tenantCode));
  }

  @SuppressWarnings("PMD.CloseResource")
  public List<String> createTenantIndices(String tenantCode) {
    validateTenantCode(tenantCode);
    ElasticsearchClient client = esClientProvider.getIfAvailable();
    if (client == null) {
      throw new SystemException(
          PlatformErrorCode.ES_INDEX_CREATE_FAILED,
          "ElasticsearchClient not wired (wxcount.infra.es not enabled)");
    }
    ElasticsearchIndicesClient indices = client.indices();
    return physicalIndexNames(tenantCode).stream()
        .map(physical -> createIndexSafely(indices, physical))
        .toList();
  }

  @SuppressWarnings("PMD.CloseResource")
  public List<String> deleteTenantIndices(String tenantCode) {
    validateTenantCode(tenantCode);
    ElasticsearchClient client = esClientProvider.getIfAvailable();
    if (client == null) {

      return List.of();
    }
    ElasticsearchIndicesClient indices = client.indices();
    return physicalIndexNames(tenantCode).stream()
        .map(physical -> deleteIndexSafely(indices, physical))
        .toList();
  }

  private static void validateTenantCode(String tenantCode) {
    if (tenantCode == null || tenantCode.isBlank()) {
      throw new BadRequestException(SystemErrorCode.INVALID_ARGUMENT, "tenantCode is required");
    }
    if (!tenantCode.matches("^[a-zA-Z][a-zA-Z0-9_]*$")) {
      throw new BadRequestException(
          SystemErrorCode.INVALID_ARGUMENT,
          "tenantCode invalid format: only letters/digits/underscores allowed, and the first"
              + " character must be a letter. got: "
              + tenantCode);
    }
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  private String deleteIndexSafely(ElasticsearchIndicesClient indices, String physical) {
    try {
      indices.delete(b -> b.index(physical));
      return physical;
    } catch (ElasticsearchException e) {

      if (e.error() != null && "index_not_found_exception".equals(e.error().type())) {
        return physical;
      }
      throw new SystemException(
          PlatformErrorCode.ES_INDEX_CREATE_FAILED,
          "Failed to delete ES index '" + physical + "': " + e.getMessage(),
          e);
    } catch (Exception e) {
      throw new SystemException(
          PlatformErrorCode.ES_INDEX_CREATE_FAILED,
          "Failed to delete ES index '" + physical + "': " + e.getMessage(),
          e);
    }
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  private String createIndexSafely(ElasticsearchIndicesClient indices, String physical) {
    try {
      indices.create(CreateIndexRequest.of(b -> b.index(physical)));
      return physical;
    } catch (ElasticsearchException e) {

      if (e.error() != null && "resource_already_exists_exception".equals(e.error().type())) {
        return physical;
      }
      throw new SystemException(
          PlatformErrorCode.ES_INDEX_CREATE_FAILED,
          "Failed to create ES index '" + physical + "': " + e.getMessage(),
          e);
    } catch (Exception e) {
      throw new SystemException(
          PlatformErrorCode.ES_INDEX_CREATE_FAILED,
          "Failed to create ES index '" + physical + "': " + e.getMessage(),
          e);
    }
  }
}
