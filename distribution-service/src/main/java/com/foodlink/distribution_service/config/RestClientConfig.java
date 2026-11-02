package com.foodlink.distribution_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * HTTP client for the one outbound call this service makes: adjusting stock
 * in inventory-service when a distribution is dispatched or fails.
 *
 * JdkClientHttpRequestFactory, not SimpleClientHttpRequestFactory: the
 * latter is built on HttpURLConnection, which cannot send PATCH, and the
 * inventory adjust endpoint is a PATCH. reporting-service gets away with the
 * simple factory because it only ever issues GETs.
 *
 * The timeouts are deliberately short. A dispatch holds a caller's request
 * open while this runs, so a stalled call must fail fast as 503 rather than
 * hang.
 */
@Configuration
public class RestClientConfig {

    @Bean("inventoryRestClient")
    public RestClient inventoryRestClient(LoadBalancerInterceptor loadBalancerInterceptor) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        return RestClient.builder()
                .requestFactory(requestFactory)
                .requestInterceptor(loadBalancerInterceptor)
                .build();
    }
}
