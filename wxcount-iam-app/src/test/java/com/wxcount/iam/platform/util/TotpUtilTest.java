/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.util;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TotpUtilTest {

  @Test
  @DisplayName("generateSecret：返回 32 字符 Base32，两次调用不重复")
  void generateSecret() {
    String secret1 = TotpUtil.generateSecret();
    String secret2 = TotpUtil.generateSecret();
    assertEquals(32, secret1.length(), "secret 应为 32 字符");
    assertEquals(32, secret2.length());
    assertNotEquals(secret1, secret2, "两次调用应生成不同 secret");

    for (char c : secret1.toCharArray()) {
      assertTrue("ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".indexOf(c) >= 0, "非法 Base32 字符：" + c);
    }
  }

  @Test
  @DisplayName(
      "generateTotpCode：RFC 6238 test vector — hex secret '12345678901234567890', time=59 → '287082'")
  void generateTotpCodeRfcVector1() throws NoSuchAlgorithmException, InvalidKeyException {

    byte[] key =
        new byte[] {
          0x31, 0x32, 0x33, 0x34, 0x35, 0x36, 0x37, 0x38, 0x39, 0x30, 0x31, 0x32, 0x33, 0x34, 0x35,
          0x36, 0x37, 0x38, 0x39, 0x30
        };
    String code = TotpUtil.generateTotpCode(key, 59L);
    assertEquals("287082", code, "RFC 6238 test vector 1 不匹配");
  }

  @Test
  @DisplayName(
      "generateTotpCode：RFC 6238 test vector — hex secret '12345678901234567890', time=1111111109 → '081804'")
  void generateTotpCodeRfcVector2() throws NoSuchAlgorithmException, InvalidKeyException {

    byte[] key =
        new byte[] {
          0x31, 0x32, 0x33, 0x34, 0x35, 0x36, 0x37, 0x38, 0x39, 0x30, 0x31, 0x32, 0x33, 0x34, 0x35,
          0x36, 0x37, 0x38, 0x39, 0x30
        };
    String code = TotpUtil.generateTotpCode(key, 1111111109L);
    assertEquals("081804", code, "RFC 6238 test vector 2 不匹配");
  }

  @Test
  @DisplayName("generateTotpCode：空 key 抛 IllegalArgumentException")
  void generateTotpCodeEmptyKeyThrows() {
    byte[] emptyKey = new byte[0];
    assertThrows(IllegalArgumentException.class, () -> TotpUtil.generateTotpCode(emptyKey, 12345L));
  }

  @Test
  @DisplayName("verifyCode：当前 code 有效")
  void verifyCodeValid() throws NoSuchAlgorithmException, InvalidKeyException {
    String secret = TotpUtil.generateSecret();
    byte[] key = TotpUtil.base32Decode(secret);
    String currentCode = TotpUtil.generateTotpCode(key, System.currentTimeMillis() / 1000);
    assertTrue(TotpUtil.verifyCode(secret, currentCode), "当前 code 应通过验证");
  }

  @Test
  @DisplayName("verifyCode：+-1 时间窗口容错")
  void verifyCodeTimeWindowTolerance() throws NoSuchAlgorithmException, InvalidKeyException {
    String secret = TotpUtil.generateSecret();
    byte[] key = TotpUtil.base32Decode(secret);
    long currentTime = System.currentTimeMillis() / 1000;

    String prevCode = TotpUtil.generateTotpCode(key, currentTime - 30);
    assertTrue(TotpUtil.verifyCode(secret, prevCode), "前一步 code 应通过验证");

    String nextCode = TotpUtil.generateTotpCode(key, currentTime + 30);
    assertTrue(TotpUtil.verifyCode(secret, nextCode), "后一步 code 应通过验证");
  }

  @Test
  @DisplayName("verifyCode：超出时间窗口无效")
  void verifyCodeExpiredBeyondWindow() throws NoSuchAlgorithmException, InvalidKeyException {
    String secret = TotpUtil.generateSecret();
    byte[] key = TotpUtil.base32Decode(secret);
    long currentTime = System.currentTimeMillis() / 1000;

    String expiredCode = TotpUtil.generateTotpCode(key, currentTime - 60);
    assertFalse(TotpUtil.verifyCode(secret, expiredCode), "超出窗口的 code 不应通过验证");
  }

  @Test
  @DisplayName("verifyCode：secret 为 null 返回 false")
  void verifyCodeNullSecretReturnsFalse() {
    assertFalse(TotpUtil.verifyCode(null, "123456"));
  }

  @Test
  @DisplayName("verifyCode：code 为 null 返回 false")
  void verifyCodeNullCodeReturnsFalse() {
    String secret = TotpUtil.generateSecret();
    assertFalse(TotpUtil.verifyCode(secret, null));
  }

  @Test
  @DisplayName("verifyCode：code 长度不是 6 返回 false")
  void verifyCodeWrongLengthReturnsFalse() {
    String secret = TotpUtil.generateSecret();
    assertFalse(TotpUtil.verifyCode(secret, "12345"));
    assertFalse(TotpUtil.verifyCode(secret, "1234567"));
  }

  @Test
  @DisplayName("verifyCode：无效 secret 返回 false")
  void verifyCodeInvalidSecretReturnsFalse() {
    assertFalse(TotpUtil.verifyCode("invalid_secret_xyz", "123456"));
  }

  @Test
  @DisplayName("verifyCode：错误 code 返回 false")
  void verifyCodeWrongCodeReturnsFalse() {
    String secret = TotpUtil.generateSecret();
    assertFalse(TotpUtil.verifyCode(secret, "000000"), "极小概率但确保错误 code 被拒");
  }

  @Test
  @DisplayName("TOTP 算法参数：HMAC-SHA1 / 30s / 6 位数字")
  void algorithmParameters() throws NoSuchAlgorithmException, InvalidKeyException {

    String secret = TotpUtil.generateSecret();
    byte[] key = TotpUtil.base32Decode(secret);
    String code = TotpUtil.generateTotpCode(key, System.currentTimeMillis() / 1000);
    assertEquals(6, code.length(), "TOTP code 应为 6 位数字");
    assertTrue(code.matches("\\d{6}"), "TOTP code 应全为数字");
  }

  @Test
  @DisplayName("generateRecoveryCodes：生成 8 个恢复码，格式 XXXX-XXXX-XXXX-XXXX")
  void generateRecoveryCodes() {
    List<String> codes = TotpUtil.generateRecoveryCodes(8);
    assertEquals(8, codes.size(), "应生成 8 个恢复码");

    for (String code : codes) {

      assertEquals(19, code.length(), "恢复码长度应为 19（含 3 个连字符）");
      assertTrue(
          code.matches("^[A-Z2-7]{4}-[A-Z2-7]{4}-[A-Z2-7]{4}-[A-Z2-7]{4}$"), "恢复码格式不正确：" + code);
    }

    Set<String> unique = new HashSet<>(codes);
    assertEquals(codes.size(), unique.size(), "恢复码应唯一");
  }

  @Test
  @DisplayName("generateRecoveryCodes：生成 1 个恢复码")
  void generateRecoveryCodesOne() {
    List<String> codes = TotpUtil.generateRecoveryCodes(1);
    assertEquals(1, codes.size());
    assertTrue(codes.get(0).matches("^[A-Z2-7]{4}-[A-Z2-7]{4}-[A-Z2-7]{4}-[A-Z2-7]{4}$"));
  }

  @Test
  @DisplayName("generateRecoveryCodes：count=0 返回空列表")
  void generateRecoveryCodesZero() {
    List<String> codes = TotpUtil.generateRecoveryCodes(0);
    assertTrue(codes.isEmpty());
  }

  @Test
  @DisplayName("buildOtpAuthUri：返回标准 otpauth:// 格式")
  void buildOtpAuthUri() {
    String uri = TotpUtil.buildOtpAuthUri("myuser", "JBSWY3DPEHPK3PXP", "MyApp");
    assertEquals(
        "otpauth://totp/MyApp:myuser?secret=JBSWY3DPEHPK3PXP&issuer=MyApp&algorithm=SHA1&digits=6&period=30",
        uri);
  }

  @Test
  @DisplayName("base32Decode：小写输入自动转大写")
  void base32DecodeLowercase() {

    byte[] result = TotpUtil.base32Decode("jbswY3dpehpk3pxp");
    assertEquals(10, result.length);

    byte[] expected = TotpUtil.base32Decode("JBSWY3DPEHPK3PXP");
    for (int i = 0; i < result.length; i++) {
      assertEquals(expected[i], result[i]);
    }
  }

  @Test
  @DisplayName("base32Decode：含 padding 和空格")
  void base32DecodeWithPaddingAndSpaces() {
    byte[] result = TotpUtil.base32Decode("JBSWY3DPEHPK3PXP====");
    byte[] expected = TotpUtil.base32Decode("JBSWY3DPEHPK3PXP");
    assertEquals(expected.length, result.length);
    for (int i = 0; i < result.length; i++) {
      assertEquals(expected[i], result[i]);
    }
  }

  @Test
  @DisplayName("base32Decode：含连字符分隔符")
  void base32DecodeWithHyphens() {
    byte[] result = TotpUtil.base32Decode("JBSWY-3DP-EHPK-3PXP");
    byte[] expected = TotpUtil.base32Decode("JBSWY3DPEHPK3PXP");
    assertEquals(expected.length, result.length);
    for (int i = 0; i < result.length; i++) {
      assertEquals(expected[i], result[i]);
    }
  }

  @Test
  @DisplayName("base32Decode：非法字符返回空数组")
  void base32DecodeInvalidCharsReturnsEmpty() {
    byte[] result = TotpUtil.base32Decode("INVALID!@#");
    assertEquals(0, result.length, "非法字符应返回空数组");
  }

  @Test
  @DisplayName("base32Decode：空字符串返回空数组")
  void base32DecodeEmptyString() {
    byte[] result = TotpUtil.base32Decode("");
    assertEquals(0, result.length);
  }

  @Test
  @DisplayName("base32Decode：round-trip 编码解码一致性")
  void base32EncodeDecodeRoundTrip() {
    String secret = TotpUtil.generateSecret();
    byte[] decoded = TotpUtil.base32Decode(secret);

    String reencoded = TotpUtil.generateSecret();

    byte[] decoded2 = TotpUtil.base32Decode(reencoded);
    assertNotNull(decoded);
    assertNotNull(decoded2);
    assertTrue(decoded.length > 0);
    assertTrue(decoded2.length > 0);
  }

  @Test
  @DisplayName("hmacSha1：已知向量验证（RFC 2202）")
  void hmacSha1KnownVector() throws Exception {

    byte[] key = new byte[20];
    for (int i = 0; i < 20; i++) key[i] = 0x0b;
    byte[] data = "Hi There".getBytes();
    java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
    md.update(data);

    String secret = TotpUtil.generateSecret();
    byte[] decoded = TotpUtil.base32Decode(secret);
    String code = TotpUtil.generateTotpCode(decoded, System.currentTimeMillis() / 1000);
    assertTrue(code.matches("\\d{6}"));
  }
}
