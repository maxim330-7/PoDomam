--liquibase formatted sql
--changeset maxim:001-insert-admin-and-moderator
INSERT INTO users (first_name, last_name, login, email, password_hash, role_id, is_blocked)
VALUES
    ('Admin', 'Adminov', 'admin', 'admin@example.com', '$2a$10$omCc6ManHxAwBEZxdPJiZuMNidm5w52d4hgXF6yHOMqbhg42hz3de', 3, false),
    ('Moder', 'Moderov', 'moderator', 'moderator@example.com', '$2a$10$omCc6ManHxAwBEZxdPJiZuMNidm5w52d4hgXF6yHOMqbhg42hz3de', 2, false)
ON CONFLICT (email) DO NOTHING;
--rollback DELETE FROM users WHERE email IN ('admin@example.com', 'moderator@example.com');