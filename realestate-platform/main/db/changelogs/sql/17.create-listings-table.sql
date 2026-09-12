CREATE TABLE listings (
    listing_id BIGSERIAL PRIMARY KEY NOT NULL,
    seller_id BIGINT NOT NULL REFERENCES users(user_id),     			--продавец
    building_id BIGINT NOT NULL REFERENCES buildings (building_id),		--дом
    title character varying(200),                   					--заголовок объявления
    description text,             										--описание объявления
    price NUMERIC(12,2),                            					--цена
    is_primary_market bool NOT NULL DEFAULT false,  					-- true = первичка, false = вторичка
    is_rent bool NOT NULL DEFAULT false,            					-- true = аренда, false = продажа
    total_area NUMERIC(6,2),                        
    living_area NUMERIC(6,2),
    kitchen_area NUMERIC(6,2),
    address_details VARCHAR(128),          								--уточнение адреса (номер кв, комнаты)
    renovation renovation_type NOT NULL,            					--тип ремонта
    property_type_id BIGINT NOT NULL REFERENCES property_type(property_type_id), --тип объекта
    floor integer,                                  					--этаж
    number_of_rooms integer,                        					--кол-во комнат
    status_id BIGINT NOT NULL REFERENCES listing_status_type(status_id) DEFAULT 1,
    created_at timestamp NOT NULL DEFAULT now(),
    deleted_at timestamp,
    deleted_by BIGINT REFERENCES users(user_id) ON DELETE SET null,
    
    CHECK (price IS NULL OR price >= 0),
	CHECK (total_area IS NULL OR total_area > 0),
	CHECK (living_area IS NULL OR living_area > 0),
	CHECK (kitchen_area IS NULL OR kitchen_area > 0),
	CHECK (floor IS NULL OR floor > 0),
	CHECK (number_of_rooms IS NULL OR number_of_rooms >= 0)
);