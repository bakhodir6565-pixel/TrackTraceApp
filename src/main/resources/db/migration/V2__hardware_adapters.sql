create table if not exists hardware_devices (
                                                id bigserial primary key,
                                                name varchar(255) not null unique,
    device_type varchar(30) not null,
    driver_type varchar(50) not null,
    base_url varchar(1000),
    host varchar(255),
    port integer,
    username varchar(255),
    password varchar(255),
    token varchar(2000),
    settings_json text,
    active boolean not null
    );

create table if not exists station_hardware_bindings (
                                                         id bigserial primary key,
                                                         station_id bigint not null unique references stations(id),
    scanner_device_id bigint references hardware_devices(id),
    camera_device_id bigint references hardware_devices(id),
    printer_device_id bigint references hardware_devices(id)
    );