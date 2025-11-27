create table if not exists ticketmanager.saved_views (
  id bigserial primary key,
  user_id bigint not null references users(id) on delete cascade,
  name varchar(255) not null,
  query varchar(1000) not null,
  created_at timestamp not null default now()
);
create index if not exists idx_saved_views_user on ticketmanager.saved_views(user_id);
