package com.example.demo.transversal.integration;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TicketClient {

    private static final Logger log = LoggerFactory.getLogger(TicketClient.class);
    private final RestClient http;

    public TicketClient(@Value("${services.tickets.url:http://localhost:8081}") String baseUrl) {
        this.http = RestClient.builder().baseUrl(baseUrl).build();
    }

    public void createWorkstationSetupTicket(Integer userId, String userEmail) {
        try {
            http.post()
                .uri("/api/v1/tickets")
                .body(Map.of(
                    "id_solicitante", userId,
                    "acao", "Instalação de workstation",
                    "equipamento", "Workstation padrão",
                    "detalhes", "Provisionar máquina e ambiente para o novo usuário",
                    "observadores", List.of(userEmail)
                ))
                .retrieve()
                .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Falha ao criar ticket de workstation para user {}: {}",
                userId, e.getMessage());
        }
    }
}
