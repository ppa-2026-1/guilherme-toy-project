package com.example.demo.model.dto;

import java.time.LocalDateTime;

public record TokenDTO(String token, String userHandle, LocalDateTime expiresAt) {}
