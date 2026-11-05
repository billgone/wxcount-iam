/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.framework.web;

import com.wxcount.common.exception.ForbiddenException;
import com.wxcount.common.exception.InternalErrorException;
import com.wxcount.iam.core.framework.iam.IamUserContext;
import com.wxcount.iam.sdk.error.IamErrorCode;
import java.util.List;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
public class CurrentUserArgumentResolver
    implements HandlerMethodArgumentResolver, WebMvcConfigurer {

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return parameter.hasParameterAnnotation(CurrentUser.class);
  }

  @Override
  public Object resolveArgument(
      MethodParameter parameter,
      ModelAndViewContainer mavContainer,
      NativeWebRequest webRequest,
      WebDataBinderFactory binderFactory) {

    UserContext ctx = UserContext.get();
    if (ctx == null) {
      throw new ForbiddenException(
          IamErrorCode.ACCESS_DENIED, "user endpoint requires a user identity (machine token)");
    }
    if (!(ctx instanceof IamUserContext)) {
      throw new InternalErrorException(
          IamErrorCode.USER_CONTEXT_TYPE_MISMATCH,
          "UserContext type mismatch: expected IamUserContext, got " + ctx.getClass().getName());
    }
    return ctx;
  }

  @Override
  public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
    resolvers.add(this);
  }
}
