/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.oauth2.as;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

final class IdpLoginSessionManager {

  private final SecurityContextRepository securityContextRepository =
      new HttpSessionSecurityContextRepository();

  private final SessionAuthenticationStrategy sessionAuthenticationStrategy =
      new ChangeSessionIdAuthenticationStrategy();

  void establish(
      Authentication authentication, HttpServletRequest request, HttpServletResponse response) {

    clearTotpPending(request);
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.setContext(context);
    sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
    securityContextRepository.saveContext(context, request, response);
  }

  void saveTotpPending(
      TotpSecondFactorPending pending, HttpServletRequest request, HttpServletResponse response) {
    sessionAuthenticationStrategy.onAuthentication(pending.authentication(), request, response);
    request.getSession().setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, pending);
  }

  TotpSecondFactorPending readTotpPending(HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session == null) {
      return null;
    }
    Object attr = session.getAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE);
    return attr instanceof TotpSecondFactorPending pending ? pending : null;
  }

  void replaceTotpPending(TotpSecondFactorPending pending, HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session != null) {
      session.setAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE, pending);
    }
  }

  void clearTotpPending(HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session != null) {
      session.removeAttribute(TotpSecondFactorPending.SESSION_ATTRIBUTE);
    }
  }
}
