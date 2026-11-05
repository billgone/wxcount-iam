/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.entity;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("IamAccount 实体测试")
class IamAccountTest {

  @Mock private IamUser user;

  @Test
  @DisplayName("默认值：mfaType=NONE, status=ACTIVE, mfaRecoveryCodes=空列表")
  void defaults() {
    IamAccount account = new IamAccount();
    assertThat(account.getMfaType()).isEqualTo(com.wxcount.iam.sdk.enums.MfaType.NONE);
    assertThat(account.getStatus()).isEqualTo(com.wxcount.iam.sdk.enums.AccountStatus.ACTIVE);
    assertThat(account.getMfaRecoveryCodes()).isNotNull();
    assertThat(account.getMfaRecoveryCodes()).isEmpty();
  }

  @Test
  @DisplayName("tenantId getter/setter（shared schema 租户隔离列）")
  void tenantId() {
    IamAccount account = new IamAccount();
    account.setTenantId("guolian");
    assertThat(account.getTenantId()).isEqualTo("guolian");
  }

  @Test
  @DisplayName("user getter/setter")
  void user() {
    IamAccount account = new IamAccount();
    account.setUser(user);
    assertThat(account.getUser()).isSameAs(user);
  }

  @Test
  @DisplayName("accountType getter/setter")
  void accountType() {
    IamAccount account = new IamAccount();
    account.setAccountType(com.wxcount.iam.sdk.enums.AccountType.EMAIL);
    assertThat(account.getAccountType()).isEqualTo(com.wxcount.iam.sdk.enums.AccountType.EMAIL);
  }

  @Test
  @DisplayName("identifier getter/setter")
  void identifier() {
    IamAccount account = new IamAccount();
    account.setIdentifier("test@example.com");
    assertThat(account.getIdentifier()).isEqualTo("test@example.com");
  }

  @Test
  @DisplayName("passwordHash getter/setter")
  void passwordHash() {
    IamAccount account = new IamAccount();
    account.setPasswordHash("hashed-password");
    assertThat(account.getPasswordHash()).isEqualTo("hashed-password");
  }

  @Test
  @DisplayName("passwordChangedAt getter/setter")
  void passwordChangedAt() {
    IamAccount account = new IamAccount();
    OffsetDateTime time = OffsetDateTime.now();
    account.setPasswordChangedAt(time);
    assertThat(account.getPasswordChangedAt()).isEqualTo(time);
  }

  @Test
  @DisplayName("lastLoginAt getter/setter")
  void lastLoginAt() {
    IamAccount account = new IamAccount();
    OffsetDateTime time = OffsetDateTime.now();
    account.setLastLoginAt(time);
    assertThat(account.getLastLoginAt()).isEqualTo(time);
  }

  @Test
  @DisplayName("mfaType getter/setter")
  void mfaType() {
    IamAccount account = new IamAccount();
    account.setMfaType(com.wxcount.iam.sdk.enums.MfaType.TOTP);
    assertThat(account.getMfaType()).isEqualTo(com.wxcount.iam.sdk.enums.MfaType.TOTP);
  }

  @Test
  @DisplayName("mfaSecret getter/setter")
  void mfaSecret() {
    IamAccount account = new IamAccount();
    account.setMfaSecret("secret-123");
    assertThat(account.getMfaSecret()).isEqualTo("secret-123");
  }

  @Test
  @DisplayName("mfaRecoveryCodes getter/setter")
  void mfaRecoveryCodes() {
    IamAccount account = new IamAccount();
    List<String> codes = new ArrayList<>();
    codes.add("code1");
    codes.add("code2");
    account.setMfaRecoveryCodes(codes);
    assertThat(account.getMfaRecoveryCodes()).hasSize(2);
    assertThat(account.getMfaRecoveryCodes().get(0)).isEqualTo("code1");
  }

  @Test
  @DisplayName("status getter/setter")
  void status() {
    IamAccount account = new IamAccount();
    account.setStatus(com.wxcount.iam.sdk.enums.AccountStatus.INACTIVE);
    assertThat(account.getStatus()).isEqualTo(com.wxcount.iam.sdk.enums.AccountStatus.INACTIVE);
  }

  @Test
  @DisplayName("所有字段设置后验证")
  void allFields() {
    IamAccount account = new IamAccount();
    account.setUser(user);
    account.setAccountType(com.wxcount.iam.sdk.enums.AccountType.PHONE);
    account.setIdentifier("13800138000");
    account.setPasswordHash("hash");
    OffsetDateTime pwTime = OffsetDateTime.now();
    account.setPasswordChangedAt(pwTime);
    OffsetDateTime loginTime = OffsetDateTime.now();
    account.setLastLoginAt(loginTime);
    account.setMfaType(com.wxcount.iam.sdk.enums.MfaType.TOTP);
    account.setMfaSecret("totp-secret");
    account.setMfaRecoveryCodes(List.of("rc1", "rc2"));
    account.setStatus(com.wxcount.iam.sdk.enums.AccountStatus.INACTIVE);

    assertThat(account.getUser()).isSameAs(user);
    assertThat(account.getAccountType()).isEqualTo(com.wxcount.iam.sdk.enums.AccountType.PHONE);
    assertThat(account.getIdentifier()).isEqualTo("13800138000");
    assertThat(account.getPasswordHash()).isEqualTo("hash");
    assertThat(account.getPasswordChangedAt()).isEqualTo(pwTime);
    assertThat(account.getLastLoginAt()).isEqualTo(loginTime);
    assertThat(account.getMfaType()).isEqualTo(com.wxcount.iam.sdk.enums.MfaType.TOTP);
    assertThat(account.getMfaSecret()).isEqualTo("totp-secret");
    assertThat(account.getMfaRecoveryCodes()).hasSize(2);
    assertThat(account.getStatus()).isEqualTo(com.wxcount.iam.sdk.enums.AccountStatus.INACTIVE);
  }
}
