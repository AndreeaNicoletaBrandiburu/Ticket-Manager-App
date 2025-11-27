-- V13__add_ticket_audit_log.sql

CREATE TABLE IF NOT EXISTS ticketmanager.ticket_audit_log (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT,
    action_type VARCHAR(50),
    performed_by VARCHAR(100),
    performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    message TEXT
);

-- Indexuri pentru performanță
CREATE INDEX IF NOT EXISTS audit_log_ticket_id_idx ON ticketmanager.ticket_audit_log(ticket_id);
CREATE INDEX IF NOT EXISTS audit_log_performed_at_idx ON ticketmanager.ticket_audit_log(performed_at);
CREATE INDEX IF NOT EXISTS audit_log_action_type_idx ON ticketmanager.ticket_audit_log(action_type);
