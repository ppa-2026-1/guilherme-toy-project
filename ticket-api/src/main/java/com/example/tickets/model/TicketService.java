package com.example.tickets.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.tickets.model.dto.NewTicketDTO;
import com.example.tickets.model.enums.TicketStatus;
import com.example.tickets.repository.TicketRepository;
import com.example.tickets.repository.entity.Ticket;
import com.example.tickets.transversal.integration.NotificationClient;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final NotificationClient notificationClient;

    public TicketService(TicketRepository ticketRepository,
                         NotificationClient notificationClient) {
        this.ticketRepository = ticketRepository;
        this.notificationClient = notificationClient;
    }

    public Ticket registerNewTicket(NewTicketDTO dto) {
        if (isBlank(dto.acao()))        throw new IllegalArgumentException("Ação é obrigatória");
        if (isBlank(dto.equipamento())) throw new IllegalArgumentException("Equipamento é obrigatório");
        if (isBlank(dto.detalhes()))    throw new IllegalArgumentException("Detalhes é obrigatório");
        if (dto.id_solicitante() == null)
            throw new IllegalArgumentException("Solicitante é obrigatório");

        Integer destinatarioId = dto.id_destinatario() != null
            ? dto.id_destinatario()
            : dto.id_solicitante();

        Ticket t = new Ticket();
        t.setAcao(dto.acao());
        t.setEquipamento(dto.equipamento());
        t.setDetalhes(dto.detalhes());
        t.setId_solicitante(dto.id_solicitante());
        t.setId_destinatario(destinatarioId);
        t.setStatus(TicketStatus.PENDENTE);
        t.setObservadores(
            dto.observadores() == null ? new ArrayList<>() : new ArrayList<>(dto.observadores())
        );

        Ticket saved = ticketRepository.save(t);

        // Ao criar um ticket novo, notificar os interessados via ms-notification
        List<String> interessados = new ArrayList<>(saved.getObservadores());
        notificationClient.notify(
            interessados,
            "Novo ticket #" + saved.getId() + " — " + saved.getAcao(),
            "Ticket criado para o equipamento " + saved.getEquipamento()
                + ". Detalhes: " + saved.getDetalhes()
        );
        return saved;
    }

    public void startTicket(Integer id, Integer responsavelId) {
        Ticket t = loadActive(id);
        if (t.getStatus() != TicketStatus.PENDENTE)
            throw new IllegalArgumentException("Apenas tickets PENDENTES podem ser colocados em andamento");
        if (responsavelId == null)
            throw new IllegalArgumentException("Responsável é obrigatório ao iniciar o atendimento");

        t.setId_responsavel(responsavelId);
        t.setStatus(TicketStatus.EM_ANDAMENTO);
        ticketRepository.save(t);
    }

    public void finishTicket(Integer id) {
        Ticket t = loadActive(id);
        if (t.getStatus() != TicketStatus.EM_ANDAMENTO)
            throw new IllegalArgumentException("Só tickets EM_ANDAMENTO podem ser concluídos");
        t.setStatus(TicketStatus.CONCLUIDO);
        ticketRepository.save(t);
    }

    public void cancelTicket(Integer id, String motivo) {
        Ticket t = loadActive(id);
        if (t.getStatus() == TicketStatus.CONCLUIDO || t.getStatus() == TicketStatus.CANCELADO)
            throw new IllegalArgumentException("Ticket já finalizado não pode ser cancelado");
        if (isBlank(motivo))
            throw new IllegalArgumentException("Motivo é obrigatório ao cancelar um ticket");
        t.setStatus(TicketStatus.CANCELADO);
        t.setMotivo(motivo);
        ticketRepository.save(t);
    }

    public void softDeleteTicket(Integer id) {
        Ticket t = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket não encontrado"));
        if (!t.getAtivo()) throw new IllegalArgumentException("Ticket já está inativo");
        ticketRepository.softDelete(id);
    }

    public List<Ticket> getTicketsInativos() { return ticketRepository.findAllInativos(); }

    public void restoreTicket(Integer id) {
        Ticket t = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket não encontrado"));
        if (t.getAtivo()) throw new IllegalArgumentException("Ticket já está ativo");
        ticketRepository.restoreTicket(id);
    }

    private Ticket loadActive(Integer id) {
        Ticket t = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket não encontrado"));
        if (!t.getAtivo()) throw new IllegalArgumentException("Ticket inativo");
        return t;
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
