/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.platform.service;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.exception.ConflictException;
import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.platform.auth.PasswordPolicyValidator;
import com.wxcount.iam.platform.entity.PltAdmin;
import com.wxcount.iam.platform.entity.PltAdminRole;
import com.wxcount.iam.platform.error.PlatformErrorCode;
import com.wxcount.iam.platform.repository.PltAdminRepository;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PlatformAdminManagementService {

  private static final String STATUS_ACTIVE = "active";

  private static final String STATUS_INACTIVE = "inactive";

  private static final String UK_USERNAME_INDEX = "uk_plt_admin_username";

  private static final String UK_EMAIL_INDEX = "uk_plt_admin_email";

  private final PltAdminRepository pltAdminRepository;
  private final PasswordPolicyValidator passwordPolicyValidator;
  private final BCryptPasswordEncoder passwordEncoder;

  public PlatformAdminManagementService(
      PltAdminRepository pltAdminRepository,
      PasswordPolicyValidator passwordPolicyValidator,
      BCryptPasswordEncoder passwordEncoder) {
    this.pltAdminRepository = pltAdminRepository;
    this.passwordPolicyValidator = passwordPolicyValidator;
    this.passwordEncoder = passwordEncoder;
  }

  public PltAdmin create(String username, String email, String password, PltAdminRole role) {
    if (pltAdminRepository.existsByUsername(username)) {
      throw new ConflictException(PlatformErrorCode.ADMIN_USERNAME_CONFLICT);
    }
    if (pltAdminRepository.existsByEmail(email)) {
      throw new ConflictException(PlatformErrorCode.ADMIN_EMAIL_CONFLICT);
    }
    passwordPolicyValidator.validate(password, null);

    PltAdmin admin = new PltAdmin();
    admin.setUsername(username);
    admin.setEmail(email);
    admin.setPasswordHash(passwordEncoder.encode(password));
    admin.setPltAdminRole(role);
    admin.setStatus(STATUS_ACTIVE);
    admin.setPasswordChangedAt(OffsetDateTime.now());

    final PltAdmin saved;
    try {
      saved = pltAdminRepository.save(admin);
    } catch (DataIntegrityViolationException e) {
      throw toConflict(e);
    }
    log.info(
        "[plt-admin-mgmt] created admin id={} username={} role={}",
        saved.getId(),
        saved.getUsername(),
        saved.getPltAdminRole());
    return saved;
  }

  public List<PltAdmin> list() {
    return pltAdminRepository.findAll();
  }

  public PltAdmin disable(long targetId, long actingAdminId) {
    if (targetId == actingAdminId) {
      throw new BadRequestException(PlatformErrorCode.CANNOT_DISABLE_SELF);
    }
    PltAdmin admin = findOrThrow(targetId);
    if (STATUS_INACTIVE.equals(admin.getStatus())) {
      if (log.isDebugEnabled()) {
        log.debug("[plt-admin-mgmt] disable no-op, admin id={} already inactive", targetId);
      }
      return admin;
    }
    admin.setStatus(STATUS_INACTIVE);
    PltAdmin saved = pltAdminRepository.save(admin);
    log.info(
        "[plt-admin-mgmt] disabled admin id={} username={} by={}",
        saved.getId(),
        saved.getUsername(),
        actingAdminId);
    return saved;
  }

  public PltAdmin enable(long targetId) {
    PltAdmin admin = findOrThrow(targetId);
    if (STATUS_ACTIVE.equals(admin.getStatus())) {
      if (log.isDebugEnabled()) {
        log.debug("[plt-admin-mgmt] enable no-op, admin id={} already active", targetId);
      }
      return admin;
    }
    admin.setStatus(STATUS_ACTIVE);
    PltAdmin saved = pltAdminRepository.save(admin);
    log.info(
        "[plt-admin-mgmt] enabled admin id={} username={}", saved.getId(), saved.getUsername());
    return saved;
  }

  public PltAdmin resetPassword(long targetId, String newPassword) {
    PltAdmin admin = findOrThrow(targetId);
    passwordPolicyValidator.validate(newPassword, null);
    String oldHash = admin.getPasswordHash();
    admin.setPasswordHistory(
        passwordPolicyValidator.appendToHistory(oldHash, admin.getPasswordHistory()));
    admin.setPasswordHash(passwordEncoder.encode(newPassword));
    admin.setPasswordChangedAt(OffsetDateTime.now());
    PltAdmin saved = pltAdminRepository.save(admin);
    log.info(
        "[plt-admin-mgmt] password reset for admin id={} username={}",
        saved.getId(),
        saved.getUsername());
    return saved;
  }

  private PltAdmin findOrThrow(long targetId) {
    return pltAdminRepository
        .findById(targetId)
        .orElseThrow(() -> new NotFoundException(PlatformErrorCode.ADMIN_TARGET_NOT_FOUND));
  }

  private ConflictException toConflict(DataIntegrityViolationException e) {
    String detail = String.valueOf(e.getMessage());
    if (detail.contains(UK_EMAIL_INDEX)) {
      return new ConflictException(PlatformErrorCode.ADMIN_EMAIL_CONFLICT, e);
    }
    if (detail.contains(UK_USERNAME_INDEX)) {
      return new ConflictException(PlatformErrorCode.ADMIN_USERNAME_CONFLICT, e);
    }
    throw e;
  }
}
