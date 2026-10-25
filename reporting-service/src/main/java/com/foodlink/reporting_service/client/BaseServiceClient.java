package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public abstract class BaseServiceClient {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final RestClient restClient;

    protected BaseServiceClient(@Qualifier("serviceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    protected abstract String getServiceName();

    protected <T> List<T> fetchList(String url, ParameterizedTypeReference<List<T>> typeRef) {
        try {
            List<T> result = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(typeRef);
            return result != null ? result : Collections.emptyList();
        } catch (Exception ex) {
            log.warn("Failed to fetch list from {} at {}: {}", getServiceName(), url, ex.getMessage());
            throw new ServiceUnavailableException(getServiceName(), ex);
        }
    }

    protected <T> Optional<T> fetchObject(String url, Class<T> type) {
        try {
            return Optional.ofNullable(
                    restClient.get()
                            .uri(url)
                            .retrieve()
                            .body(type)
            );
        } catch (Exception ex) {
            log.warn("Failed to fetch object from {} at {}: {}", getServiceName(), url, ex.getMessage());
            throw new ServiceUnavailableException(getServiceName(), ex);
        }
    }
}