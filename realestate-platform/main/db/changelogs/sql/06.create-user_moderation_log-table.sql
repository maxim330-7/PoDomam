CREATE TABLE user_moderation_log (
	log_id BIGSERIAL PRIMARY KEY NOT NULL,
	target_user BIGINT REFERENCES users (user_id) ON DELETE SET NULL,
	performed_by BIGINT REFERENCES users (user_id) ON DELETE SET NULL,  
	event_type_id BIGINT NOT NULL REFERENCES user_event_type(event_type_id),
	event_at TIMESTAMP NOT NULL DEFAULT now(),
	description text
);