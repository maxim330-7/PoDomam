CREATE TABLE users (
    user_id BIGSERIAL PRIMARY KEY NOT NULL,
    first_name character varying(100),
    last_name character varying(100) NOT NULL,
    middle_name character varying(100),
    login character varying(50) NOT NULL UNIQUE,
    email character varying(100) NOT NULL UNIQUE,
    password_hash character varying(255) NOT NULL,
    date_of_birth date,
    phone_number VARCHAR(20),
    avatar_url VARCHAR(255),
    created_at timestamp NOT NULL DEFAULT now(),
    role_id BIGINT NOT NULL REFERENCES role_type(role_id) DEFAULT 1,
    is_blocked bool NOT NULL DEFAULT false,
    deleted_at timestamp
);