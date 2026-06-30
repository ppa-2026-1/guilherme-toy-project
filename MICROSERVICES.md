# T4 — Microsserviços

Três serviços, cada um com seu próprio Gradle:

| Serviço          | Porta | Banco             | Responsabilidade                                  |
|------------------|-------|-------------------|---------------------------------------------------|
| user-api         | 8080  | db.sqlite         | Usuários. Ao criar user → chama ticket-api.       |
| ticket-api       | 8081  | db-tickets.sqlite | Tickets. Ao criar ticket → chama ms-notification. |
| ms-notification  | 8082  | (nenhum)          | Loga/envia notificações.                          |

## Subir tudo

```bash
# em três terminais
cd ms-notification && ./gradlew bootRun     # primeiro, é dependência
cd ticket-api      && ./gradlew bootRun
cd user-api        && ./gradlew bootRun
```

## Fluxo end-to-end

`POST /api/v1/users` no user-api → `UserService.registerNewUser` →
`TicketClient` → `POST /api/v1/tickets` no ticket-api →
`TicketService.registerNewTicket` → `NotificationClient` →
`POST /api/v1/notifications` no ms-notification (log).

Veja `user-api/requests.http` para a sequência.
