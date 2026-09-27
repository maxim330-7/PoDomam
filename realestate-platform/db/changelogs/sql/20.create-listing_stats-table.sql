CREATE TABLE listing_stats (
    listing_id BIGINT PRIMARY KEY REFERENCES listings(listing_id) ON DELETE CASCADE,
    impressions BIGINT NOT NULL DEFAULT 0,  	-- показы
    views BIGINT NOT NULL DEFAULT 0,        	-- просмотры
    updated_at timestamp NOT NULL DEFAULT now() 
);