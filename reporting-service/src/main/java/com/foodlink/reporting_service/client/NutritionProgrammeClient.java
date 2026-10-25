package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.dto.external.NutritionProgrammeDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class NutritionProgrammeClient extends BaseServiceClient {

    private final String baseUrl;

    public NutritionProgrammeClient(@Qualifier("serviceRestClient") RestClient restClient,
                                    @Value("${services.nutrition-programme.url}") String baseUrl) {
        super(restClient);
        this.baseUrl = baseUrl;
    }

    @Override
    protected String getServiceName() {
        return "nutrition-programme-service";
    }

    public List<NutritionProgrammeDTO> getAllProgrammes() {
        return fetchList(baseUrl + "/api/programmes",
                new ParameterizedTypeReference<>() {});
    }

    public List<NutritionProgrammeDTO> getByStatus(String status) {
        return fetchList(baseUrl + "/api/programmes/status/" + status,
                new ParameterizedTypeReference<>() {});
    }
}