package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public abstract class BaseServiceClient {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final RestClient restClient;

    // Not final, because these arrive by setter injection rather than
    // through the constructor. See setResilienceRegistries below.
    private CircuitBreakerRegistry circuitBreakerRegistry;
    private RetryRegistry retryRegistry;

    protected BaseServiceClient(@Qualifier("serviceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Spring calls this on every concrete client. Injecting here
     * instead of through the constructor keeps all seven subclasses
     * free of parameters they never use themselves.
     */
    @Autowired
    void setResilienceRegistries(CircuitBreakerRegistry circuitBreakerRegistry,
                                 RetryRegistry retryRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
    }

    protected abstract String getServiceName();

    /**
     * Runs a call through this service's own circuit breaker and retry.
     *
     * Both are created the first time they are asked for, named after
     * getServiceName(), and inherit resilience4j.*.configs.default from
     * application.properties. Seven clients means seven independent
     * breakers, so a dead inventory-service never blocks calls to
     * food-item-service.
     *
     * Retry wraps the circuit breaker, not the other way round. When
     * the breaker is open it throws CallNotPermittedException, which
     * the retry config ignores -- so an open circuit fails once and
     * immediately, instead of burning three attempts.
     */
    private <T> T resilient(Supplier<T> call) {
        CircuitBreaker circuitBreaker =
                circuitBreakerRegistry.circuitBreaker(getServiceName());
        Retry retry = retryRegistry.retry(getServiceName());

        Supplier<T> withBreaker = CircuitBreaker.decorateSupplier(circuitBreaker, call);
        Supplier<T> withRetry = Retry.decorateSupplier(retry, withBreaker);

        return withRetry.get();
    }

    protected <T> List<T> fetchList(String url, ParameterizedTypeReference<List<T>> typeRef) {
        try {
            List<T> result = resilient(() -> restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(typeRef));
            return result != null ? result : Collections.emptyList();
        } catch (Exception ex) {
            log.warn("Failed to fetch list from {} at {}: {}", getServiceName(), url, ex.getMessage());
            throw new ServiceUnavailableException(getServiceName(), ex);
        }
    }

    protected <T> Optional<T> fetchObject(String url, Class<T> type) {
        try {
            return Optional.ofNullable(
                    resilient(() -> restClient.get()
                            .uri(url)
                            .retrieve()
                            .body(type))
            );
        } catch (Exception ex) {
            log.warn("Failed to fetch object from {} at {}: {}", getServiceName(), url, ex.getMessage());
            throw new ServiceUnavailableException(getServiceName(), ex);
        }
    }
}
