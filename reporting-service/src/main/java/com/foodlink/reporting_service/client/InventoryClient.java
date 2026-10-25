package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.dto.external.InventoryDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class InventoryClient extends BaseServiceClient {

    private final String baseUrl;

    public InventoryClient(@Qualifier("serviceRestClient") RestClient restClient,
                           @Value("${services.inventory.url}") String baseUrl) {
        super(restClient);
        this.baseUrl = baseUrl;
    }

    @Override
    protected String getServiceName() {
        return "inventory-service";
    }

    public List<InventoryDTO> getAllInventory() {
        return fetchList(baseUrl + "/api/inventory",
                new ParameterizedTypeReference<>() {});
    }

    public List<InventoryDTO> getLowStockItems() {
        return fetchList(baseUrl + "/api/inventory/low-stock",
                new ParameterizedTypeReference<>() {});
    }

    public List<InventoryDTO> getExpiredItems() {
        return fetchList(baseUrl + "/api/inventory/expired",
                new ParameterizedTypeReference<>() {});
    }

    public List<InventoryDTO> getExpiringSoon(int days) {
        return fetchList(baseUrl + "/api/inventory/expiring-soon?days=" + days,
                new ParameterizedTypeReference<>() {});
    }
}