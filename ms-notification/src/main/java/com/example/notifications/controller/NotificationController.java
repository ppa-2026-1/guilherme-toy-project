package com.example.notifications.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.notifications.model.dto.NotificationDTO;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void send(@RequestBody NotificationDTO n) {
        // Implementação simplificada: apenas registra. Em produção dispararia
        // SMTP / SMS / push conforme o campo `media`.
        log.info("[{}] -> {} | {} | {}", n.media(), n.recipient(), n.title(), n.body());
    }
}
