/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import com.wxcount.common.exception.BadRequestException;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.common.misc.NanoIdGenerator;
import com.wxcount.framework.event.hub.EventEnvelope;
import com.wxcount.framework.event.hub.transport.TransportSubscriber;
import com.wxcount.framework.web.ValidationErrorCode;
import com.wxcount.iam.sdk.dto.EventSubscriptionRequest;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class EventDispatcher {

  private static final String QUEUE_PREFIX = "dispatch.";

  @SuppressWarnings("PMD.FieldNamingConventions")
  private static final Logger log = LoggerFactory.getLogger(EventDispatcher.class);

  private final TransportSubscriber subscriber;

  private final EventSubscriptionRepository subscriptions;

  private final EventDeadLetterRepository deadLetters;

  private final WebhookPusher pusher;

  private final EventDispatchProperties properties;

  private final CallbackUrlPolicy callbackUrlPolicy;

  private final Map<String, EventSubscription> registry = new ConcurrentHashMap<>();

  public EventDispatcher(
      TransportSubscriber subscriber,
      EventSubscriptionRepository subscriptions,
      EventDeadLetterRepository deadLetters,
      WebhookPusher pusher,
      EventDispatchProperties properties,
      CallbackUrlPolicy callbackUrlPolicy) {
    this.subscriber = subscriber;
    this.subscriptions = subscriptions;
    this.deadLetters = deadLetters;
    this.pusher = pusher;
    this.properties = properties;
    this.callbackUrlPolicy = callbackUrlPolicy;
  }

  @EventListener(ApplicationReadyEvent.class)
  public void resubscribeFromDatabase() {
    List<EventSubscription> active = subscriptions.findByStatus(EventSubscriptionStatus.ACTIVE);
    for (EventSubscription sub : active) {
      if (registry.putIfAbsent(sub.getId(), sub) == null) {
        subscribeQueue(sub);
      }
    }
    log.info("[event-dispatch] startup recovery completed: activeSubscriptions={}", active.size());
  }

  public EventSubscription register(EventSubscriptionRequest request) {
    if (!StringUtils.hasText(request.callbackUrl())) {
      throw new BadRequestException(
          ValidationErrorCode.VALIDATION_FAILED,
          "callbackUrl must not be blank",
          new Object[] {"callbackUrl must not be blank"});
    }
    if (request.eventTypes() == null
        || request.eventTypes().isEmpty()
        || request.eventTypes().stream().anyMatch(type -> !StringUtils.hasText(type))) {
      throw new BadRequestException(
          ValidationErrorCode.VALIDATION_FAILED,
          "eventTypes must not be empty and every entry must not be blank",
          new Object[] {"eventTypes must not be empty and every entry must not be blank"});
    }

    callbackUrlPolicy.validate(request.callbackUrl());

    EventSubscription sub = subscriptions.findByCallbackUrl(request.callbackUrl()).orElse(null);
    if (sub == null) {
      sub = create(request);
    } else if (!sub.getEventTypes().equals(request.eventTypes())) {
      sub.setEventTypes(List.copyOf(request.eventTypes()));
      subscriptions.save(sub);
      log.info(
          "[event-dispatch] subscription eventTypes updated: id={}, eventTypes={}",
          sub.getId(),
          sub.getEventTypes());
    }

    if (registry.putIfAbsent(sub.getId(), sub) == null) {
      subscribeQueue(sub);
    } else {
      registry.put(sub.getId(), sub);
    }
    return sub;
  }

  public void unregister(String callbackUrl) {
    subscriptions
        .findByCallbackUrl(callbackUrl)
        .ifPresent(
            sub -> {
              subscriptions.delete(sub);
              registry.remove(sub.getId());
              log.info(
                  "[event-dispatch] subscription unregistered: id={}, callbackUrl={}",
                  sub.getId(),
                  callbackUrl);
            });
  }

  private void handle(String subscriptionId, EventEnvelope envelope) {
    EventSubscription sub = registry.get(subscriptionId);
    if (sub == null) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[event-dispatch] subscription unregistered, message ACK dropped: queue={}, eventId={}",
            QUEUE_PREFIX + subscriptionId,
            envelope.eventId());
      }
      return;
    }
    if (!sub.getEventTypes().contains(envelope.type())) {
      if (log.isDebugEnabled()) {
        log.debug(
            "[event-dispatch] envelope type not subscribed, ACK dropped: eventId={}, type={}, subscribed={}",
            envelope.eventId(),
            envelope.type(),
            sub.getEventTypes());
      }
      return;
    }
    deliverWithRetry(sub, envelope);
  }

  private void deliverWithRetry(EventSubscription sub, EventEnvelope envelope) {
    List<Duration> backoff = properties.getRetryBackoff();
    int maxAttempts = backoff.size() + 1;
    String lastError = null;
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      if (attempt > 1) {
        try {
          Thread.sleep(backoff.get(attempt - 2).toMillis());
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          recordDeadLetter(
              sub,
              envelope,
              attempt - 1,
              "interrupted during shutdown: backoff wait interrupted (message can be replayed from dead-letter table)");
          return;
        }
      }
      WebhookPusher.PushResult result = pusher.push(envelope, sub);
      if (result.ok()) {
        if (attempt > 1) {
          log.info(
              "[event-dispatch] delivery succeeded after retry: eventId={}, subscriptionId={}, attempt={}/{}",
              envelope.eventId(),
              sub.getId(),
              attempt,
              maxAttempts);
        }
        return;
      }
      lastError = result.error();
      if (attempt < maxAttempts) {
        log.warn(
            "[event-dispatch] webhook push failed ({}/{}), retrying in {}ms: eventId={}, type={}, subscriptionId={}, error={}",
            attempt,
            maxAttempts,
            backoff.get(attempt - 1).toMillis(),
            envelope.eventId(),
            envelope.type(),
            sub.getId(),
            lastError);
      } else {
        log.warn(
            "[event-dispatch] webhook push failed ({}/{}), retries exhausted, moving to dead letter: eventId={}, type={}, subscriptionId={}, error={}",
            attempt,
            maxAttempts,
            envelope.eventId(),
            envelope.type(),
            sub.getId(),
            lastError);
      }
    }
    recordDeadLetter(sub, envelope, maxAttempts, lastError);
  }

  private void recordDeadLetter(
      EventSubscription sub, EventEnvelope envelope, int attempts, String error) {
    EventDeadLetter deadLetter = new EventDeadLetter();
    deadLetter.setSubscriptionId(sub.getId());
    deadLetter.setEventId(envelope.eventId());
    deadLetter.setPayload(JacksonHelper.str(envelope));
    deadLetter.setError(error);
    deadLetter.setAttempts(attempts);
    deadLetters.save(deadLetter);
    log.error(
        "[event-dispatch] delivery exceeded max attempts, moved to dead letter: eventId={}, type={}, subscriptionId={}, attempts={}, lastError={}",
        envelope.eventId(),
        envelope.type(),
        sub.getId(),
        attempts,
        error);
  }

  private EventSubscription create(EventSubscriptionRequest request) {
    EventSubscription sub = new EventSubscription();
    sub.setId(NanoIdGenerator.next());
    sub.setCallbackUrl(request.callbackUrl());
    sub.setEventTypes(List.copyOf(request.eventTypes()));
    sub.setSecret(null);
    sub.setStatus(EventSubscriptionStatus.ACTIVE);
    return subscriptions.save(sub);
  }

  private void subscribeQueue(EventSubscription sub) {
    String queue = QUEUE_PREFIX + sub.getId();
    subscriber.subscribe(queue, envelope -> handle(sub.getId(), envelope));
    log.info(
        "[event-dispatch] subscription consumer attached: queue={}, callbackUrl={}, eventTypes={}",
        queue,
        sub.getCallbackUrl(),
        sub.getEventTypes());
  }
}
