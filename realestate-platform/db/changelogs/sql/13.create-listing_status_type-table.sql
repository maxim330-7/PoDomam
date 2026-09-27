CREATE TABLE listing_status_type (
	status_id BIGINT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,   
    label VARCHAR(100) NOT NULL,                     
    is_active bool NOT NULL DEFAULT true 
);