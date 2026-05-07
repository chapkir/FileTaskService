create table tasks (
    id uuid primary key,

    type varchar(100) not null,
    file_path varchar(1000),
    metadata varchar(2000),

    status varchar(50) not null,

    result varchar(2000),
    error varchar(2000),

    priority int not null default 0,

    created_at timestamp not null,
    updated_at timestamp not null,
    started_at timestamp,
    finished_at timestamp
);

create table task_events (
    id bigint generated always as identity primary key,

    task_id uuid not null,
    old_status varchar(50),
    new_status varchar(50) not null,
    message varchar(1000),

    created_at timestamp not null
);

create index idx_tasks_status on tasks(status);
create index idx_tasks_type on tasks(type);
create index idx_tasks_created_at on tasks(created_at);
create index idx_tasks_priority on tasks(priority);
create index idx_task_events_task_id on task_events(task_id);