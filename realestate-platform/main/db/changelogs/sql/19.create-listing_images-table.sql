CREATE TABLE listing_images (
	image_id BIGSERIAL PRIMARY KEY NOT NULL,
	listing_id BIGINT NOT NULL REFERENCES listings(listing_id) ON DELETE CASCADE,
	image_url VARCHAR(255) NOT NULL,
	sort_order integer NOT NULL,
	UNIQUE(listing_id, sort_order)
);