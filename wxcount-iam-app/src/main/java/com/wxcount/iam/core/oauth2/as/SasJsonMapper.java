/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.wxcount.common.json.Jackson;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.jackson.SecurityJacksonModules;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

final class SasJsonMapper {

  private static final Jackson JACKSON = new Jackson(createMapper());

  private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

  private SasJsonMapper() {}

  @SuppressWarnings("PMD.UseProperClassLoader")
  private static ObjectMapper createMapper() {

    tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator.Builder validator =
        tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator.builder()
            .allowIfSubType(Long.class);
    return Jackson.initMapper(
        JsonMapper.builder()
            .addModules(
                SecurityJacksonModules.getModules(SasJsonMapper.class.getClassLoader(), validator))
            .build());
  }

  static String write(Map<String, Object> map) {
    @SuppressWarnings("unchecked")
    Map<String, Object> normalized = (Map<String, Object>) whitelistSafe(map);
    return JACKSON.str(normalized);
  }

  @SuppressWarnings("PMD.UseConcurrentHashMap")
  private static Object whitelistSafe(Object value) {
    if (value instanceof Map<?, ?> map) {
      Map<Object, Object> copy = new LinkedHashMap<>();
      map.forEach((key, val) -> copy.put(key, whitelistSafe(val)));
      return copy;
    }
    if (value instanceof Set<?> set) {
      Set<Object> copy = new LinkedHashSet<>();
      for (Object val : set) {
        copy.add(whitelistSafe(val));
      }
      return copy;
    }
    if (value instanceof Collection<?> collection) {
      List<Object> copy = new ArrayList<>();
      for (Object val : collection) {
        copy.add(whitelistSafe(val));
      }
      return copy;
    }
    return value;
  }

  static Map<String, Object> readMap(String json) {
    return JACKSON.from(json, MAP_TYPE);
  }
}
