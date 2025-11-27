create table if not exists tickets (
  id bigserial primary key,
  title varchar(200) not null,
  description text not null,
  status varchar(20) not null,
  priority varchar(20) not null,
  created_by bigint not null references users(id),
  assigned_to bigint references users(id),
  created_at timestamp not null default now(),
  updated_at timestamp not null default now()
);

create index if not exists idx_tickets_status on tickets(status);
create index if not exists idx_tickets_assigned on tickets(assigned_to);
create index if not exists idx_tickets_created on tickets(created_at);

create table if not exists comments (
  id bigserial primary key,
  ticket_id bigint not null references tickets(id) on delete cascade,
  author_id bigint not null references users(id),
  body text not null,
  created_at timestamp not null default now()
);
