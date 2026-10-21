/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MIT
 */
package com.wxcount.iam.core.oauth2.as;

public interface PlatformLoginFlowService {

  boolean isSecondFactorRequired(String adminUsername);

  boolean verifySecondFactor(String adminUsername, String code);

  boolean isPasswordExpired(String adminUsername);

  void markLoginSuccess(String adminUsername);
}
