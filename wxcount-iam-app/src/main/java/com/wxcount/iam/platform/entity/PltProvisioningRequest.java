/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import com.wxcount.common.exception.SystemException;
import com.wxcount.iam.core.framework.data.BaseEntity;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Converter;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.deser.std.StdDeserializer;
import tools.jackson.databind.ser.std.StdSerializer;

@Entity
@Table(name = "plt_provisioning_request")
public class PltProvisioningRequest extends BaseEntity {

  @JsonSerialize(using = Status.StatusDbValueSerializer.class)
  @JsonDeserialize(using = Status.StatusDbValueDeserializer.class)
  public enum Status {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    IN_PROGRESS("in_progress"),
    TRIGGERED("triggered"),
    COMPLETED("completed"),
    FAILED("failed");

    private final String dbValue;

    Status(String dbValue) {
      this.dbValue = dbValue;
    }

    public String getDbValue() {
      return dbValue;
    }

    @Override
    public String toString() {
      return dbValue;
    }

    public static Status fromString(String value) {
      if (value == null) {
        return null;
      }
      for (Status s : values()) {
        if (s.dbValue.equalsIgnoreCase(value)) {
          return s;
        }
      }
      throw new SystemException(
          PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED,
          "Unknown plt_provisioning_request.status value: " + value);
    }

    static Status fromDbValue(String dbValue) {
      if (dbValue == null) {
        return null;
      }
      for (Status s : values()) {
        if (s.dbValue.equals(dbValue)) {
          return s;
        }
      }
      throw new SystemException(
          PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED,
          "Unknown plt_provisioning_request.status value: " + dbValue);
    }

    public static class StatusDbValueSerializer extends StdSerializer<Status> {
      public StatusDbValueSerializer() {
        super(Status.class);
      }

      @Override
      @SuppressWarnings("pmd:AvoidUncheckedExceptionsInSignatures")
      public void serialize(Status value, JsonGenerator gen, SerializationContext ctxt)
          throws tools.jackson.core.JacksonException {
        gen.writeString(value.getDbValue());
      }
    }

    public static class StatusDbValueDeserializer extends StdDeserializer<Status> {
      public StatusDbValueDeserializer() {
        super(Status.class);
      }

      @Override
      @SuppressWarnings("pmd:AvoidUncheckedExceptionsInSignatures")
      public Status deserialize(JsonParser p, DeserializationContext ctxt)
          throws tools.jackson.core.JacksonException {
        String text = p.getText();
        if (text == null || text.isBlank()) {
          return null;
        }
        for (Status s : values()) {
          if (s.dbValue.equalsIgnoreCase(text)) {
            return s;
          }
        }
        throw new SystemException(
            PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED,
            "Unknown plt_provisioning_request.status value: " + text);
      }
    }
  }

  @JsonSerialize(using = RequestType.RequestTypeDbValueSerializer.class)
  @JsonDeserialize(using = RequestType.RequestTypeDbValueDeserializer.class)
  public enum RequestType {
    CREATE_TENANT("create_tenant"),
    DELETE_TENANT("delete_tenant"),
    RESIZE_STORAGE("resize_storage"),
    CHANGE_PLAN("change_plan"),
    PURGE_DATA("purge_data"),
    TOGGLE_STATUS("toggle_status");

    private final String dbValue;

    RequestType(String dbValue) {
      this.dbValue = dbValue;
    }

    public String getDbValue() {
      return dbValue;
    }

    @Override
    public String toString() {
      return dbValue;
    }

    public static RequestType fromString(String value) {
      if (value == null) {
        return null;
      }
      for (RequestType t : values()) {
        if (t.dbValue.equalsIgnoreCase(value)) {
          return t;
        }
      }
      throw new SystemException(
          PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED,
          "Unknown plt_provisioning_request.request_type value: " + value);
    }

    static RequestType fromDbValue(String dbValue) {
      if (dbValue == null) {
        return null;
      }
      for (RequestType t : values()) {
        if (t.dbValue.equals(dbValue)) {
          return t;
        }
      }
      throw new SystemException(
          PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED,
          "Unknown plt_provisioning_request.request_type value: " + dbValue);
    }

