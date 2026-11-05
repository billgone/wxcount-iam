/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.util;

import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class TotpUtil {

  private static final String HMAC_ALGO = "HmacSHA1";
  private static final int TIME_STEP_SECONDS = 30;
  private static final int DIGITS = 6;
  private static final int SECRET_BYTES = 20;
  private static final int RECOVERY_CODE_LENGTH = 16;

  private static final char[] BASE32_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".toCharArray();

  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  private TotpUtil() {}

  public static String generateSecret() {
    byte[] bytes = new byte[SECRET_BYTES];
    SECURE_RANDOM.nextBytes(bytes);
    return base32Encode(bytes);
  }

  public static String generateTotpCode(byte[] key, long timestamp)
      throws NoSuchAlgorithmException, InvalidKeyException {
    long timeStep = timestamp / TIME_STEP_SECONDS;
    byte[] hmac = hmacSha1(key, timeStep);
    int offset = hmac[hmac.length - 1] & 0x0F;
    int binary =
        ((hmac[offset] & 0x7F) << 24)
            | ((hmac[offset + 1] & 0xFF) << 16)
            | ((hmac[offset + 2] & 0xFF) << 8)
            | (hmac[offset + 3] & 0xFF);
    int code = binary % (int) Math.pow(10, DIGITS);
    return String.format("%0" + DIGITS + "d", code);
  }

  public static boolean verifyCode(String secret, String code) {
    if (secret == null || code == null || code.length() != DIGITS) {
      return false;
    }
    byte[] key = base32Decode(secret);
    if (key.length == 0) {
      return false;
    }
    long currentTime = System.currentTimeMillis() / 1000;

    for (int i = -1; i <= 1; i++) {
      try {
        String expected = generateTotpCode(key, currentTime + (long) i * TIME_STEP_SECONDS);
        if (expected.equals(code)) {
          return true;
        }
      } catch (NoSuchAlgorithmException | InvalidKeyException e) {
        return false;
      }
    }
    return false;
  }

  public static List<String> generateRecoveryCodes(int count) {
    List<String> codes = new ArrayList<>(count);
    Set<String> seen = new HashSet<>();
    while (codes.size() < count) {
      StringBuilder code = new StringBuilder(RECOVERY_CODE_LENGTH + 3);
      for (int i = 0; i < 4; i++) {
        for (int j = 0; j < 4; j++) {
          int idx = SECURE_RANDOM.nextInt(BASE32_CHARS.length);
          code.append(BASE32_CHARS[idx]);
        }
        if (i < 3) {
          code.append('-');
        }
      }
      String codeStr = code.toString();
      if (seen.add(codeStr)) {
        codes.add(codeStr);
      }
    }
    return codes;
  }

  public static String buildOtpAuthUri(String account, String secret, String issuer) {
    return "otpauth://totp/"
        + issuer
        + ":"
        + account
        + "?secret="
        + secret
        + "&issuer="
        + issuer
        + "&algorithm=SHA1"
        + "&digits="
        + DIGITS
        + "&period="
        + TIME_STEP_SECONDS;
  }

  private static String base32Encode(byte[] data) {
    StringBuilder sb = new StringBuilder((data.length * 8 + 4) / 5);
    int buffer = 0;
    int bitsLeft = 0;
    for (byte b : data) {
      buffer = (buffer << 8) | (b & 0xFF);
      bitsLeft += 8;
      while (bitsLeft >= 5) {
        bitsLeft -= 5;
        sb.append(BASE32_CHARS[(buffer >> bitsLeft) & 0x1F]);
      }
    }
    if (bitsLeft > 0) {
      sb.append(BASE32_CHARS[(buffer << (5 - bitsLeft)) & 0x1F]);
    }
    return sb.toString();
  }

  public static byte[] base32Decode(String input) {
    String normalized =
        input.toUpperCase(Locale.ROOT).replace("=", "").replace("-", "").replace(" ", "");
    int buffer = 0;
    int bitsLeft = 0;
    byte[] result = new byte[normalized.length() * 5 / 8];
    int resultIndex = 0;
    for (char c : normalized.toCharArray()) {
      int value = -1;
      for (int i = 0; i < BASE32_CHARS.length; i++) {
        if (BASE32_CHARS[i] == c) {
          value = i;
          break;
        }
      }
      if (value < 0) {
        return new byte[0];
      }
      buffer = (buffer << 5) | value;
      bitsLeft += 5;
      if (bitsLeft >= 8) {
        bitsLeft -= 8;
        result[resultIndex] = (byte) ((buffer >> bitsLeft) & 0xFF);
        resultIndex++;
      }
    }
    if (resultIndex < result.length) {
      byte[] trimmed = new byte[resultIndex];
      System.arraycopy(result, 0, trimmed, 0, resultIndex);
      return trimmed;
    }
    return result;
  }

  private static byte[] hmacSha1(byte[] key, long counter)
      throws NoSuchAlgorithmException, InvalidKeyException {
    Mac mac = Mac.getInstance(HMAC_ALGO);
    mac.init(new SecretKeySpec(key, HMAC_ALGO));
    byte[] counterBytes = ByteBuffer.allocate(8).putLong(counter).array();
    return mac.doFinal(counterBytes);
  }
}
