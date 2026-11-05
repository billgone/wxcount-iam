/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.api;

import com.wxcount.iam.app.dispatch.EventDispatcher;
import com.wxcount.iam.app.dispatch.EventSubscription;
import com.wxcount.iam.sdk.api.EventSubscriptionApi;
import com.wxcount.iam.sdk.dto.EventSubscriptionRequest;
import com.wxcount.iam.sdk.dto.EventSubscriptionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EventSubscriptionController implements EventSubscriptionApi {

  private final EventDispatcher dispatcher;

  public EventSubscriptionController(EventDispatcher dispatcher) {
    this.dispatcher = dispatcher;
  }

  @Override
  @PostMapping("/event-subscriptions")
  public EventSubscriptionResponse register(@RequestBody EventSubscriptionRequest request) {
    return toResponse(dispatcher.register(request));
  }

  @Override
  @DeleteMapping("/event-subscriptions")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void unregister(@RequestParam("callbackUrl") String callbackUrl) {
    dispatcher.unregister(callbackUrl);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<String> onValidationFailure(IllegalArgumentException e) {
    return ResponseEntity.badRequest()
        .body(e.getMessage() == null ? "invalid request" : e.getMessage());
  }

  private static EventSubscriptionResponse toResponse(EventSubscription sub) {
    return new EventSubscriptionResponse(
        sub.getId(), sub.getCallbackUrl(), sub.getEventTypes(), sub.getStatus().name());
  }
}
