CREATE TABLE listing_status_history (
	log_id BIGSERIAL PRIMARY KEY NOT NULL,
	updated_by BIGINT REFERENCES users (user_id) ON DELETE SET NULL,
	listing_id BIGINT REFERENCES listings(listing_id) ON DELETE SET NULL,
	old_status_id BIGINT NOT NULL REFERENCES listing_status_type(status_id),
	new_status_id BIGINT NOT NULL REFERENCES listing_status_type(status_id),
	updated_at timestamp NOT NULL DEFAULT now(),
	description text --причина изменения статуса
);