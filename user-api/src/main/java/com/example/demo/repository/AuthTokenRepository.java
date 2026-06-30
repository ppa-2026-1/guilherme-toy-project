package com.example.demo.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.demo.repository.entity.AuthToken;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@Repository
public class AuthTokenRepository {

    private final EntityManager em;

    public AuthTokenRepository(EntityManager em) {
        this.em = em;
    }

    public Optional<AuthToken> findByToken(String token) {
        return em.createQuery(
                "FROM AuthToken t WHERE t.token = :token", AuthToken.class)
            .setParameter("token", token)
            .getResultStream()
            .findFirst();
    }

    @Transactional
    public void save(AuthToken token) {
        if (token.getId() == null) em.persist(token);
        else em.merge(token);
    }

    @Transactional
    public int deleteByToken(String token) {
        return em.createQuery("DELETE FROM AuthToken t WHERE t.token = :token")
            .setParameter("token", token)
            .executeUpdate();
    }
}
