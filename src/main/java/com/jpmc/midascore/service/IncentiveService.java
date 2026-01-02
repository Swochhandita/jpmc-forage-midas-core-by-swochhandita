package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class IncentiveService {
    private final RestTemplate restTemplate = new RestTemplate();
    private final String url = "http://localhost:8080/incentive";

    public Incentive getIncentive(Transaction transaction) {
        // This posts the transaction and automatically maps the response to an Incentive object
        return restTemplate.postForObject(url, transaction, Incentive.class);
    }
}