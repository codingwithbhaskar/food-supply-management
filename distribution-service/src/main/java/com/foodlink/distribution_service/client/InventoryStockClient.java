package com.foodlink.distribution_service.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodlink.distribution_service.exception.InventoryUnavailableException;
import com.foodlink.distribution_service.exception.StockAdjustmentRejectedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Moves stock in inventory-service. The two directions are named after what
 * they mean in the warehouse rather than after the sign of the number,
 * because getting that sign backwards would silently double stock instead of
 * consuming it.
 */
@Component
public class InventoryStockClient {

    private static final Logger log = LoggerFactory.getLogger(InventoryStockClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public InventoryStockClient(@Qualifier("inventoryRestClient") RestClient restClient,
                                ObjectMapper objectMapper,
                                @Value("${services.inventory.url}") String baseUrl) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
    }

    /** Stock leaving the warehouse for a beneficiary. */
    public void issueStock(Long inventoryId, Double quantity) {
        adjust(inventoryId, -Math.abs(quantity));
    }

    /** Stock coming back because a dispatch failed. */
    public void returnStock(Long inventoryId, Double quantity) {
        adjust(inventoryId, Math.abs(quantity));
    }

    private void adjust(Long inventoryId, double adjustment) {
        try {
            restClient.patch()
                    .uri(baseUrl + "/api/inventory/{id}/adjust?adjustment={adjustment}",
                            inventoryId, adjustment)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Adjusted batch {} by {}", inventoryId, adjustment);
        } catch (HttpClientErrorException ex) {
            // A 4xx is inventory-service judging the request, not a fault:
            // insufficient stock, a held batch, or no such batch.
            throw new StockAdjustmentRejectedException(describe(ex, inventoryId), ex);
        } catch (RestClientException ex) {
            // Connection refused, timeout, 5xx: the call may or may not have been
            // applied, so the caller must not treat the stock as moved.
            log.error("Stock adjustment of {} on batch {} could not be completed",
                    adjustment, inventoryId, ex);
            throw new InventoryUnavailableException(ex);
        } catch (IllegalStateException ex) {
            // No instance of inventory-service is registered with Eureka at all.
            // LoadBalancerInterceptor raises this before any HTTP request is made,
            // so it is NOT a RestClientException -- it used to escape both catch
            // blocks above and surface as a bare 500 from Spring's default error
            // page. The outcome is the same as any other unreachable case: nothing
            // was sent, so nothing moved.
            log.error("No instance of inventory-service is registered; batch {} was not adjusted by {}",
                    inventoryId, adjustment, ex);
            throw new InventoryUnavailableException(ex);
        }
    }

    /** Pull inventory-service's own message out of its error body. */
    private String describe(HttpClientErrorException ex, Long inventoryId) {
        try {
            JsonNode body = objectMapper.readTree(ex.getResponseBodyAsString());
            String message = body.path("message").asText(null);
            if (message != null && !message.isBlank()) {
                return message;
            }
        } catch (Exception ignored) {
            // Fall through to the generic message below.
        }
        return "inventory-service rejected the stock movement for batch " + inventoryId
                + " (" + ex.getStatusCode() + ")";
    }
}
