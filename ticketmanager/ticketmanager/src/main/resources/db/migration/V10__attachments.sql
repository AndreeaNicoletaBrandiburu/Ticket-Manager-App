-- V10__attachments.sql (idempotent)

CREATE TABLE IF NOT EXISTS ticketmanager.attachments (
  id            BIGSERIAL PRIMARY KEY,
  ticket_id     BIGINT       NOT NULL REFERENCES ticketmanager.tickets(id) ON DELETE CASCADE,
  filename      VARCHAR(255) NOT NULL,
  content_type  VARCHAR(100),
  size          BIGINT,
  storage_path  VARCHAR(500) NOT NULL,
  uploaded_by   BIGINT REFERENCES ticketmanager.users(id),
  uploaded_at   TIMESTAMP NOT NULL DEFAULT now()
);

-- Indexuri (creează-le doar dacă nu există)
CREATE INDEX IF NOT EXISTS attachments_ticket_id_idx ON ticketmanager.attachments(ticket_id);
