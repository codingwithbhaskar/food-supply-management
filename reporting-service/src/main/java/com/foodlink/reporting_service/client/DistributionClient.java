package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.dto.external.DistributionDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class DistributionClient extends BaseServiceClient {

    private final String baseUrl;

    public DistributionClient(@Qualifier("serviceRestClient") RestClient restClient,
                              @Value("${services.distribution.url}") String baseUrl) {
        super(restClient);
        this.baseUrl = baseUrl;
    }

    @Override
    protected String getServiceName() {
        return "distribution-service";
    }

    public List<DistributionDTO> getAllDistributions() {
        return fetchList(baseUrl + "/api/distributions",
                new ParameterizedTypeReference<>() {});
    }

    public List<DistributionDTO> getByStatus(String status) {
        return fetchList(baseUrl + "/api/distributions/status/" + status,
                new ParameterizedTypeReference<>() {});
    }
}