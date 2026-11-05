/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.dto.iam.acl;

import com.wxcount.iam.sdk.api.kb.KbCategoryAclViewApi.KbCategoryAclView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record VisibleCategoriesRequest(
    @NotBlank String tenantCode,
    @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_-]{21}", message = "subjectUserId must be a 21-char nanoID")
        String subjectUserId,
    @NotEmpty @Size(max = MAX_VIEWS, message = "views limit " + MAX_VIEWS + " per request")
        List<@Valid KbCategoryAclView> views) {

  public static final int MAX_VIEWS = 500;
}
