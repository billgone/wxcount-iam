/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.sdk.api.system;

import com.wxcount.iam.sdk.dto.system.PlatformConfigResponse;
import com.wxcount.iam.sdk.dto.system.PlatformConfigUpdateRequest;
import java.util.List;

public interface PlatformConfigApi {

  List<PlatformConfigResponse> list();

  PlatformConfigResponse update(String configKey, PlatformConfigUpdateRequest request);
}
