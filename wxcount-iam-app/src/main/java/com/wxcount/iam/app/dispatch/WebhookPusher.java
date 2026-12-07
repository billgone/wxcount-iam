/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.wxcount.common.error.SystemErrorCode;
import com.wxcount.common.exception.InternalErrorException;
import com.wxcount.common.json.JacksonHelper;
import com.wxcount.framework.event.hub.EventEnvelope;
import com.wxcount.iam.app.event.EventSigningService;
import java.net.http.HttpClient;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class WebhookPusher implements DisposableBean {

  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);

  private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

  static final Duration PUSH_ATTEMPT_BUDGET = CONNECT_TIMEOUT.plus(READ_TIMEOUT);

  private static final int ERROR_BODY_SNIPPET = 500;

  @SuppressWarnings("PMD.FieldNamingConventions")
  private static final Logger log = LoggerFactory.getLogger(WebhookPusher.class);

  private final EventSigningService signingService;

  private final HttpClient httpClient;

  private final RestClient restClient;

  public WebhookPusher(EventSigningService signingService) {
    this.signingService = signingService;
    this.httpClient = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();
    JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
    requestFactory.setReadTimeout(READ_TIMEOUT);
    this.restClient = RestClient.builder().requestFactory(requestFactory).build();
  }

  @Override
  public void destroy() {
    httpClient.close();
  }

  public PushResult push(EventEnvelope envelope, EventSubscription subscription) {
    byte[] body = JacksonHelper.bytes(envelope, false);
    String signature = signingService.sign(body);
    SignatureStamp stamp = SignatureStamp.of(signature);
    try {
      ResponseEntity<Void> response =
          restClient
              .post()
              .uri(subscription.getCallbackUrl())
              .header("X-Signature", signature)
              .header("X-Timestamp", String.valueOf(stamp.iat()))
              .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
              .body(body)
              .retrieve()
              .toBodilessEntity();
      if (log.isDebugEnabled()) {
        log.debug(
            "[event-dispatch] webhook push succeeded: eventId={}, url={}, status={}, iat={}, exp={}",
            envelope.eventId(),
            subscription.getCallbackUrl(),
            response.getStatusCode().value(),
            stamp.iat(),
            stamp.exp());
      }
      return PushResult.success();
    } catch (RestClientResponseException e) {
      return PushResult.failure(
          "HTTP "
              + e.getStatusCode().value()
              + ": "
              + snippet(e.getResponseBodyAsString())
              + stamp.diagnosisSuffix());
    } catch (ResourceAccessException e) {
      return PushResult.failure("IO: " + rootMessage(e) + stamp.diagnosisSuffix());
    }
  }

  public record PushResult(boolean ok, String error) {

    static PushResult success() {
      return new PushResult(true, null);
    }

    static PushResult failure(String error) {
      return new PushResult(false, error);
    }
  }

  private record SignatureStamp(long iat, long exp) {

    static SignatureStamp of(String compactJws) {
      try {
        JWSHeader header = JWSObject.parse(compactJws).getHeader();
        Object iat = header.getCustomParam("iat");
        Object exp = header.getCustomParam("exp");
        if (iat instanceof Number iatSeconds && exp instanceof Number expSeconds) {
          return new SignatureStamp(iatSeconds.longValue(), expSeconds.longValue());
        }
        throw new InternalErrorException(
            SystemErrorCode.ILLEGAL_STATE,
            "event JWS header is missing the iat/exp private parameter (signing contract violation)");
      } catch (ParseException e) {
        throw new InternalErrorException(
            SystemErrorCode.ILLEGAL_STATE,
            "event JWS parse failed (signing contract violation)",
            e);
      }
    }

    String diagnosisSuffix() {
      return " [iat=" + iat + " exp=" + exp + " now=" + Instant.now().getEpochSecond() + "]";
    }
  }

  private static String snippet(String body) {
    if (body == null) {
      return "";
    }
    String trimmed = body.strip();
    return trimmed.length() <= ERROR_BODY_SNIPPET
        ? trimmed
        : trimmed.substring(0, ERROR_BODY_SNIPPET) + "…";
  }

  private static String rootMessage(ResourceAccessException e) {
    Throwable cause = e;
    while (cause.getCause() != null) {
      cause = cause.getCause();
    }
    return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
  }
}
