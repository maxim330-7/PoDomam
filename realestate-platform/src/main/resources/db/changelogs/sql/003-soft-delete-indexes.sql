CREATE INDEX idx_users_deleted_at ON users(deleted_at) WHERE deleted_at IS NOT NULL;
CREATE INDEX idx_listings_deleted_at ON listings(deleted_at) WHERE deleted_at IS NOT NULL;