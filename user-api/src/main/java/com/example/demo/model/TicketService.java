package com.example.demo.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.dto.NewTicketDTO;
import com.example.demo.model.enums.TicketStatus;
import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.entity.Ticket;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public void registerNewTicket(NewTicketDTO dto) {
        if (isBlank(dto.acao())) {
            throw new IllegalArgumentException("Ação é obrigatória");
        }
        if (isBlank(dto.equipamento())) {
            throw new IllegalArgumentException("Equipamento é obrigatório");
        }
        if (isBlank(dto.detalhes())) {
            throw new IllegalArgumentException("Detalhes é obrigatório");
        }
        if (dto.id_solicitante() == null) {
            throw new IllegalArgumentException("Todo ticket deve ter um solicitante (criador)");
        }
        if (userRepository.findById(dto.id_solicitante()).isEmpty()) {
            throw new IllegalArgumentException("Solicitante não encontrado");
        }

        Integer destinatarioId = dto.id_destinatario() != null
            ? dto.id_destinatario()
            : dto.id_solicitante();

        if (!destinatarioId.equals(dto.id_solicitante())
            && userRepository.findById(destinatarioId).isEmpty()) {
            throw new IllegalArgumentException("Destinatário não encontrado");
        }

        Ticket ticket = new Ticket();
        ticket.setAcao(dto.acao());
        ticket.setEquipamento(dto.equipamento());
        ticket.setDetalhes(dto.detalhes());
        ticket.setId_solicitante(dto.id_solicitante());
        ticket.setId_destinatario(destinatarioId);
        ticket.setStatus(TicketStatus.PENDENTE);
        ticket.setObservadores(
            dto.observadores() == null ? new ArrayList<>() : new ArrayList<>(dto.observadores())
        );

        ticketRepository.save(ticket);
    }

    public void startTicket(Integer ticketId, Integer responsavelId) {
        Ticket ticket = loadActive(ticketId);
        if (ticket.getStatus() != TicketStatus.PENDENTE) {
            throw new IllegalArgumentException(
                "Apenas tickets PENDENTES podem ser colocados em andamento");
        }
        if (responsavelId == null) {
            throw new IllegalArgumentException(
                "Responsável é obrigatório ao iniciar o atendimento");
        }
        if (userRepository.findById(responsavelId).isEmpty()) {
            throw new IllegalArgumentException("Responsável não encontrado");
        }

        ticket.setId_responsavel(responsavelId);
        ticket.setStatus(TicketStatus.EM_ANDAMENTO);
        ticketRepository.save(ticket);
    }

    public void finishTicket(Integer ticketId) {
        Ticket ticket = loadActive(ticketId);
        if (ticket.getStatus() != TicketStatus.EM_ANDAMENTO) {
            throw new IllegalArgumentException(
                "Só tickets EM_ANDAMENTO podem ser concluídos");
        }
        ticket.setStatus(TicketStatus.CONCLUIDO);
        ticketRepository.save(ticket);
    }

    public void cancelTicket(Integer ticketId, String motivo) {
        Ticket ticket = loadActive(ticketId);
        if (ticket.getStatus() == TicketStatus.CONCLUIDO
            || ticket.getStatus() == TicketStatus.CANCELADO) {
            throw new IllegalArgumentException(
                "Ticket já finalizado não pode ser cancelado");
        }
        if (isBlank(motivo)) {
            throw new IllegalArgumentException("Motivo é obrigatório ao cancelar um ticket");
        }
        ticket.setStatus(TicketStatus.CANCELADO);
        ticket.setMotivo(motivo);
        ticketRepository.save(ticket);
    }

    public void softDeleteTicket(Integer id) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket não encontrado"));
        if (!ticket.getAtivo()) {
            throw new IllegalArgumentException("Ticket já está inativo");
        }
        ticketRepository.softDelete(id);
    }

    public List<Ticket> getTicketsInativos() {
        return ticketRepository.findAllInativos();
    }

    public void restoreTicket(Integer id) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket não encontrado"));
        if (ticket.getAtivo()) {
            throw new IllegalArgumentException("Ticket já está ativo");
        }
        ticketRepository.restoreTicket(id);
    }

    private Ticket loadActive(Integer id) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket não encontrado"));
        if (!ticket.getAtivo()) {
            throw new IllegalArgumentException("Ticket inativo");
        }
        return ticket;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
