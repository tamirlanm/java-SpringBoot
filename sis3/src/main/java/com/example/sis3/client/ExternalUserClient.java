package com.example.sis3.client;

import com.example.sis3.dto.ExternalUserResponse;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.function.Supplier;

@Component
public class ExternalUserClient {

    private static final Logger log =
            LoggerFactory.getLogger(ExternalUserClient.class);

    private final RestClient restClient;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public ExternalUserClient(
            RestClient.Builder builder,
            @Value("${external.api.base-url}") String baseUrl
    ) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();

        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(500))
                .retryExceptions(
                        ResourceAccessException.class,
                        HttpServerErrorException.class
                )
                .build();

        this.retry = Retry.of(
                "external-user-api",
                retryConfig
        );

        CircuitBreakerConfig breakerConfig =
                CircuitBreakerConfig.custom()
                        .failureRateThreshold(50)
                        .slidingWindowSize(4)
                        .minimumNumberOfCalls(3)
                        .waitDurationInOpenState(
                                Duration.ofSeconds(10)
                        )
                        .permittedNumberOfCallsInHalfOpenState(2)
                        .ignoreExceptions(
                                HttpClientErrorException.class
                        )
                        .build();

        this.circuitBreaker = CircuitBreaker.of(
                "external-user-api",
                breakerConfig
        );

        retry.getEventPublisher().onRetry(event ->
                log.warn(
                        "Retry attempt: {}",
                        event.getNumberOfRetryAttempts()
                )
        );

        circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                        log.warn(
                                "Circuit breaker: {}",
                                event.getStateTransition()
                        )
                );
    }

    public ExternalUserResponse getUser(Long id) {

        Supplier<ExternalUserResponse> request = () -> {

            log.info("Requesting external user {}", id);

            ExternalUserResponse response = restClient.get()
                    .uri("/users/{id}", id)
                    .retrieve()
                    .body(ExternalUserResponse.class);

            if (response == null) {
                throw new RestClientException(
                        "External API returned an empty response"
                );
            }

            return new ExternalUserResponse(
                    response.id(),
                    response.name(),
                    response.email(),
                    false
            );
        };

        Supplier<ExternalUserResponse> withRetry =
                Retry.decorateSupplier(retry, request);

        Supplier<ExternalUserResponse> protectedRequest =
                CircuitBreaker.decorateSupplier(
                        circuitBreaker,
                        withRetry
                );

        try {

            return protectedRequest.get();

        } catch (HttpClientErrorException.NotFound exception) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "External user not found"
            );

        } catch (RuntimeException exception) {

            log.error("External API request failed", exception);

            return new ExternalUserResponse(
                    id,
                    "Unavailable",
                    null,
                    true
            );
        }
    }
}