package com.wxcount.iam.sdk.dto.iam.acl;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ResolveBatchRequest(
    @NotBlank String tenantCode,
    @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_-]{21}", message = "subjectUserId must be a 21-char nanoID")
        String subjectUserId,
    @NotEmpty @Size(max = MAX_CHECKS, message = "checks 上限 " + MAX_CHECKS + " 条/请求")
        List<@Valid ResolveCheck> checks) {

  public static final int MAX_CHECKS = 500;
}
