create table if not exists products (
                                        id bigserial primary key,
                                        name varchar(255),
    gtin varchar(14) not null unique,
    units_per_box integer not null,
    boxes_per_pallet integer not null,
    expiry_days integer
    );

create table if not exists production_orders (
                                                 id bigserial primary key,
                                                 order_number varchar(255) not null unique,
    created_at timestamptz not null
    );

create table if not exists production_order_items (
                                                      id bigserial primary key,
                                                      production_order_id bigint not null references production_orders(id),
    product_id bigint not null references products(id),
    quantity_units bigint not null,
    unique (production_order_id, product_id)
    );

create table if not exists tasks (
                                     id bigserial primary key,
                                     task_code varchar(255) not null unique,
    production_order_id bigint not null references production_orders(id),
    product_id bigint not null references products(id),
    quantity_mode varchar(20) not null,
    planned_quantity bigint not null,
    reserved_units bigint not null,
    produced_units bigint not null,
    produced_boxes bigint not null,
    status varchar(20) not null,
    created_at timestamptz not null,
    started_at timestamptz,
    completed_at timestamptz
    );

create table if not exists operators (
                                         id bigserial primary key,
                                         username varchar(255) not null unique,
    full_name varchar(255),
    active boolean not null
    );

create table if not exists stations (
                                        id bigserial primary key,
                                        name varchar(255) not null unique,
    type varchar(20) not null,
    active boolean not null
    );

create table if not exists open_boxes (
                                          id bigserial primary key,
                                          task_id bigint not null references tasks(id),
    operator_id bigint not null references operators(id),
    station_id bigint not null references stations(id),
    good_units integer not null,
    status varchar(20) not null,
    created_at timestamptz not null,
    closed_at timestamptz
    );

create table if not exists pallets (
                                       id bigserial primary key,
                                       sscc varchar(18) not null unique,
    task_id bigint not null references tasks(id),
    box_count integer not null,
    closed_at timestamptz not null
    );

create table if not exists boxes (
                                     id bigserial primary key,
                                     box_code varchar(400) not null unique,
    gtin varchar(14) not null,
    task_id bigint not null references tasks(id),
    operator_id bigint not null references operators(id),
    station_id bigint not null references stations(id),
    pallet_id bigint references pallets(id),
    unit_count integer not null,
    closed_at timestamptz not null
    );

create table if not exists unit_assignments (
                                                id bigserial primary key,
                                                unit_code varchar(400) not null unique,
    gtin varchar(14) not null,
    task_id bigint not null references tasks(id),
    operator_id bigint not null references operators(id),
    station_id bigint not null references stations(id),
    open_box_id bigint not null references open_boxes(id),
    box_id bigint references boxes(id),
    scanned_at timestamptz not null
    );

create table if not exists asl_outbox (
                                          id bigserial primary key,
                                          task_id bigint not null references tasks(id),
    report_type varchar(30) not null,
    status varchar(30) not null,
    payload_json text not null,
    retry_count integer not null,
    max_retries integer not null,
    next_retry_at timestamptz not null,
    last_error varchar(2000),
    created_at timestamptz not null,
    sent_at timestamptz,
    unique (task_id, report_type)
    );

create table if not exists alert_events (
                                            id bigserial primary key,
                                            level varchar(20) not null,
    code varchar(255) not null,
    message varchar(2000) not null,
    source varchar(255) not null,
    acknowledged boolean not null,
    created_at timestamptz not null,
    acknowledged_at timestamptz
    );

create table if not exists operator_sessions (
                                                 id bigserial primary key,
                                                 operator_id bigint not null references operators(id),
    station_id bigint not null references stations(id),
    status varchar(20) not null,
    started_at timestamptz not null,
    paused_at timestamptz,
    resumed_at timestamptz,
    ended_at timestamptz
    );

create unique index if not exists ux_tasks_single_active
    on tasks ((status)) where status = 'ACTIVE';

create unique index if not exists ux_open_box_one_open
    on open_boxes(task_id, operator_id, station_id) where status = 'OPEN';

create unique index if not exists ux_operator_session_station_active
    on operator_sessions(station_id) where status = 'ACTIVE';

create unique index if not exists ux_operator_session_operator_active
    on operator_sessions(operator_id) where status = 'ACTIVE';