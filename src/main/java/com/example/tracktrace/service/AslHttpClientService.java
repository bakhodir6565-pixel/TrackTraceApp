package com.example.tracktrace.service;

import com.example.tracktrace.config.AslProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class AslHttpClientService {
    private final RestTemplate restTemplate;
    private final AslProperties aslProperties;

    public void sendAggregation(String payloadJson) {
        if (!aslProperties.isEnabled()) {
            return;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aslProperties.getToken());

        HttpEntity<String> req = new HttpEntity<>(payloadJson, headers);
        ResponseEntity<String> resp = restTemplate.exchange(
                aslProperties.getUrl(),
                HttpMethod.POST,
                req,
                String.class
        );

        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("ASL call failed. status=" + resp.getStatusCode());
        }
    }
}