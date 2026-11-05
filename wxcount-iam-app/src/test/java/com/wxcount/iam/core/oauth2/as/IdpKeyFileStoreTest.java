/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import com.nimbusds.jose.util.Base64URL;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.SystemException;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.interfaces.EdECPrivateKey;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@DisplayName("IdpKeyFileStore：PEM 读写往返 + 非法路径/坏文件 fail-fast（review C1 补覆盖）")
class IdpKeyFileStoreTest {

  @TempDir private Path tempDir;

  @Test
  @DisplayName("publicX：短幅值 y（高位字节 0）左对齐编码——LSB 在 encoded[0]、MSB 位在 encoded[31]")
  void publicX_shortMagnitudeY_leftAlignsEncodedBytes() {

    java.math.BigInteger y = java.math.BigInteger.valueOf(0x0102);
    java.security.spec.EdECPoint point = mock(java.security.spec.EdECPoint.class);
    when(point.getY()).thenReturn(y);
    java.security.interfaces.EdECPublicKey probe =
        mock(java.security.interfaces.EdECPublicKey.class);
    when(probe.getPoint()).thenReturn(point);

    Base64URL x = IdpKeyFileStore.publicX(probe);
    byte[] encoded = x.decode();
    assertEquals(32, encoded.length, "x 恒 32 字节");
    assertEquals((byte) 0x02, encoded[0], "LSB 须在 encoded[0]");
    assertEquals((byte) 0x01, encoded[1], "次低字节在 encoded[1]");
    for (int i = 2; i < 31; i++) {
      assertEquals(0, encoded[i], "encoded[" + i + "] 须为 0（幅值仅 2 字节）");
    }
    assertEquals(0, encoded[31] & 0x7F, "MSB 须在 encoded[31]（低 7 位为 0）");
  }

  @Test
  @DisplayName("write→read 往返：公私钥编码字节级一致（双块 PEM 无损）")
  void writeThenRead_roundTripsKeyMaterial() throws Exception {
    KeyPair keyPair = generateEd25519();
    Path file = tempDir.resolve("idp-test.pem");

    IdpKeyFileStore.write(file, keyPair);
    KeyPair loaded = IdpKeyFileStore.read(file);

    assertArrayEquals(keyPair.getPublic().getEncoded(), loaded.getPublic().getEncoded());
    assertArrayEquals(keyPair.getPrivate().getEncoded(), loaded.getPrivate().getEncoded());
  }

  @Test
  @DisplayName("write 后不留临时文件（随机名 .tmp 清理）")
  void writeLeavesNoTempResidue() throws Exception {
    KeyPair keyPair = generateEd25519();
    Path file = tempDir.resolve("idp-residue.pem");

    IdpKeyFileStore.write(file, keyPair);

    try (var files = Files.list(tempDir)) {
      assertEquals(1, files.count(), "写成功后目录应只剩密钥文件本身");
    }
  }

  @Test
  @DisplayName("write 根路径（无父目录/文件名）→ CONFIGURATION_ERROR fail-fast（review C1 缺口分支）")
  void writeRootPathFailsFast() {
    KeyPair keyPair = generateEd25519();

    SystemException ex =
        assertThrows(SystemException.class, () -> IdpKeyFileStore.write(Path.of("/"), keyPair));

    assertEquals(SystemErrorCode.CONFIGURATION_ERROR, ex.getErrorCode());
  }

  @Test
  @DisplayName("write 失败（父目录是普通文件）→ INTERNAL_ERROR + 不留半成品")
  void writeFailureWrapsIOException() throws Exception {
    Path notADir = tempDir.resolve("not-a-dir");
    Files.writeString(notADir, "occupied");
    KeyPair keyPair = generateEd25519();

    SystemException ex =
        assertThrows(
            SystemException.class,
            () -> IdpKeyFileStore.write(notADir.resolve("key.pem"), keyPair));

    assertEquals(SystemErrorCode.INTERNAL_ERROR, ex.getErrorCode());
    assertTrue(Files.exists(notADir), "失败路径不得破坏既有文件");
  }

  @Test
  @DisplayName("read 文件不存在 → CONFIGURATION_ERROR（不可读）")
  void readMissingFileFailsFast() {
    Path missing = tempDir.resolve("absent.pem");

    SystemException ex = assertThrows(SystemException.class, () -> IdpKeyFileStore.read(missing));

    assertEquals(SystemErrorCode.CONFIGURATION_ERROR, ex.getErrorCode());
    assertTrue(ex.getMessage().contains("not readable"));
  }

