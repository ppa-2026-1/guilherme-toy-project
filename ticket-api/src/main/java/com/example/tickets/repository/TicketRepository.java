package com.example.tickets.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.tickets.repository.entity.Ticket;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@Repository
public class TicketRepository {

    private final EntityManager em;

    public TicketRepository(EntityManager em) { this.em = em; }

    public List<Ticket> findAll() {
        return em.createQuery("FROM Ticket t WHERE t.ativo = true", Ticket.class)
                 .getResultList();
    }

    public Optional<Ticket> findById(Integer id) {
        return em.createQuery("FROM Ticket t WHERE t.id = :id", Ticket.class)
                 .setParameter("id", id)
                 .getResultStream().findFirst();
    }

    @Transactional
    public Ticket save(Ticket ticket) {
        if (ticket.getId() == null) {
            em.persist(ticket);
            return ticket;
        }
        return em.merge(ticket);
    }

    @Transactional
    public void softDelete(Integer id) {
        em.createQuery("UPDATE Ticket t SET t.ativo = false, t.deletedAt = :d WHERE t.id = :id")
          .setParameter("id", id)
          .setParameter("d", LocalDateTime.now())
          .executeUpdate();
    }

    @Transactional
    public void restoreTicket(Integer id) {
        em.createQuery("UPDATE Ticket t SET t.ativo = true, t.deletedAt = null WHERE t.id = :id")
          .setParameter("id", id)
          .executeUpdate();
    }

    public List<Ticket> findAllInativos() {
        return em.createQuery(
            "FROM Ticket t WHERE t.ativo = false ORDER BY t.deletedAt DESC", Ticket.class)
          .getResultList();
    }
}
