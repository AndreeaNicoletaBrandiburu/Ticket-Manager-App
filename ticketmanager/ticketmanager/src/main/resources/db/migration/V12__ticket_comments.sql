create table if not exists ticketmanager.ticket_comments (
    id bigserial primary key,
    ticket_id bigint not null references ticketmanager.tickets(id) on delete cascade,
    user_id bigint not null references ticketmanager.users(id) on delete cascade,
    message text not null,
    created_at timestamp not null default now()
);

create index if not exists idx_ticket_comments_ticket_id on ticketmanager.ticket_comments(ticket_id);
create index if not exists idx_ticket_comments_user_id on ticketmanager.ticket_comments(user_id);
create index if not exists idx_ticket_comments_created_at on ticketmanager.ticket_comments(created_at);
