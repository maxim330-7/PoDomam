CREATE TABLE messages (
    message_id BIGSERIAL PRIMARY KEY,
    dialog_id BIGINT NOT NULL REFERENCES dialogs(dialog_id) ON DELETE CASCADE,
    sender_id BIGINT NOT NULL REFERENCES users(user_id),
    encrypted_text TEXT NOT NULL,
    is_read bool NOT NULL DEFAULT false,
    sent_at timestamp NOT NULL DEFAULT now()
);