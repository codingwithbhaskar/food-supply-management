package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.dto.external.ProcurementDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class ProcurementClient extends BaseServiceClient {

    private final String baseUrl;

    public ProcurementClient(@Qualifier("serviceRestClient") RestClient restClient,
                             @Value("${services.procurement.url}") String baseUrl) {
        super(restClient);
        this.baseUrl = baseUrl;
    }

    @Override
    protected String getServiceName() {
        return "procurement-service";
    }

    public List<ProcurementDTO> getAllProcurements() {
        return fetchList(baseUrl + "/api/procurements",
                new ParameterizedTypeReference<>() {});
    }

    public List<ProcurementDTO> getOverdueOrders() {
        return fetchList(baseUrl + "/api/procurements/overdue",
                new ParameterizedTypeReference<>() {});
    }
}