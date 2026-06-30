package com.example.tickets.model.dto;

import java.util.List;

public record NewTicketDTO(
    Integer id_solicitante,
    Integer id_destinatario,
    String acao,
    String equipamento,
    String detalhes,
    List<String> observadores
) {}
