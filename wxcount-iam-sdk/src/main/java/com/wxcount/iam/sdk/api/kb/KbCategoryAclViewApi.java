/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.kb;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;

public interface KbCategoryAclViewApi {

  List<KbCategoryAclView> listAllForAcl();

  record KbCategoryAclView(
      @NotNull @Positive Long id,
      @NotBlank
          @Pattern(
              regexp = "[0-9]+(\\.[0-9]+)*",
              message = "path must be dot-separated numeric labels")
          String path,
      String ownerTeamId,
      String effectiveOwnerTeamId,
      String ownerUserId) {}
}
