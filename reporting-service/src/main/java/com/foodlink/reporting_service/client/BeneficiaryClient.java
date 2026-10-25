package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.dto.external.BeneficiaryDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class BeneficiaryClient extends BaseServiceClient {

    private final String baseUrl;

    public BeneficiaryClient(@Qualifier("serviceRestClient") RestClient restClient,
                             @Value("${services.beneficiary.url}") String baseUrl) {
        super(restClient);
        this.baseUrl = baseUrl;
    }

    @Override
    protected String getServiceName() {
        return "beneficiary-service";
    }

    public List<BeneficiaryDTO> getAllBeneficiaries() {
        return fetchList(baseUrl + "/api/beneficiaries",
                new ParameterizedTypeReference<>() {});
    }

    public List<BeneficiaryDTO> getActiveBeneficiaries() {
        return fetchList(baseUrl + "/api/beneficiaries/active",
                new ParameterizedTypeReference<>() {});
    }
}