/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.provisioner;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.platform.kb.index.KbEsIndexProperties;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.ObjectProvider;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EsIndexProvisionerTest {

  @Mock
  private ObjectProvider<co.elastic.clients.elasticsearch.ElasticsearchClient> esClientProvider;

  @Mock private co.elastic.clients.elasticsearch.ElasticsearchClient esClient;

  @Mock private co.elastic.clients.elasticsearch.indices.ElasticsearchIndicesClient indicesClient;

  private EsIndexProvisioner provisioner;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    provisioner = new EsIndexProvisioner(esClientProvider, new KbEsIndexProperties());
  }

  @Test
  @DisplayName("createTenantIndices: tenantCode=null → 400 INVALID_ARGUMENT")
  void createTenantIndices_blankTenantCode_throws() {
    assertThrows(BadRequestException.class, () -> provisioner.createTenantIndices(null));
    assertThrows(BadRequestException.class, () -> provisioner.createTenantIndices(""));
    verify(esClientProvider, never()).getIfAvailable();
  }

  @Test
  @DisplayName("createTenantIndices: ES client 未装配 → SystemException (PLT-5005)")
  void createTenantIndices_noEsClient_throws() {
    when(esClientProvider.getIfAvailable()).thenReturn(null);
    SystemException ex =
        assertThrows(SystemException.class, () -> provisioner.createTenantIndices("test"));
    assertEquals("PLT-5005", ex.getErrorCode().code());
  }

  @Test
  @DisplayName("createTenantIndices: 成功创建 2 个 index")
  void createTenantIndices_success() throws Exception {
    when(esClientProvider.getIfAvailable()).thenReturn(esClient);
    when(esClient.indices()).thenReturn(indicesClient);

    List<String> result = provisioner.createTenantIndices("mytenant");

    assertEquals(2, result.size());
    assertTrue(result.contains("tenant_mytenant_knowledge"));
    assertTrue(result.contains("tenant_mytenant_wiki"));

    ArgumentCaptor<co.elastic.clients.elasticsearch.indices.CreateIndexRequest> createCaptor =
        ArgumentCaptor.forClass(co.elastic.clients.elasticsearch.indices.CreateIndexRequest.class);
    verify(indicesClient, times(2)).create(createCaptor.capture());
    assertEquals(
        List.of("tenant_mytenant_knowledge", "tenant_mytenant_wiki"),
        createCaptor.getAllValues().stream()
            .map(co.elastic.clients.elasticsearch.indices.CreateIndexRequest::index)
            .toList());
  }

  @Test
  @DisplayName("createTenantIndices: 非幂等异常 → SystemException")
  void createTenantIndices_nonIdempotentException_throws() throws Exception {
    when(esClientProvider.getIfAvailable()).thenReturn(esClient);
    when(esClient.indices()).thenReturn(indicesClient);

    when(indicesClient.create(
            any(co.elastic.clients.elasticsearch.indices.CreateIndexRequest.class)))
        .thenThrow(new RuntimeException("connection refused"));

    assertThrows(SystemException.class, () -> provisioner.createTenantIndices("mytenant"));
  }

  @Test
  @DisplayName("createTenantIndices: tenantCode 含非法字符（短横线） → BadRequestException（M5 修复验证）")
  void createTenantIndices_invalidTenantCode_throws() {
    assertThrows(BadRequestException.class, () -> provisioner.createTenantIndices("bad-name"));
    assertThrows(BadRequestException.class, () -> provisioner.createTenantIndices("123abc"));
    assertThrows(BadRequestException.class, () -> provisioner.createTenantIndices("tenant.code"));
    verify(esClientProvider, never()).getIfAvailable();
  }

  @Test
  @DisplayName("deleteTenantIndices: tenantCode=null → 400 INVALID_ARGUMENT")
  void deleteTenantIndices_blankTenantCode_throws() {
    assertThrows(BadRequestException.class, () -> provisioner.deleteTenantIndices(null));
    assertThrows(BadRequestException.class, () -> provisioner.deleteTenantIndices(""));
    verify(esClientProvider, never()).getIfAvailable();
  }

  @Test
  @DisplayName("deleteTenantIndices: ES client 未装配 → 返回空列表（幂等跳过）")
  void deleteTenantIndices_noEsClient_returnsEmpty() {
    when(esClientProvider.getIfAvailable()).thenReturn(null);
    List<String> result = provisioner.deleteTenantIndices("test");
    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("deleteTenantIndices: 成功删除 2 个 index")
  void deleteTenantIndices_success() throws Exception {
    when(esClientProvider.getIfAvailable()).thenReturn(esClient);
    when(esClient.indices()).thenReturn(indicesClient);

    List<String> result = provisioner.deleteTenantIndices("mytenant");

    assertEquals(2, result.size());
    assertTrue(result.contains("tenant_mytenant_knowledge"));
    assertTrue(result.contains("tenant_mytenant_wiki"));

    @SuppressWarnings("rawtypes")
    ArgumentCaptor<java.util.function.Function> deleteCaptor =
        ArgumentCaptor.forClass(java.util.function.Function.class);
    verify(indicesClient, times(2)).delete(deleteCaptor.capture());
    assertEquals(
        List.of("tenant_mytenant_knowledge", "tenant_mytenant_wiki"),
        deleteCaptor.getAllValues().stream()
            .map(
                fn -> {
                  Object builder =
                      fn.apply(
                          new co.elastic.clients.elasticsearch.indices.DeleteIndexRequest
                              .Builder());
                  return ((co.elastic.clients.util.ObjectBuilder<
                              co.elastic.clients.elasticsearch.indices.DeleteIndexRequest>)
                          builder)
                      .build()
                      .index();
                })
            .flatMap(java.util.List::stream)
            .toList());
  }

  @Test
  @DisplayName("deleteTenantIndices: 非幂等异常 → SystemException")
  void deleteTenantIndices_nonIdempotentException_throws() throws Exception {
    when(esClientProvider.getIfAvailable()).thenReturn(esClient);
    when(esClient.indices()).thenReturn(indicesClient);

    when(indicesClient.delete(any(java.util.function.Function.class)))
        .thenThrow(new RuntimeException("connection refused"));

    assertThrows(SystemException.class, () -> provisioner.deleteTenantIndices("mytenant"));
  }

  @Test
  @DisplayName("deleteTenantIndices: tenantCode 含非法字符（短横线） → BadRequestException（M5 修复验证）")
  void deleteTenantIndices_invalidTenantCode_throws() {
    assertThrows(BadRequestException.class, () -> provisioner.deleteTenantIndices("bad-name"));
    assertThrows(BadRequestException.class, () -> provisioner.deleteTenantIndices("123abc"));
    assertThrows(BadRequestException.class, () -> provisioner.deleteTenantIndices("tenant.code"));
    verify(esClientProvider, never()).getIfAvailable();
  }

  @Test
  @DisplayName("TENANT_LOGICAL_INDICES: 包含 knowledge 和 wiki")
  void tenantLogicalIndices_containsExpectedValues() {
    assertTrue(EsIndexProvisioner.TENANT_LOGICAL_INDICES.contains("knowledge"));
    assertTrue(EsIndexProvisioner.TENANT_LOGICAL_INDICES.contains("wiki"));
    assertEquals(2, EsIndexProvisioner.TENANT_LOGICAL_INDICES.size());
  }

  @Test
  @DisplayName("createTenantIndices: slot pattern 带 kg- 前缀 → 用解析名建索引（slot 通配内）")
  void createTenantIndices_slotPatternPrefix_usesResolvedNames() throws Exception {

    KbEsIndexProperties slotProps = new KbEsIndexProperties();
    slotProps.setEsIndexPattern("kg-a1b2c3d4-tenant_%s_knowledge_s1");
    slotProps.setEsIndexPatternWiki("kg-a1b2c3d4-tenant_%s_wiki_s1");
    EsIndexProvisioner slotProvisioner = new EsIndexProvisioner(esClientProvider, slotProps);
    when(esClientProvider.getIfAvailable()).thenReturn(esClient);
    when(esClient.indices()).thenReturn(indicesClient);

    List<String> result = slotProvisioner.createTenantIndices("mytenant");

    assertEquals(2, result.size());
    assertTrue(result.contains("kg-a1b2c3d4-tenant_mytenant_knowledge_s1"));
    assertTrue(result.contains("kg-a1b2c3d4-tenant_mytenant_wiki_s1"));

    ArgumentCaptor<co.elastic.clients.elasticsearch.indices.CreateIndexRequest> createCaptor =
        ArgumentCaptor.forClass(co.elastic.clients.elasticsearch.indices.CreateIndexRequest.class);
    verify(indicesClient, times(2)).create(createCaptor.capture());
    assertEquals(
        List.of("kg-a1b2c3d4-tenant_mytenant_knowledge_s1", "kg-a1b2c3d4-tenant_mytenant_wiki_s1"),
        createCaptor.getAllValues().stream()
            .map(co.elastic.clients.elasticsearch.indices.CreateIndexRequest::index)
            .toList());
  }
}
