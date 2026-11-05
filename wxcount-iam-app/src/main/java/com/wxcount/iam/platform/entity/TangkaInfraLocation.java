/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "tangka_infra_location")
public class TangkaInfraLocation {

  @Id
  @Column(name = "tenant_id", length = 64, nullable = false)
  private String tenantId;

  @Column(name = "db_schema", nullable = false)
  private String dbSchema;

  @Column(name = "es_index_prefix", nullable = false)
  private String esIndexPrefix;

  @Column(name = "minio_bucket", nullable = false)
  private String minioBucket;

  @Column(name = "redis_prefix", nullable = false)
  private String redisPrefix;

  @Column(name = "hatchet_tenant_key", nullable = false)
  private String hatchetTenantKey;

  @Column(name = "hatchet_tenant_id", length = 36)
  private String hatchetTenantId;

  @Column(name = "hatchet_token", columnDefinition = "text")
  private String hatchetToken;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String v) {
    tenantId = v;
  }

  public String getDbSchema() {
    return dbSchema;
  }

  public void setDbSchema(String v) {
    dbSchema = v;
  }

  public String getEsIndexPrefix() {
    return esIndexPrefix;
  }

  public void setEsIndexPrefix(String v) {
    esIndexPrefix = v;
  }

  public String getMinioBucket() {
    return minioBucket;
  }

  public void setMinioBucket(String v) {
    minioBucket = v;
  }

  public String getRedisPrefix() {
    return redisPrefix;
  }

  public void setRedisPrefix(String v) {
    redisPrefix = v;
  }

  public String getHatchetTenantKey() {
    return hatchetTenantKey;
  }

  public void setHatchetTenantKey(String v) {
    hatchetTenantKey = v;
  }

  public String getHatchetTenantId() {
    return hatchetTenantId;
  }

  public void setHatchetTenantId(String v) {
    hatchetTenantId = v;
  }

  public String getHatchetToken() {
    return hatchetToken;
  }

  public void setHatchetToken(String v) {
    hatchetToken = v;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }
}
