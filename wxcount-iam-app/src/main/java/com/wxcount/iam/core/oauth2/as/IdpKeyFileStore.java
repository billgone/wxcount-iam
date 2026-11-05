/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.nimbusds.jose.util.Base64URL;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.EdECPrivateKey;
import java.security.interfaces.EdECPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

@Slf4j
final class IdpKeyFileStore {

  static final String ED25519 = "Ed25519";

  private static final String PRIVATE_HEADER = "-----BEGIN PRIVATE KEY-----";

  private static final String PRIVATE_FOOTER = "-----END PRIVATE KEY-----";

  private static final String PUBLIC_HEADER = "-----BEGIN PUBLIC KEY-----";

  private static final String PUBLIC_FOOTER = "-----END PUBLIC KEY-----";

  private static final Base64.Encoder PEM_ENCODER =
      Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8));

  private IdpKeyFileStore() {}

  static KeyPair read(Path file) {
    String pem;
    try {
      pem = Files.readString(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR, "IdP private key file not readable: " + file, e);
    }
    byte[] pkcs8 = block(pem, PRIVATE_HEADER, PRIVATE_FOOTER, file);
    byte[] x509 = block(pem, PUBLIC_HEADER, PUBLIC_FOOTER, file);
    try {
      KeyFactory factory = KeyFactory.getInstance(ED25519);
      PrivateKey privateKey = factory.generatePrivate(new PKCS8EncodedKeySpec(pkcs8));
      PublicKey publicKey = factory.generatePublic(new X509EncodedKeySpec(x509));
      return new KeyPair(publicKey, privateKey);
    } catch (GeneralSecurityException e) {

      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "IdP private key file parse failed (Ed25519 two-block PEM required): " + file,
          e);
    }
  }

  static void write(Path file, KeyPair keyPair) {
    String pem =
        PRIVATE_HEADER
            + "\n"
            + PEM_ENCODER.encodeToString(keyPair.getPrivate().getEncoded())
            + "\n"
            + PRIVATE_FOOTER
            + "\n"
            + PUBLIC_HEADER
            + "\n"
            + PEM_ENCODER.encodeToString(keyPair.getPublic().getEncoded())
            + "\n"
            + PUBLIC_FOOTER
            + "\n";
    Path dir = file.toAbsolutePath().getParent();
    Path name = file.getFileName();
    if (dir == null || name == null) {

      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "IdP private key file path invalid (no parent directory or file name): " + file);
    }
    Path temp = null;
    try {
      Files.createDirectories(dir);

      temp =
          Files.createTempFile(
              dir,
              name + ".",
              ".tmp",
              PosixFilePermissions.asFileAttribute(
                  Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE)));
      Files.writeString(temp, pem, StandardCharsets.UTF_8);
      Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException e) {
      throw new SystemException(
          SystemErrorCode.INTERNAL_ERROR,
          "IdP private key file write failed (0600 atomic persist): " + file,
          e);
    } finally {
      if (temp != null && Files.exists(temp)) {
        try {
          Files.delete(temp);
        } catch (IOException cleanupFailure) {

          log.warn("failed to clean up private key temp file: {}", temp, cleanupFailure);
        }
      }
    }
  }

  @SuppressWarnings("PMD.AvoidArrayLoops")
  static Base64URL publicX(EdECPublicKey publicKey) {
    byte[] bigEndian = publicKey.getPoint().getY().toByteArray();
    int leadingZero = (bigEndian.length > 1 && bigEndian[0] == 0) ? 1 : 0;
    byte[] magnitude = Arrays.copyOfRange(bigEndian, leadingZero, bigEndian.length);
    byte[] littleEndian = new byte[magnitude.length];
    for (int i = 0; i < magnitude.length; i++) {
      littleEndian[i] = magnitude[magnitude.length - 1 - i];
    }

    byte[] encoded = new byte[32];
    System.arraycopy(littleEndian, 0, encoded, 0, littleEndian.length);
    if (publicKey.getPoint().isXOdd()) {
      encoded[31] |= (byte) 0x80;
    }
    return Base64URL.encode(encoded);
  }

  static byte[] privateSeed(EdECPrivateKey privateKey) {
    return privateKey
        .getBytes()
        .orElseThrow(
            () ->
                new SystemException(
                    SystemErrorCode.CONFIGURATION_ERROR,
                    "Ed25519 private key scalar unavailable (provider not supported)"));
  }

  private static byte[] block(String pem, String header, String footer, Path file) {
    int start = pem.indexOf(header);
    int end = pem.indexOf(footer);
    if (start < 0 || end < 0 || end < start) {
      throw new SystemException(
          SystemErrorCode.CONFIGURATION_ERROR,
          "IdP private key file missing "
              + header
              + " block (private+public two-block PEM required): "
              + file);
    }
    String base64 = pem.substring(start + header.length(), end).replaceAll("\\s", "");
    return Base64.getDecoder().decode(base64);
  }
}
