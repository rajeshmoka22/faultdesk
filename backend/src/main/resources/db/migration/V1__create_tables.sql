create table users
(
    id         varchar(50) primary key,
    name       varchar(100) not null,
    role       varchar(10)  not null,
    created_at timestamptz  not null default now(),
    constraint chk_users_role check (role in ('ENGINEER', 'REPORTER'))
);

create table stations
(
    id         UUID primary key     default gen_random_uuid(),
    name       varchar(50) not null,
    code       varchar(16) not null unique,
    line_code  varchar(50) not null,
    line_name  varchar(50) not null,
    created_at timestamptz not null default now()
);

create table assets
(
    id          varchar(50) primary key,
    station_id  UUID         not null references stations (id),
    asset_type  varchar(50)  not null,
    description varchar(200) not null,
    created_at  timestamptz  not null default now()
);

create sequence fault_code_seq start with 2013 increment by 1;

create table faults
(
    id          bigint generated always as identity primary key,
    code        text        not null unique default ('F-' || nextval('fault_code_seq')::text),
    severity    varchar(20) not null,
    status      varchar(20) not null        default 'OPEN',
    description text        not null check (length(description) <= 50000),
    asset_id    varchar(50) not null references assets (id),
    reporter_id varchar(50) not null references users (id),
    assignee_id varchar(50) references users (id),
    version     int         not null        default 0,
    created_at  timestamptz not null        default now(),
    updated_at  timestamptz not null        default now(),
    constraint chk_faults_status check (status in ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
    constraint chk_faults_severity check (severity in ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    constraint chk_faults_version_non_negative check (version >= 0)
);

create table fault_history
(
    id          bigint generated always as identity primary key,
    fault_id    bigint      not null references faults (id),
    from_status varchar(20) null,
    to_status   varchar(20) not null,
    changed_by  varchar(50) not null references users (id),
    note        text null check (length(note) <= 50000),
    created_at  timestamptz not null default now(),
    constraint chk_fault_history_from_status check (
        from_status is null or from_status in ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')
        ),
    constraint chk_fault_history_to_status check (
        to_status in ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')
        )
);

-- trigger to support append only behavior on fault_history table.
create
or replace function prevent_fault_history_mutation()
returns trigger as $$
begin
    raise
exception 'fault_history is append-only; % is not permitted', TG_OP;
end;
$$
language plpgsql;

create trigger trg_fault_history_append_only
    before update or
delete
or truncate on fault_history
for each statement
execute function prevent_fault_history_mutation();