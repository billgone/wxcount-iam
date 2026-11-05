/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class PltProvisioningRequestEnumTest {

  @Test
  @DisplayName("Status.fromString: 有效值大小写不敏感")
  void statusFromString_validValues() {
    assertThat(PltProvisioningRequest.Status.fromString("pending"))
        .isEqualTo(PltProvisioningRequest.Status.PENDING);
    assertThat(PltProvisioningRequest.Status.fromString("PENDING"))
        .isEqualTo(PltProvisioningRequest.Status.PENDING);
    assertThat(PltProvisioningRequest.Status.fromString("Pending"))
        .isEqualTo(PltProvisioningRequest.Status.PENDING);
    assertThat(PltProvisioningRequest.Status.fromString("approved"))
        .isEqualTo(PltProvisioningRequest.Status.APPROVED);
    assertThat(PltProvisioningRequest.Status.fromString("rejected"))
        .isEqualTo(PltProvisioningRequest.Status.REJECTED);
    assertThat(PltProvisioningRequest.Status.fromString("in_progress"))
        .isEqualTo(PltProvisioningRequest.Status.IN_PROGRESS);
    assertThat(PltProvisioningRequest.Status.fromString("completed"))
        .isEqualTo(PltProvisioningRequest.Status.COMPLETED);
    assertThat(PltProvisioningRequest.Status.fromString("failed"))
        .isEqualTo(PltProvisioningRequest.Status.FAILED);
  }

  @Test
  @DisplayName("Status.fromString: null 返回 null")
  void statusFromString_nullReturnsNull() {
    assertThat(PltProvisioningRequest.Status.fromString(null)).isNull();
  }

  @Test
  @DisplayName("Status.fromString: 未知值抛 SystemException")
  void statusFromString_unknownThrows() {
    assertThatThrownBy(() -> PltProvisioningRequest.Status.fromString("unknown"))
        .isInstanceOf(SystemException.class)
        .hasFieldOrPropertyWithValue(
            "errorCode", PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED);
  }

  @Test
  @DisplayName("Status.fromDbValue: 有效值精确匹配")
  void statusFromDbValue_validValues() {
    assertThat(PltProvisioningRequest.Status.fromDbValue("pending"))
        .isEqualTo(PltProvisioningRequest.Status.PENDING);
    assertThat(PltProvisioningRequest.Status.fromDbValue("approved"))
        .isEqualTo(PltProvisioningRequest.Status.APPROVED);
    assertThat(PltProvisioningRequest.Status.fromDbValue("in_progress"))
        .isEqualTo(PltProvisioningRequest.Status.IN_PROGRESS);
    assertThat(PltProvisioningRequest.Status.fromDbValue("completed"))
        .isEqualTo(PltProvisioningRequest.Status.COMPLETED);
    assertThat(PltProvisioningRequest.Status.fromDbValue("failed"))
        .isEqualTo(PltProvisioningRequest.Status.FAILED);
    assertThat(PltProvisioningRequest.Status.fromDbValue("rejected"))
        .isEqualTo(PltProvisioningRequest.Status.REJECTED);
  }

  @Test
  @DisplayName("Status.fromDbValue: null 返回 null")
  void statusFromDbValue_nullReturnsNull() {
    assertThat(PltProvisioningRequest.Status.fromDbValue(null)).isNull();
  }

  @Test
  @DisplayName("Status.fromDbValue: 大小写敏感，不匹配抛异常")
  void statusFromDbValue_caseSensitiveThrows() {
    assertThatThrownBy(() -> PltProvisioningRequest.Status.fromDbValue("PENDING"))
        .isInstanceOf(SystemException.class)
        .hasFieldOrPropertyWithValue(
            "errorCode", PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED);
  }

  @Test
  @DisplayName("Status.getDbValue: 返回正确的小写值")
  void statusGetDbValue() {
    assertThat(PltProvisioningRequest.Status.PENDING.getDbValue()).isEqualTo("pending");
    assertThat(PltProvisioningRequest.Status.APPROVED.getDbValue()).isEqualTo("approved");
    assertThat(PltProvisioningRequest.Status.REJECTED.getDbValue()).isEqualTo("rejected");
    assertThat(PltProvisioningRequest.Status.IN_PROGRESS.getDbValue()).isEqualTo("in_progress");
    assertThat(PltProvisioningRequest.Status.COMPLETED.getDbValue()).isEqualTo("completed");
    assertThat(PltProvisioningRequest.Status.FAILED.getDbValue()).isEqualTo("failed");
  }

  @Test
  @DisplayName("Status.toString: 返回 dbValue")
  void statusToString() {
    assertThat(PltProvisioningRequest.Status.PENDING.toString()).isEqualTo("pending");
    assertThat(PltProvisioningRequest.Status.COMPLETED.toString()).isEqualTo("completed");
  }

  @Test
  @DisplayName("RequestType.fromString: 有效值大小写不敏感")
  void requestTypeFromString_validValues() {
    assertThat(PltProvisioningRequest.RequestType.fromString("create_tenant"))
        .isEqualTo(PltProvisioningRequest.RequestType.CREATE_TENANT);
    assertThat(PltProvisioningRequest.RequestType.fromString("CREATE_TENANT"))
        .isEqualTo(PltProvisioningRequest.RequestType.CREATE_TENANT);
    assertThat(PltProvisioningRequest.RequestType.fromString("resize_storage"))
        .isEqualTo(PltProvisioningRequest.RequestType.RESIZE_STORAGE);
    assertThat(PltProvisioningRequest.RequestType.fromString("change_plan"))
        .isEqualTo(PltProvisioningRequest.RequestType.CHANGE_PLAN);
    assertThat(PltProvisioningRequest.RequestType.fromString("purge_data"))
        .isEqualTo(PltProvisioningRequest.RequestType.PURGE_DATA);
    assertThat(PltProvisioningRequest.RequestType.fromString("toggle_status"))
        .isEqualTo(PltProvisioningRequest.RequestType.TOGGLE_STATUS);
  }

  @Test
  @DisplayName("RequestType.fromString: null 返回 null")
  void requestTypeFromString_nullReturnsNull() {
    assertThat(PltProvisioningRequest.RequestType.fromString(null)).isNull();
  }

  @Test
  @DisplayName("RequestType.fromString: 未知值抛 SystemException")
  void requestTypeFromString_unknownThrows() {
    assertThatThrownBy(() -> PltProvisioningRequest.RequestType.fromString("unknown"))
        .isInstanceOf(SystemException.class)
        .hasFieldOrPropertyWithValue(
            "errorCode", PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED);
  }

  @Test
  @DisplayName("RequestType.fromDbValue: 有效值精确匹配")
  void requestTypeFromDbValue_validValues() {
    assertThat(PltProvisioningRequest.RequestType.fromDbValue("create_tenant"))
        .isEqualTo(PltProvisioningRequest.RequestType.CREATE_TENANT);
    assertThat(PltProvisioningRequest.RequestType.fromDbValue("resize_storage"))
        .isEqualTo(PltProvisioningRequest.RequestType.RESIZE_STORAGE);
    assertThat(PltProvisioningRequest.RequestType.fromDbValue("change_plan"))
        .isEqualTo(PltProvisioningRequest.RequestType.CHANGE_PLAN);
    assertThat(PltProvisioningRequest.RequestType.fromDbValue("purge_data"))
        .isEqualTo(PltProvisioningRequest.RequestType.PURGE_DATA);
    assertThat(PltProvisioningRequest.RequestType.fromDbValue("toggle_status"))
        .isEqualTo(PltProvisioningRequest.RequestType.TOGGLE_STATUS);
  }

  @Test
  @DisplayName("RequestType.fromDbValue: null 返回 null")
  void requestTypeFromDbValue_nullReturnsNull() {
    assertThat(PltProvisioningRequest.RequestType.fromDbValue(null)).isNull();
  }

  @Test
  @DisplayName("RequestType.fromDbValue: 大小写敏感，不匹配抛异常")
  void requestTypeFromDbValue_caseSensitiveThrows() {
    assertThatThrownBy(() -> PltProvisioningRequest.RequestType.fromDbValue("CREATE_TENANT"))
        .isInstanceOf(SystemException.class)
        .hasFieldOrPropertyWithValue(
            "errorCode", PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED);
  }

  @Test
  @DisplayName("RequestType.getDbValue: 返回正确的小写值")
  void requestTypeGetDbValue() {
    assertThat(PltProvisioningRequest.RequestType.CREATE_TENANT.getDbValue())
        .isEqualTo("create_tenant");
    assertThat(PltProvisioningRequest.RequestType.RESIZE_STORAGE.getDbValue())
        .isEqualTo("resize_storage");
    assertThat(PltProvisioningRequest.RequestType.CHANGE_PLAN.getDbValue())
        .isEqualTo("change_plan");
    assertThat(PltProvisioningRequest.RequestType.PURGE_DATA.getDbValue()).isEqualTo("purge_data");
    assertThat(PltProvisioningRequest.RequestType.TOGGLE_STATUS.getDbValue())
        .isEqualTo("toggle_status");
  }

  @Test
  @DisplayName("RequestType.toString: 返回 dbValue")
  void requestTypeToString() {
    assertThat(PltProvisioningRequest.RequestType.CREATE_TENANT.toString())
        .isEqualTo("create_tenant");
    assertThat(PltProvisioningRequest.RequestType.TOGGLE_STATUS.toString())
        .isEqualTo("toggle_status");
  }

  @Test
  @DisplayName("StatusConverter: convertToDatabaseColumn 和 convertToEntityAttribute")
  void statusConverter() {
    PltProvisioningRequest.StatusConverter converter = new PltProvisioningRequest.StatusConverter();

    assertThat(converter.convertToDatabaseColumn(PltProvisioningRequest.Status.PENDING))
        .isEqualTo("pending");
    assertThat(converter.convertToDatabaseColumn(PltProvisioningRequest.Status.COMPLETED))
        .isEqualTo("completed");
    assertThat(converter.convertToDatabaseColumn(null)).isNull();

    assertThat(converter.convertToEntityAttribute("pending"))
        .isEqualTo(PltProvisioningRequest.Status.PENDING);
    assertThat(converter.convertToEntityAttribute("failed"))
        .isEqualTo(PltProvisioningRequest.Status.FAILED);
    assertThat(converter.convertToEntityAttribute(null)).isNull();
  }

  @Test
  @DisplayName("RequestTypeConverter: convertToDatabaseColumn 和 convertToEntityAttribute")
  void requestTypeConverter() {
    PltProvisioningRequest.RequestTypeConverter converter =
        new PltProvisioningRequest.RequestTypeConverter();

    assertThat(converter.convertToDatabaseColumn(PltProvisioningRequest.RequestType.CREATE_TENANT))
        .isEqualTo("create_tenant");
    assertThat(converter.convertToDatabaseColumn(PltProvisioningRequest.RequestType.TOGGLE_STATUS))
        .isEqualTo("toggle_status");
    assertThat(converter.convertToDatabaseColumn(null)).isNull();

    assertThat(converter.convertToEntityAttribute("create_tenant"))
        .isEqualTo(PltProvisioningRequest.RequestType.CREATE_TENANT);
    assertThat(converter.convertToEntityAttribute("purge_data"))
        .isEqualTo(PltProvisioningRequest.RequestType.PURGE_DATA);
    assertThat(converter.convertToEntityAttribute(null)).isNull();
  }

  @Test
  @DisplayName("StatusDbValueSerializer: 序列化 Status 为 dbValue")
  void statusDbValueSerializer() throws Exception {
    PltProvisioningRequest.Status.StatusDbValueSerializer serializer =
        new PltProvisioningRequest.Status.StatusDbValueSerializer();
    ObjectMapper mapper = new ObjectMapper();

    String json = mapper.writeValueAsString(PltProvisioningRequest.Status.PENDING);
    assertThat(json).isEqualTo("\"pending\"");
  }

  @Test
  @DisplayName("StatusDbValueDeserializer: 反序列化 dbValue 为 Status")
  void statusDbValueDeserializer_valid() throws Exception {
    PltProvisioningRequest.Status.StatusDbValueDeserializer deserializer =
        new PltProvisioningRequest.Status.StatusDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"pending\"");
    parser.nextToken();
    PltProvisioningRequest.Status result = deserializer.deserialize(parser, context);
    assertThat(result).isEqualTo(PltProvisioningRequest.Status.PENDING);
  }

  @Test
  @DisplayName("StatusDbValueDeserializer: 空字符串返回 null")
  void statusDbValueDeserializer_emptyReturnsNull() throws Exception {
    PltProvisioningRequest.Status.StatusDbValueDeserializer deserializer =
        new PltProvisioningRequest.Status.StatusDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"\"");
    parser.nextToken();
    PltProvisioningRequest.Status result = deserializer.deserialize(parser, context);
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("StatusDbValueDeserializer: 大小写不敏感匹配")
  void statusDbValueDeserializer_caseInsensitive() throws Exception {
    PltProvisioningRequest.Status.StatusDbValueDeserializer deserializer =
        new PltProvisioningRequest.Status.StatusDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"PENDING\"");
    parser.nextToken();
    PltProvisioningRequest.Status result = deserializer.deserialize(parser, context);
    assertThat(result).isEqualTo(PltProvisioningRequest.Status.PENDING);
  }

  @Test
  @DisplayName("StatusDbValueDeserializer: 未知值抛 SystemException")
  void statusDbValueDeserializer_unknownThrows() {
    PltProvisioningRequest.Status.StatusDbValueDeserializer deserializer =
        new PltProvisioningRequest.Status.StatusDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"unknown\"");
    parser.nextToken();
    assertThatThrownBy(() -> deserializer.deserialize(parser, context))
        .isInstanceOf(SystemException.class)
        .hasFieldOrPropertyWithValue(
            "errorCode", PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED);
  }

  @Test
  @DisplayName("RequestTypeDbValueSerializer: 序列化 RequestType 为 dbValue")
  void requestTypeDbValueSerializer() throws Exception {
    PltProvisioningRequest.RequestType.RequestTypeDbValueSerializer serializer =
        new PltProvisioningRequest.RequestType.RequestTypeDbValueSerializer();
    ObjectMapper mapper = new ObjectMapper();

    String json = mapper.writeValueAsString(PltProvisioningRequest.RequestType.CREATE_TENANT);
    assertThat(json).isEqualTo("\"create_tenant\"");
  }

  @Test
  @DisplayName("RequestTypeDbValueDeserializer: 反序列化 dbValue 为 RequestType")
  void requestTypeDbValueDeserializer_valid() throws Exception {
    PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer deserializer =
        new PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"create_tenant\"");
    parser.nextToken();
    PltProvisioningRequest.RequestType result = deserializer.deserialize(parser, context);
    assertThat(result).isEqualTo(PltProvisioningRequest.RequestType.CREATE_TENANT);
  }

  @Test
  @DisplayName("RequestTypeDbValueDeserializer: 空字符串返回 null")
  void requestTypeDbValueDeserializer_emptyReturnsNull() throws Exception {
    PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer deserializer =
        new PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"\"");
    parser.nextToken();
    PltProvisioningRequest.RequestType result = deserializer.deserialize(parser, context);
    assertThat(result).isNull();
  }

  @Test
  @DisplayName("RequestTypeDbValueDeserializer: 大小写不敏感匹配")
  void requestTypeDbValueDeserializer_caseInsensitive() throws Exception {
    PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer deserializer =
        new PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"CREATE_TENANT\"");
    parser.nextToken();
    PltProvisioningRequest.RequestType result = deserializer.deserialize(parser, context);
    assertThat(result).isEqualTo(PltProvisioningRequest.RequestType.CREATE_TENANT);
  }

  @Test
  @DisplayName("RequestTypeDbValueDeserializer: 未知值抛 SystemException")
  void requestTypeDbValueDeserializer_unknownThrows() {
    PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer deserializer =
        new PltProvisioningRequest.RequestType.RequestTypeDbValueDeserializer();

    DeserializationContext context = mock(DeserializationContext.class);
    JsonParser parser = mapper.createParser("\"unknown\"");
    parser.nextToken();
    assertThatThrownBy(() -> deserializer.deserialize(parser, context))
        .isInstanceOf(SystemException.class)
        .hasFieldOrPropertyWithValue(
            "errorCode", PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED);
  }

  private static ObjectMapper mapper = new ObjectMapper();
}
