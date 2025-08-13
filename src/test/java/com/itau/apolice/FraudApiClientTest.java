package com.itau.apolice;

import com.itau.client.FraudApiClient;
import com.itau.dto.FraudCheckResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.web.client.MockRestServiceServer;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;


public class FraudApiClientTest {

    @Test
    void checkFraud_shouldReturnResponse() {
        RestTemplate restTemplate = new RestTemplate();
        FraudApiClient client = new FraudApiClient(restTemplate);

        MockRestServiceServer mockServer = MockRestServiceServer.createServer(restTemplate);

        UUID id = UUID.randomUUID();
        String url = "http://localhost:8080/fraud-check/" + id;

        String json = """
            {
              "orderId": "%s",
              "classification": "HIGH_RISK"
            }
        """.formatted(id);

        mockServer.expect(requestTo(url))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        FraudCheckResponse response = client.checkFraud(id);

        assertThat(response).isNotNull();
        assertThat(response.getOrderId()).isEqualTo(id);

        mockServer.verify();
    }
}
