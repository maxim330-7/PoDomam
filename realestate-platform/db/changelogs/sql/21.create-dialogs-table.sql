CREATE TABLE dialogs (
    dialog_id BIGSERIAL PRIMARY KEY,
    listing_id BIGINT REFERENCES listings(listing_id) ON DELETE SET NULL,
    buyer_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    assigned_admin_id BIGINT REFERENCES users(user_id) ON DELETE SET NULL,
    created_at timestamp NOT NULL DEFAULT now(),
    UNIQUE (listing_id, buyer_id)
);