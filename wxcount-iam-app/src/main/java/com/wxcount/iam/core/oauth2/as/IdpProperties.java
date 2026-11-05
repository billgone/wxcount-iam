/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wxcount.iam.idp")
public class IdpProperties {

  public enum SigningAlg {

    EDDSA,

    ES256
  }

  private String issuer;
  private SigningAlg alg = SigningAlg.EDDSA;
  private String jwkFile = "conf/idp-ed25519.pem";
  private Duration retention = Duration.ofDays(7);
  private LoginThrottle loginThrottle = new LoginThrottle();

  public static class LoginThrottle {

    private int maxFailures = 5;

    private Duration lockDuration = Duration.ofMinutes(15);

    private int totpMaxAttempts = 5;

    public int getMaxFailures() {
      return maxFailures;
    }

    public void setMaxFailures(int maxFailures) {
      this.maxFailures = maxFailures;
    }

    public Duration getLockDuration() {
      return lockDuration;
    }

    public void setLockDuration(Duration lockDuration) {
      this.lockDuration = lockDuration;
    }

    public int getTotpMaxAttempts() {
      return totpMaxAttempts;
    }

    public void setTotpMaxAttempts(int totpMaxAttempts) {
      this.totpMaxAttempts = totpMaxAttempts;
    }
  }

  public String getIssuer() {
    return issuer;
  }

  public void setIssuer(String issuer) {
    this.issuer = issuer;
  }

  public SigningAlg getAlg() {
    return alg;
  }

  public void setAlg(SigningAlg alg) {
    this.alg = alg;
  }

  public String getJwkFile() {
    return jwkFile;
  }

  public void setJwkFile(String jwkFile) {
    this.jwkFile = jwkFile;
  }

  public Duration getRetention() {
    return retention;
  }

  public void setRetention(Duration retention) {
    this.retention = retention;
  }

  public LoginThrottle getLoginThrottle() {
    return loginThrottle;
  }

  public void setLoginThrottle(LoginThrottle loginThrottle) {
    this.loginThrottle = loginThrottle;
  }
}
