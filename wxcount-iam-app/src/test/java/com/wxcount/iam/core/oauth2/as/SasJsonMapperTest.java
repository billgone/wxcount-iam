/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("SasJsonMapper：metadata 序列化往返（Long claim 白名单放行）")
class SasJsonMapperTest {

  @Test
  @DisplayName("含 Long 的 claims metadata（平台 access token 真实形态）可无损往返——Long 保型不落 String")
  void longClaimMetadata_roundTrips() {
    Map<String, Object> claims = new LinkedHashMap<>();
    claims.put("roles", List.of("PLATFORM_ADMIN", "SUPER_ADMIN"));
    claims.put("admin_id", 42L);
    claims.put("aud", List.of("tangka-platform"));

    Map<String, Object> back = SasJsonMapper.readMap(SasJsonMapper.write(claims));

    assertEquals(List.of("PLATFORM_ADMIN", "SUPER_ADMIN"), back.get("roles"));
    assertEquals(42L, back.get("admin_id"));
    assertEquals(List.of("tangka-platform"), back.get("aud"));
  }

  @Test
  @DisplayName("标量形态往返：Integer/Boolean/Double 裸写直通，String 保型")
  void scalarMetadata_roundTrips() {
    Map<String, Object> metadata = new LinkedHashMap<>();
    metadata.put("count", 7);
    metadata.put("invalidated", Boolean.TRUE);
    metadata.put("ratio", 1.5);
    metadata.put("note", "plain");

    Map<String, Object> back = SasJsonMapper.readMap(SasJsonMapper.write(metadata));

    assertEquals(7, back.get("count"));
    assertEquals(Boolean.TRUE, back.get("invalidated"));
    assertEquals(1.5, back.get("ratio"));
    assertEquals("plain", back.get("note"));
  }
}
