package com.example.tickets.transversal.integration;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestClient http;

    public NotificationClient(
        @Value("${services.notifications.url:http://localhost:8082}") String baseUrl
    ) {
        this.http = RestClient.builder().baseUrl(baseUrl).build();
    }

    public void notify(List<String> recipients, String title, String body) {
        if (recipients == null || recipients.isEmpty()) return;
        for (String to : recipients) {
            try {
                http.post()
                    .uri("/api/v1/notifications")
                    .body(Map.of(
                        "recipient", to,
                        "title", title,
                        "body", body,
                        "media", List.of("mail")
                    ))
                    .retrieve()
                    .toBodilessEntity();
            } catch (Exception e) {
                log.warn("Falha ao notificar {}: {}", to, e.getMessage());
            }
        }
    }
}
