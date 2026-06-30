package com.example.tickets.repository.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.tickets.model.enums.TicketStatus;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 255)
    private String acao;

    @Column(nullable = false, length = 255)
    private String equipamento;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String detalhes;

    @Column(nullable = false)
    private Integer id_solicitante;

    @Column(nullable = true)
    private Integer id_responsavel;

    @Column(nullable = false)
    private Integer id_destinatario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TicketStatus status;

    @Column(nullable = true, length = 255)
    private String motivo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ticket_observadores",
                     joinColumns = @JoinColumn(name = "ticket_id"))
    @Column(name = "email", length = 255)
    private List<String> observadores = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getAcao() { return acao; }
    public void setAcao(String acao) { this.acao = acao; }
    public String getEquipamento() { return equipamento; }
    public void setEquipamento(String equipamento) { this.equipamento = equipamento; }
    public String getDetalhes() { return detalhes; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }
    public Integer getId_solicitante() { return id_solicitante; }
    public void setId_solicitante(Integer v) { this.id_solicitante = v; }
    public Integer getId_responsavel() { return id_responsavel; }
    public void setId_responsavel(Integer v) { this.id_responsavel = v; }
    public Integer getId_destinatario() { return id_destinatario; }
    public void setId_destinatario(Integer v) { this.id_destinatario = v; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public List<String> getObservadores() { return observadores; }
    public void setObservadores(List<String> o) {
        this.observadores = o == null ? new ArrayList<>() : o;
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime u) { this.updatedAt = u; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean a) { this.ativo = a; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime d) { this.deletedAt = d; }
}
