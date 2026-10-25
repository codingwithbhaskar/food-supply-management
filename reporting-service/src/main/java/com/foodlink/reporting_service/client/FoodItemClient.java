package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.dto.external.FoodItemDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class FoodItemClient extends BaseServiceClient {

    private final String baseUrl;

    public FoodItemClient(@Qualifier("serviceRestClient") RestClient restClient,
                          @Value("${services.food-item.url}") String baseUrl) {
        super(restClient);
        this.baseUrl = baseUrl;
    }

    @Override
    protected String getServiceName() {
        return "food-item-service";
    }

    public List<FoodItemDTO> getAllFoodItems() {
        return fetchList(baseUrl + "/api/food-items",
                new ParameterizedTypeReference<>() {});
    }

    public List<FoodItemDTO> getActiveFoodItems() {
        return fetchList(baseUrl + "/api/food-items/active",
                new ParameterizedTypeReference<>() {});
    }
}