  @Test
  @DisplayName("read 缺公钥块（只有私钥块）→ CONFIGURATION_ERROR（缺块）")
  void readMissingPublicBlockFailsFast() throws Exception {
    Path file = tempDir.resolve("private-only.pem");
    KeyPair keyPair = generateEd25519();
    String pem =
        "-----BEGIN PRIVATE KEY-----\n"
            + java.util.Base64.getMimeEncoder(64, "\n".getBytes())
                .encodeToString(keyPair.getPrivate().getEncoded())
            + "\n-----END PRIVATE KEY-----\n";
    Files.writeString(file, pem);

    SystemException ex = assertThrows(SystemException.class, () -> IdpKeyFileStore.read(file));

    assertEquals(SystemErrorCode.CONFIGURATION_ERROR, ex.getErrorCode());
    assertTrue(ex.getMessage().contains("missing"));
  }

  @Test
  @DisplayName("read 双块齐全但材料非合法 Ed25519 → CONFIGURATION_ERROR（解析失败）")
  void readCorruptKeyMaterialFailsFast() throws Exception {
    Path file = tempDir.resolve("corrupt.pem");
    byte[] garbage = "definitely-not-a-key".getBytes();
    String pem =
        "-----BEGIN PRIVATE KEY-----\n"
            + java.util.Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(garbage)
            + "\n-----END PRIVATE KEY-----\n"
            + "-----BEGIN PUBLIC KEY-----\n"
            + java.util.Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(garbage)
            + "\n-----END PUBLIC KEY-----\n";
    Files.writeString(file, pem);

    SystemException ex = assertThrows(SystemException.class, () -> IdpKeyFileStore.read(file));

    assertEquals(SystemErrorCode.CONFIGURATION_ERROR, ex.getErrorCode());
    assertTrue(ex.getMessage().contains("parse failed"));
  }

  @Test
  @DisplayName("privateSeed：provider 不给标量（getBytes 空）→ CONFIGURATION_ERROR fail-fast")
  void privateSeedMissingScalarFailsFast() {
    EdECPrivateKey noSeed = mock(EdECPrivateKey.class);
    when(noSeed.getBytes()).thenReturn(Optional.empty());

    SystemException ex =
        assertThrows(SystemException.class, () -> IdpKeyFileStore.privateSeed(noSeed));

    assertEquals(SystemErrorCode.CONFIGURATION_ERROR, ex.getErrorCode());
    assertTrue(ex.getMessage().contains("unavailable"));
  }

  @Test
  @DisplayName("read 产物的私钥实现 EdECPrivateKey（后续 getBytes 取种子可用）")
  void readReturnsEdEcPrivateKey() throws Exception {
    KeyPair keyPair = generateEd25519();
    Path file = tempDir.resolve("typed.pem");
    IdpKeyFileStore.write(file, keyPair);

    KeyPair loaded = IdpKeyFileStore.read(file);

    PrivateKey privateKey = loaded.getPrivate();
    assertNotNull(privateKey);
    assertTrue(
        privateKey instanceof EdECPrivateKey, "应还原为 JDK EdECPrivateKey: " + privateKey.getClass());
  }

  @Test
  @DisplayName("write 失败且残留临时文件删除也失败 → 主失败照抛（INTERNAL_ERROR），清理失败仅留痕不吞错")
  void writeFailure_withCleanupDeleteFailure_throwsWriteFailureAndLogsCleanup() {
    Path target = tempDir.resolve("key.pem");
    KeyPair keyPair = generateEd25519();
    Path tempFile = mock(Path.class);

    try (var files = mockStatic(Files.class)) {
      files.when(() -> Files.createDirectories(any())).thenAnswer(inv -> null);
      files.when(() -> Files.createTempFile(any(), any(), any(), any())).thenReturn(tempFile);
      files.when(() -> Files.writeString(any(Path.class), any(), any())).thenAnswer(inv -> null);
      files
          .when(() -> Files.move(eq(tempFile), eq(target), any(), any()))
          .thenThrow(new AtomicMoveNotSupportedException("a", "b", "mock"));
      files.when(() -> Files.exists(tempFile)).thenReturn(true);
      files.when(() -> Files.delete(tempFile)).thenThrow(new AccessDeniedException("denied"));

      SystemException ex =
          assertThrows(SystemException.class, () -> IdpKeyFileStore.write(target, keyPair));

      assertEquals(SystemErrorCode.INTERNAL_ERROR, ex.getErrorCode(), "主失败必须原样抛出");
      assertTrue(ex.getMessage().contains("write failed"), "主失败信息保留: " + ex.getMessage());
      files.verify(() -> Files.delete(tempFile));
    }
  }

  private static KeyPair generateEd25519() {
    try {
      return KeyPairGenerator.getInstance(IdpKeyFileStore.ED25519).generateKeyPair();
    } catch (java.security.GeneralSecurityException e) {
      throw new IllegalStateException("test Ed25519 key pair generation failed", e);
    }
  }
}
