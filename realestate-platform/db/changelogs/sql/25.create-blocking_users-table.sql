CREATE TABLE blocking_users (
	--данная блокировка не связана с блокировкой админом (ограничивает только доступ к чату между пользователями)
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,        --кто
    user_block_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,  --кого
    blocking_at TIMESTAMP NOT NULL DEFAULT now(),             					--когда заблокировал
    PRIMARY KEY (user_id, user_block_id),
    
    CONSTRAINT check_not_self_block CHECK (user_id != user_block_id) 			--сам себя не заблокирует
);