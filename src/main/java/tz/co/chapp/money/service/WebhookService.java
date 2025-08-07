package tz.co.chapp.money.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.co.chapp.money.dto.WebhookEvent;
import tz.co.chapp.money.entity.WebhookDelivery;
import tz.co.chapp.money.entity.WebhookEndpoint;
import tz.co.chapp.money.repository.WebhookDeliveryRepository;
import tz.co.chapp.money.repository.WebhookEndpointRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookEndpointRepository endpointRepo;
    private final WebhookDeliveryRepository deliveryRepo;
    private final RestTemplate restTemplate;

    public void fire(String eventType, String reference, Object data) {
        List<WebhookEndpoint> endpoints = endpointRepo.findByEventTypeAndActiveTrue(eventType);

        for (WebhookEndpoint endpoint : endpoints) {
            try {
                WebhookEvent event = WebhookEvent.builder()
                        .eventType(eventType)
                        .reference(reference)
                        .data(data)
                        .timestamp(LocalDateTime.now())
                        .build();

                String payload = new ObjectMapper().writeValueAsString(event);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("X-Webhook-Signature", generateHmac(endpoint.getSecret(), payload));

                HttpEntity<String> entity = new HttpEntity<>(payload, headers);

                ResponseEntity<String> response = restTemplate.postForEntity(endpoint.getUrl(), entity, String.class);

                deliveryRepo.save(WebhookDelivery.builder()
                        .endpoint(endpoint)
                        .payload(payload)
                        .delivered(true)
                        .retryCount(0)
                        .responseStatus(response.getStatusCode().toString())
                        .timestamp(LocalDateTime.now())
                        .build());

            } catch (Exception ex) {
                deliveryRepo.save(WebhookDelivery.builder()
                        .endpoint(endpoint)
                        .payload(data.toString())
                        .delivered(false)
                        .retryCount(1)
                        .timestamp(LocalDateTime.now())
                        .errorMessage(ex.getMessage())
                        .build());
            }
        }
    }

    private String generateHmac(String secret, String payload) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(keySpec);
        byte[] hmacBytes = mac.doFinal(payload.getBytes());
        return Base64.getEncoder().encodeToString(hmacBytes);
    }
}

