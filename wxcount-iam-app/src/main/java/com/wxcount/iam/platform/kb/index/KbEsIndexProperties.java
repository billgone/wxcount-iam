package com.wxcount.iam.platform.kb.index;

import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "tangka.kb")
public class KbEsIndexProperties {

  static final String DEFAULT_INDEX_PATTERN = "tenant_%s_knowledge";

  static final String DEFAULT_WIKI_INDEX_PATTERN = "tenant_%s_wiki";

  private String esIndexPattern = DEFAULT_INDEX_PATTERN;

  private String esIndexPatternWiki = DEFAULT_WIKI_INDEX_PATTERN;

  public String resolveIndexName(String tenantCode) {
    return resolveIndexName(esIndexPattern, tenantCode, "tangka.kb.es-index-pattern");
  }

  public String resolveWikiIndexName(String tenantCode) {
    return resolveIndexName(esIndexPatternWiki, tenantCode, "tangka.kb.es-index-pattern-wiki");
  }

  private static String resolveIndexName(String pattern, String tenantCode, String propertyKey) {
    if (pattern == null || !pattern.contains("%s")) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          propertyKey + " 必须含 %s 占位（如 tenant_%s_knowledge），收到: " + pattern);
    }
    return String.format(java.util.Locale.ROOT, pattern, tenantCode);
  }
}
