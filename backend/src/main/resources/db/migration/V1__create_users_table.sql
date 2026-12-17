create table users(
    id UUID primary key ,
    email varchar(255) unique not null,
    password_hash varchar(255) not null,
    first_name varchar(100) not null,
    last_name varchar(100) not null,
    role varchar(20) not null,
    enabled boolean not null default true,
    created_at timestamptz not null default current_timestamp,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    constraint check_user_role check ( role in ('CUSTOMER' , 'COURIER' , 'ADMIN') )
);