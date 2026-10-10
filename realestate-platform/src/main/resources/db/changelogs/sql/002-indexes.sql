--liquibase formatted sql

-- =========================================================================
-- 002-indexes.sql
-- Индексы проекта realestate-platform.
-- Автор: Maxim Shepelev
-- =========================================================================


-- -------------------------------------------------------------------------
-- business_profiles
-- -------------------------------------------------------------------------
--changeset maxim:101-create-idx_business_profiles_verified_by
CREATE INDEX idx_business_profiles_verified_by ON business_profiles(verified_by_user_id);
--rollback DROP INDEX idx_business_profiles_verified_by;


-- -------------------------------------------------------------------------
-- listings
-- -------------------------------------------------------------------------
--changeset maxim:102-create-idx_listings_seller_id
CREATE INDEX idx_listings_seller_id ON listings(seller_id);
--rollback DROP INDEX idx_listings_seller_id;

--changeset maxim:103-create-idx_listings_building_id
CREATE INDEX idx_listings_building_id ON listings(building_id);
--rollback DROP INDEX idx_listings_building_id;

--changeset maxim:104-create-idx_listings_property_type_id
CREATE INDEX idx_listings_property_type_id ON listings(property_type_id);
--rollback DROP INDEX idx_listings_property_type_id;

--changeset maxim:105-create-idx_listings_status_id
CREATE INDEX idx_listings_status_id ON listings(status_id);
--rollback DROP INDEX idx_listings_status_id;


-- -------------------------------------------------------------------------
-- listing_status_history
-- -------------------------------------------------------------------------
--changeset maxim:106-create-idx_listing_status_history_listing_id
CREATE INDEX idx_listing_status_history_listing_id ON listing_status_history(listing_id);
--rollback DROP INDEX idx_listing_status_history_listing_id;

--changeset maxim:107-create-idx_listing_status_history_updated_by
CREATE INDEX idx_listing_status_history_updated_by ON listing_status_history(updated_by);
--rollback DROP INDEX idx_listing_status_history_updated_by;

--changeset maxim:108-create-idx_listing_status_history_updated_at
CREATE INDEX idx_listing_status_history_updated_at ON listing_status_history(updated_at);
--rollback DROP INDEX idx_listing_status_history_updated_at;


-- -------------------------------------------------------------------------
-- user_moderation_log
-- -------------------------------------------------------------------------
--changeset maxim:109-create-idx_user_moderation_log_target_user
CREATE INDEX idx_user_moderation_log_target_user ON user_moderation_log(target_user);
--rollback DROP INDEX idx_user_moderation_log_target_user;

--changeset maxim:110-create-idx_user_moderation_log_performed_by
CREATE INDEX idx_user_moderation_log_performed_by ON user_moderation_log(performed_by);
--rollback DROP INDEX idx_user_moderation_log_performed_by;

--changeset maxim:111-create-idx_user_moderation_log_event_type
CREATE INDEX idx_user_moderation_log_event_type ON user_moderation_log(event_type_id);
--rollback DROP INDEX idx_user_moderation_log_event_type;


-- -------------------------------------------------------------------------
-- listing_images
-- -------------------------------------------------------------------------
--changeset maxim:112-create-idx_listing_images_listing_id
CREATE INDEX idx_listing_images_listing_id ON listing_images(listing_id);
--rollback DROP INDEX idx_listing_images_listing_id;


-- -------------------------------------------------------------------------
-- dialogs
-- -------------------------------------------------------------------------
--changeset maxim:113-create-idx_dialogs_listing_id
CREATE INDEX idx_dialogs_listing_id ON dialogs(listing_id);
--rollback DROP INDEX idx_dialogs_listing_id;

--changeset maxim:114-create-idx_dialogs_buyer_id
CREATE INDEX idx_dialogs_buyer_id ON dialogs(buyer_id);
--rollback DROP INDEX idx_dialogs_buyer_id;

--changeset maxim:115-create-idx_dialogs_assigned_admin
CREATE INDEX idx_dialogs_assigned_admin ON dialogs(assigned_admin_id);
--rollback DROP INDEX idx_dialogs_assigned_admin;


-- -------------------------------------------------------------------------
-- messages
-- -------------------------------------------------------------------------
--changeset maxim:116-create-idx_messages_dialog_id
CREATE INDEX idx_messages_dialog_id ON messages(dialog_id);
--rollback DROP INDEX idx_messages_dialog_id;

--changeset maxim:117-create-idx_messages_sender_id
CREATE INDEX idx_messages_sender_id ON messages(sender_id);
--rollback DROP INDEX idx_messages_sender_id;

--changeset maxim:118-create-idx_messages_dialog_sent_at
CREATE INDEX idx_messages_dialog_sent_at ON messages(dialog_id, sent_at);
--rollback DROP INDEX idx_messages_dialog_sent_at;


-- -------------------------------------------------------------------------
-- favorites
-- -------------------------------------------------------------------------
--changeset maxim:119-create-idx_favorites_user_id
CREATE INDEX idx_favorites_user_id ON favorites(user_id);
--rollback DROP INDEX idx_favorites_user_id;


-- -------------------------------------------------------------------------
-- blocking_users
-- -------------------------------------------------------------------------
--changeset maxim:120-create-idx_blocking_users_blocked_user_id
CREATE INDEX idx_blocking_users_blocked_user_id ON blocking_users(blocked_user_id);
--rollback DROP INDEX idx_blocking_users_blocked_user_id;

-- -------------------------------------------------------------------------
-- buildings
-- -------------------------------------------------------------------------
--changeset maxim:121-create-idx_buildings_locality
CREATE INDEX idx_buildings_locality ON buildings(locality);
--rollback DROP INDEX idx_buildings_locality;

--changeset maxim:122-create-idx_buildings_street
CREATE INDEX idx_buildings_street ON buildings(street);
--rollback DROP INDEX idx_buildings_street;