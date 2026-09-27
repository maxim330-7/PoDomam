CREATE TABLE business_profiles (
    user_id BIGINT PRIMARY KEY REFERENCES users(user_id) ON DELETE CASCADE,
    company_name VARCHAR(150) NOT NULL,        		--название агенства или компании застройщика
    avatar_company_url VARCHAR(255),  				--изображение или логотип предприятия
    inn VARCHAR(12) NOT NULL,                       --ИНН
    is_verified bool NOT NULL DEFAULT false,  		--варифицирован?
    verified_at timestamp,                    		--дата варификации
    verified_by BIGINT REFERENCES users(user_id) ON DELETE SET NULL   --кем варифицирован (id администратора)
);
