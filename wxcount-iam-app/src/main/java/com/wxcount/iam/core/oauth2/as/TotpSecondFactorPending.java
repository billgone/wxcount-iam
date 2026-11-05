/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

public record TotpSecondFactorPending(
    UsernamePasswordAuthenticationToken authentication, Instant createdAt, int attempts)
    implements Serializable {

  public static final String SESSION_ATTRIBUTE = "SPRING_SECURITY_SAVED_TOTP_PENDING";

  public static final Duration TTL = Duration.ofMinutes(5);

  public TotpSecondFactorPending(
      UsernamePasswordAuthenticationToken authentication, Instant createdAt) {
    this(authentication, createdAt, 0);
  }

  public boolean isExpired(Instant now) {
    return createdAt.plus(TTL).isBefore(now);
  }

  public TotpSecondFactorPending incrementAttempts() {
    return new TotpSecondFactorPending(authentication, createdAt, attempts + 1);
  }

  public String platformAdminUsername() {
    return IdpLoginDomains.platformAdminUsername(authentication.getName());
  }
}
