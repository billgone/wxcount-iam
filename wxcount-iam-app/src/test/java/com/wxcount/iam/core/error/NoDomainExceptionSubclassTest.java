/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.error;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NoDomainExceptionSubclassTest {

  private static final Path IAM_MAIN = locateIamMain();

  private static final Pattern EXTENDS_EXCEPTION =
      Pattern.compile("\\bclass\\s+\\w*Exception\\b[^{]*\\bextends\\b");

  private static Path locateIamMain() {
    Path candidate = Path.of("").toAbsolutePath();
    for (int i = 0; i < 6; i++) {
      Path main =
          candidate
              .resolve("src")
              .resolve("main")
              .resolve("java")
              .resolve("com")
              .resolve("wxcount")
              .resolve("iam")
              .resolve("core");
      if (Files.isDirectory(main)) {
        return main;
      }
      candidate = candidate.getParent();
      if (candidate == null) {
        break;
      }
    }
    throw new IllegalStateException(
        "cannot locate wxcount-iam-app src/main/java/com/wxcount/iam/core");
  }

  @Test
  @DisplayName("iam core main 无 extends XxxException 自定义异常子类")
  void noDomainExceptionSubclass() throws IOException {
    List<String> offenders = new ArrayList<>();
    try (var stream = Files.walk(IAM_MAIN)) {
      stream
          .filter(p -> p.toString().endsWith(".java"))
          .forEach(
              p -> {
                try {
                  String content = Files.readString(p);
                  if (EXTENDS_EXCEPTION.matcher(content).find()) {
                    offenders.add(IAM_MAIN.relativize(p).toString());
                  }
                } catch (IOException e) {
                  throw new RuntimeException(e);
                }
              });
    }
    assertTrue(
        offenders.isEmpty(),
        "iam core 发现自定义异常子类（应只用 ErrorCode + wxcount-common 异常子类）: " + offenders);
  }
}
