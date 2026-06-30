package com.example.demo.model;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.model.dto.TokenDTO;
import com.example.demo.repository.AuthTokenRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.entity.AuthToken;
import com.example.demo.repository.entity.User;

@Service
public class AuthService {

    private final AuthTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final long ttlSeconds;

    public AuthService(
        AuthTokenRepository tokenRepository,
        UserRepository userRepository,
        @Value("${app.auth.token-ttl-seconds:3600}") long ttlSeconds
    ) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.ttlSeconds = ttlSeconds;
    }

    public String validateToken(String token) {
        Optional<AuthToken> found = tokenRepository.findByToken(token);
        if (found.isEmpty()) return null;
        AuthToken t = found.get();
        if (t.getExpiresAt().isBefore(LocalDateTime.now())) {
            tokenRepository.deleteByToken(token);
            return null;
        }
        return t.getUserHandle();
    }

    public TokenDTO login(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("username e password são obrigatórios");
        }
        User user = userRepository.findByHandle(username)
            .or(() -> userRepository.findByEmail(username))
            .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Credenciais inválidas");
        }

        LocalDateTime now = LocalDateTime.now();
        AuthToken t = new AuthToken();
        t.setToken(UUID.randomUUID().toString().replace("-", ""));
        t.setUserHandle(user.getHandle());
        t.setCreatedAt(now);
        t.setExpiresAt(now.plusSeconds(ttlSeconds));
        tokenRepository.save(t);

        return new TokenDTO(t.getToken(), t.getUserHandle(), t.getExpiresAt());
    }

    public void logout(String token) {
        if (token == null || token.isBlank()) return;
        tokenRepository.deleteByToken(token);
    }
}
