create table if not exists attachments (
  id bigserial primary key,
  ticket_id bigint not null references tickets(id) on delete cascade,
  filename varchar(255) not null,
  content_type varchar(100),
  size bigint,
  storage_path varchar(500) not null,
  uploaded_by bigint references users(id),
  uploaded_at timestamp not null default now()
);
create index if not exists idx_attachments_ticket on attachments(ticket_id);
