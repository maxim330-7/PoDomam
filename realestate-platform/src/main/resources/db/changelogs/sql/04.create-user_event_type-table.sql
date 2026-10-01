CREATE TABLE user_event_type (
    event_type_id BIGINT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    label VARCHAR(100) NOT NULL
);