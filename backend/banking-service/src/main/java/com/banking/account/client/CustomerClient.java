package com.banking.account.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

// This class talks to the customer-service using REST.
@Component
public class CustomerClient {

    private final RestClient restClient;

    public CustomerClient(@Value("${customer.service.url}") String customerServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(customerServiceUrl)
                .build();
    }

    // Returns true only if the customer exists. We send the user's token because
    // customer-service also checks that the customer belongs to the logged in user.
    public boolean customerExists(Long customerId, String token) {
        try {
            restClient.get()
                    .uri("/api/customers/{id}", customerId)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404 || ex.getStatusCode().value() == 403) {
                return false;
            }
            throw ex;
        }
    }
}
