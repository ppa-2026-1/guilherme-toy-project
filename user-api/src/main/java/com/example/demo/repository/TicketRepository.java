package com.example.demo.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.demo.repository.entity.Ticket;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@Repository
public class TicketRepository {

    private final EntityManager em;

    public TicketRepository(EntityManager em) {
        this.em = em;
    }

     // GET ALL (apenas ativos)
     public List<Ticket> findAll() {
        return em.createQuery("FROM Ticket t WHERE t.ativo = true", Ticket.class)
        .getResultList();
    }

    // GET BY ID
    public Optional<Ticket> findById(Integer id) {
        return em.createQuery("FROM Ticket t where t.id = :id", Ticket.class)
        .setParameter("id", id)
        .getResultStream()
        .findFirst();
    }

    // POST / UPDATE TICKET
    
    @Transactional
    public void save(Ticket ticket) {
        if (ticket.getId() == null) {
            em.persist(ticket);
        } else {
            em.merge(ticket);
        }
    }


    // SOFT DELETE TICKET
    @Transactional
    public void softDelete(Integer id) {
        em.createQuery("UPDATE Ticket t SET t.ativo = false, t.deletedAt = :deletedAt WHERE t.id = :id")
          .setParameter("id", id)
          .setParameter("deletedAt", LocalDateTime.now())
          .executeUpdate();
    }

    // RESTORE TICKET
    @Transactional
    public void restoreTicket(Integer id) {
        em.createQuery("UPDATE Ticket t SET t.ativo = true, t.deletedAt = null WHERE t.id = :id")
        .setParameter("id", id)
        .executeUpdate();
    }

    // GET ALL INATIVOS
    public List<Ticket> findAllInativos() {
        return em.createQuery("FROM Ticket t WHERE t.ativo = false ORDER BY t.deletedAt DESC", Ticket.class)
        .getResultList();
    }
    
    
}
