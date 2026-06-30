CREATE TABLE IF NOT EXISTS tickets (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    id_solicitante  INTEGER NOT NULL,
    id_responsavel  INTEGER,
    id_destinatario INTEGER NOT NULL,
    acao            VARCHAR(255) NOT NULL,
    equipamento     VARCHAR(255) NOT NULL,
    detalhes        TEXT         NOT NULL,
    motivo          VARCHAR(255),
    status          TEXT CHECK(status IN ('PENDENTE','EM_ANDAMENTO','CANCELADO','CONCLUIDO')) NOT NULL,
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    deleted_at      TIMESTAMP,
    ativo           BOOLEAN NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS ticket_observadores (
    ticket_id INTEGER NOT NULL,
    email     VARCHAR(255) NOT NULL,
    FOREIGN KEY (ticket_id) REFERENCES tickets(id)
);
