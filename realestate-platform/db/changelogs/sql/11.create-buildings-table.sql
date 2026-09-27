CREATE TABLE buildings (
	building_id BIGSERIAL PRIMARY KEY NOT NULL,
	wall_material wall_material_type NOT NULL,
    floors_total integer NOT NULL,              -- этажность дома
    year_built integer,                			-- год постройки
    country character varying(128) NOT NULL,
    region character varying(128) NOT NULL,
    locality character varying(128) NOT NULL,
    street character varying(128) NOT NULL,
    house_number character varying(16) NOT NULL,
    elevator elevator_type NOT NULL DEFAULT 'NONE',
    parking parking_type NOT NULL DEFAULT 'NONE',
    created_at timestamp NOT NULL DEFAULT now(),
    
    CHECK (floors_total > 0)
);