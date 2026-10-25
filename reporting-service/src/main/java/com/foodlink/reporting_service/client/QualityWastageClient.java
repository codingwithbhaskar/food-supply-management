package com.foodlink.reporting_service.client;

import com.foodlink.reporting_service.dto.external.WastageRecordDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class QualityWastageClient extends BaseServiceClient {

    private final String baseUrl;

    public QualityWastageClient(@Qualifier("serviceRestClient") RestClient restClient,
                                @Value("${services.quality-wastage.url}") String baseUrl) {
        super(restClient);
        this.baseUrl = baseUrl;
    }

    @Override
    protected String getServiceName() {
        return "quality-wastage-service";
    }

    public List<WastageRecordDTO> getAllWastageRecords() {
        return fetchList(baseUrl + "/api/wastage-records",
                new ParameterizedTypeReference<>() {});
    }
}