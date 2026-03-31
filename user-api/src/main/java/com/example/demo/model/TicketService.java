package com.example.demo.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.dto.NewTicketDTO;
import com.example.demo.model.enums.TicketStatus;
import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.entity.Ticket;

@Service
public class TicketService {


    private TicketRepository ticketRepository;
    private UserRepository userRepository;


    public TicketService(TicketRepository ticketRepository, UserRepository userRepository){
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public void registerNewTicket(NewTicketDTO newTicket) {
        if (newTicket.acao() == null) {
            throw new IllegalArgumentException("Ação é obrigatória");
        }
        if (newTicket.detalhes() == null) {
            throw new IllegalArgumentException("Detalhes é obrigatório");
        }
        if (newTicket.equipamento() == null) {
            throw new IllegalArgumentException("Equipamento é obrigatório");
        }
        if (newTicket.id_solicitante() == null) {
            throw new IllegalArgumentException("Todo ticket deve ter um solicitante");
        }

        if (userRepository.findById(newTicket.id_solicitante()).isEmpty()){
            throw new IllegalArgumentException("Não foi encontrado o usuário solicitante");
        }

        Ticket ticket = new Ticket();

        ticket.setId_solicitante(newTicket.id_solicitante());
        ticket.setAcao(newTicket.acao());
        ticket.setDetalhes(newTicket.detalhes());
        ticket.setEquipamento(newTicket.equipamento());
        ticket.setObservadores(newTicket.observadores().toString());
        if(newTicket.status() != null){
            ticket.setStatus(newTicket.status());
        }else {
            ticket.setStatus(TicketStatus.PENDENTE);
        }
        if (newTicket.id_destinatario() == null) {
            ticket.setId_destinatario(newTicket.id_solicitante());
        }else {
            ticket.setId_destinatario(newTicket.id_destinatario());
        }
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setId_responsavel(newTicket.id_destinatario());


        ticketRepository.save(ticket);
    }

    public void softDeleteTicket(Integer id) {
        // Verifica se o ticket existe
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



}


