-- V9: SLA due date pentru tichete
ALTER TABLE tickets
  ADD COLUMN IF NOT EXISTS sla_due_at timestamp NULL;

CREATE INDEX IF NOT EXISTS idx_tickets_sla_due_at ON tickets(sla_due_at);