    public static class RequestTypeDbValueSerializer extends StdSerializer<RequestType> {
      public RequestTypeDbValueSerializer() {
        super(RequestType.class);
      }

      @Override
      @SuppressWarnings("pmd:AvoidUncheckedExceptionsInSignatures")
      public void serialize(RequestType value, JsonGenerator gen, SerializationContext ctxt)
          throws tools.jackson.core.JacksonException {
        gen.writeString(value.getDbValue());
      }
    }

    public static class RequestTypeDbValueDeserializer extends StdDeserializer<RequestType> {
      public RequestTypeDbValueDeserializer() {
        super(RequestType.class);
      }

      @Override
      @SuppressWarnings("pmd:AvoidUncheckedExceptionsInSignatures")
      public RequestType deserialize(JsonParser p, DeserializationContext ctxt)
          throws tools.jackson.core.JacksonException {
        String text = p.getText();
        if (text == null || text.isBlank()) {
          return null;
        }
        for (RequestType t : values()) {
          if (t.dbValue.equalsIgnoreCase(text)) {
            return t;
          }
        }
        throw new SystemException(
            PlatformErrorCode.PROVISIONING_REQUEST_DRIFT_DETECTED,
            "Unknown plt_provisioning_request.request_type value: " + text);
      }
    }
  }

  @Converter
  public static class StatusConverter implements AttributeConverter<Status, String> {
    @Override
    public String convertToDatabaseColumn(Status a) {
      return a == null ? null : a.getDbValue();
    }

    @Override
    public Status convertToEntityAttribute(String d) {
      return Status.fromDbValue(d);
    }
  }

  @Converter
  public static class RequestTypeConverter implements AttributeConverter<RequestType, String> {
    @Override
    public String convertToDatabaseColumn(RequestType a) {
      return a == null ? null : a.getDbValue();
    }

    @Override
    public RequestType convertToEntityAttribute(String d) {
      return RequestType.fromDbValue(d);
    }
  }

  @Column(name = "requested_by_admin_id", nullable = false)
  private Long requestedByAdminId;

  @Column(name = "tenant_code", length = 64)
  private String tenantCode;

  @Column(name = "tenant_name", length = 255)
  private String tenantName;

  @Column(name = "request_type", nullable = false, length = 64)
  @Convert(converter = RequestTypeConverter.class)
  private RequestType requestType;

  @Column(name = "status", nullable = false, length = 32)
  @Convert(converter = StatusConverter.class)
  private Status status = Status.PENDING;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "payload", columnDefinition = "jsonb")
  private JsonNode payload;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "result", columnDefinition = "jsonb")
  private JsonNode result;

  @Column(name = "processed_by_admin_id")
  private Long processedByAdminId;

  @Column(name = "processed_at")
  private OffsetDateTime processedAt;

  @Column(name = "error_message", columnDefinition = "text")
  private String errorMessage;

  public Long getRequestedByAdminId() {
    return requestedByAdminId;
  }

  public void setRequestedByAdminId(Long v) {
    requestedByAdminId = v;
  }

  public String getTenantCode() {
    return tenantCode;
  }

  public void setTenantCode(String v) {
    tenantCode = v;
  }

  public String getTenantName() {
    return tenantName;
  }

  public void setTenantName(String v) {
    tenantName = v;
  }

  public RequestType getRequestType() {
    return requestType;
  }

  public void setRequestType(RequestType v) {
    requestType = v;
  }

  public Status getStatus() {
    return status;
  }

  public void setStatus(Status v) {
    status = v;
  }

  public JsonNode getPayload() {
    return payload;
  }

  public void setPayload(JsonNode v) {
    payload = v;
  }

  public JsonNode getResult() {
    return result;
  }

  public void setResult(JsonNode v) {
    result = v;
  }

  public Long getProcessedByAdminId() {
    return processedByAdminId;
  }

  public void setProcessedByAdminId(Long v) {
    processedByAdminId = v;
  }

  public OffsetDateTime getProcessedAt() {
    return processedAt;
  }

  public void setProcessedAt(OffsetDateTime v) {
    processedAt = v;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String v) {
    errorMessage = v;
  }
}
