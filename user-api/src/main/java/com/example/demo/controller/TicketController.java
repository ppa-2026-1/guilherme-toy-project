package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.TicketService;
import com.example.demo.model.dto.NewTicketDTO;
import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.entity.Ticket;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private TicketRepository ticketRepository;
    private TicketService ticketService;

    public TicketController (
        TicketRepository ticketRepository,
        TicketService ticketService
    ) {
        this.ticketRepository = ticketRepository;
        this.ticketService = ticketService;
    }

    // CREATE
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(code = HttpStatus.CREATED)
    public void newTicket(@RequestBody NewTicketDTO newTicket){
        ticketService.registerNewTicket(newTicket);
    }

    // GET ALL
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Ticket>> getTickets() {
        return ResponseEntity.ok(ticketRepository.findAll());
    }
    // RESTORE BY ID

    @PutMapping("/{id}/restore")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void restoreTicket(@PathVariable("id") Integer id) {
        ticketService.restoreTicket(id);
    }

    // DELETE BY ID

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deleteTicket(@PathVariable("id") Integer id) {
        ticketService.softDeleteTicket(id);
    }


    // GET ALL INATIVOS
    @GetMapping(value = "/deleted", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Ticket>> getTicketsInativos() {
        return ResponseEntity.ok(ticketService.getTicketsInativos());
    }
}
