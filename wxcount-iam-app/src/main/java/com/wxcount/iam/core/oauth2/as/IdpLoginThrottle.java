/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class IdpLoginThrottle {

  private static final long MAX_ENTRIES = 100_000;

  private record FailureState(int failures, Instant lockedUntil) {}

  private final Cache<String, FailureState> failures;

  private final int maxFailures;

  private final Duration lockDuration;

  public IdpLoginThrottle(IdpProperties properties) {
    this.maxFailures = properties.getLoginThrottle().getMaxFailures();
    this.lockDuration = properties.getLoginThrottle().getLockDuration();
    this.failures =
        Caffeine.newBuilder().maximumSize(MAX_ENTRIES).expireAfterWrite(lockDuration).build();
  }

  public boolean isLocked(String key) {
    FailureState state = failures.getIfPresent(key);
    return state != null
        && state.lockedUntil() != null
        && state.lockedUntil().isAfter(Instant.now());
  }

  public void onFailure(String key) {
    Instant now = Instant.now();

    FailureState updated =
        failures
            .asMap()
            .compute(
                key,
                (k, current) -> {
                  int count = (current == null ? 0 : current.failures()) + 1;
                  return count >= maxFailures
                      ? new FailureState(count, now.plus(lockDuration))
                      : new FailureState(count, null);
                });
    if (updated != null && updated.lockedUntil() != null && updated.failures() == maxFailures) {
      log.info(
          "[idp-login] {} consecutive failures, locked for {} key={}",
          updated.failures(),
          lockDuration,
          key);
    }
  }

  public void onSuccess(String key) {
    failures.invalidate(key);
  }
}
