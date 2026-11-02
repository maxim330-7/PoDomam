--liquibase formatted sql

-- =========================================================================
-- 001-init.sql
-- Схема БД realestate-platform: таблицы, enum-типы, seed-данные.
-- Автор: Maxim Shepelev
-- =========================================================================


-- =========================================================================
-- 1. role_type (справочник ролей)
-- =========================================================================
--changeset maxim:001-create-role_type
CREATE TABLE role_type (
       role_id BIGINT PRIMARY KEY,
       code    VARCHAR(30)  NOT NULL UNIQUE,
       label   VARCHAR(100) NOT NULL
);
--rollback DROP TABLE role_type;


--changeset maxim:002-insert-role_type
INSERT INTO role_type (role_id, code, label) VALUES
         (1, 'USER',      'Пользователь'),
         (2, 'MODERATOR', 'Модератор'),
         (3, 'ADMIN',     'Администратор');
--rollback DELETE FROM role_type WHERE role_id IN (1, 2, 3);


-- =========================================================================
-- 2. users
-- =========================================================================
--changeset maxim:003-create-users
CREATE TABLE users (
       user_id       uuid PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
       first_name    VARCHAR(100),
       last_name     VARCHAR(100) NOT NULL,
       middle_name   VARCHAR(100),
       login         VARCHAR(50)  NOT NULL UNIQUE,
       email         VARCHAR(100) NOT NULL UNIQUE,
       password_hash VARCHAR(255) NOT NULL,
       date_of_birth DATE,
       phone_number  VARCHAR(20),
       avatar_url    VARCHAR(255),
       created_at    TIMESTAMP NOT NULL DEFAULT now(),
       role_id       BIGINT    NOT NULL DEFAULT 1 REFERENCES role_type(role_id),
       is_blocked    BOOL      NOT NULL DEFAULT false,
       deleted_at    TIMESTAMP
);
--rollback DROP TABLE users;


-- =========================================================================
-- 3. user_event_type (справочник событий модерации)
-- =========================================================================
--changeset maxim:004-create-user_event_type
CREATE TABLE user_event_type (
     event_type_id BIGINT PRIMARY KEY,
     code          VARCHAR(30)  NOT NULL UNIQUE,
     label         VARCHAR(100) NOT NULL
);
--rollback DROP TABLE user_event_type;


--changeset maxim:005-insert-user_event_type
INSERT INTO user_event_type (event_type_id, code, label) VALUES
     (1, 'BLOCKED',   'Заблокирован'),
     (2, 'UNBLOCKED', 'Разблокирован'),
     (3, 'DELETED',   'Удалён'),
     (4, 'RESTORED',  'Восстановлен');
--rollback DELETE FROM user_event_type WHERE event_type_id IN (1, 2, 3, 4);


-- =========================================================================
-- 4. user_moderation_log
-- =========================================================================
--changeset maxim:006-create-user_moderation_log
CREATE TABLE user_moderation_log (
     log_id        uuid PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
     target_user   BIGINT REFERENCES users(user_id) ON DELETE SET NULL,
     performed_by  BIGINT REFERENCES users(user_id) ON DELETE SET NULL,
     event_type_id BIGINT NOT NULL REFERENCES user_event_type(event_type_id),
     event_at      TIMESTAMP NOT NULL DEFAULT now(),
     description   TEXT
);
--rollback DROP TABLE user_moderation_log;


-- =========================================================================
-- 5. business_profiles
-- =========================================================================
--changeset maxim:007-create-business_profiles
CREATE TABLE business_profiles (
   user_id             BIGINT PRIMARY KEY REFERENCES users(user_id) ON DELETE CASCADE,
   company_name        VARCHAR(150) NOT NULL,
   avatar_company_url  VARCHAR(255),
   inn                 VARCHAR(12)  NOT NULL,
   is_verified         BOOL         NOT NULL DEFAULT false,
   verified_at         TIMESTAMP,
   verified_by_user_id BIGINT REFERENCES users(user_id) ON DELETE SET NULL
);
--rollback DROP TABLE business_profiles;


-- =========================================================================
-- 6. enum: wall_material_type
-- =========================================================================
--changeset maxim:008-create-wall_material_type-enum
CREATE TYPE wall_material_type AS ENUM (
    'BRICK',
    'PANEL',
    'BLOCK',
    'MONOLITHIC',
    'MONOLITHIC_BRICK',
    'WOOD',
    'OTHER'
    );
--rollback DROP TYPE wall_material_type;


-- =========================================================================
-- 7. enum: elevator_type
-- =========================================================================
--changeset maxim:009-create-elevator_type-enum
CREATE TYPE elevator_type AS ENUM (
    'NONE',
    'PASSENGER',
    'CARGO',
    'BOTH'
    );
--rollback DROP TYPE elevator_type;


-- =========================================================================
-- 8. enum: parking_type
-- =========================================================================
--changeset maxim:010-create-parking_type-enum
CREATE TYPE parking_type AS ENUM (
    'NONE',
    'GROUND',
    'MULTILEVEL',
    'UNDERGROUND'
    );
--rollback DROP TYPE parking_type;


-- =========================================================================
-- 9. buildings
-- =========================================================================
--changeset maxim:011-create-buildings
CREATE TABLE buildings (
   building_id   uuid PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
   wall_material wall_material_type NOT NULL,
   floors_total  INTEGER NOT NULL,
   year_built    INTEGER,
   country       VARCHAR(128) NOT NULL,
   region        VARCHAR(128) NOT NULL,
   locality      VARCHAR(128) NOT NULL,
   street        VARCHAR(128) NOT NULL,
   house_number  VARCHAR(16)  NOT NULL,
   elevator      elevator_type NOT NULL DEFAULT 'NONE',
   parking       parking_type  NOT NULL DEFAULT 'NONE',
   created_at    TIMESTAMP NOT NULL DEFAULT now(),

   CHECK (floors_total > 0)
);
--rollback DROP TABLE buildings;


-- =========================================================================
-- 10. enum: renovation_type
-- =========================================================================
--changeset maxim:012-create-renovation_type-enum
CREATE TYPE renovation_type AS ENUM (
    'COSMETIC',
    'DESIGNER',
    'EURO',
    'NONE'
    );
--rollback DROP TYPE renovation_type;


-- =========================================================================
-- 11. listing_status_type (справочник)
-- =========================================================================
--changeset maxim:013-create-listing_status_type
CREATE TABLE listing_status_type (
     status_id BIGINT PRIMARY KEY,
     code      VARCHAR(30)  NOT NULL UNIQUE,
     label     VARCHAR(100) NOT NULL,
     is_active BOOL NOT NULL DEFAULT true
);
--rollback DROP TABLE listing_status_type;


--changeset maxim:014-insert-listing_status_type
INSERT INTO listing_status_type (status_id, code, label) VALUES
     (1, 'DRAFT',      'Черновик'),
     (2, 'MODERATION', 'Модерация'),
     (3, 'ACTIVE',     'Активно'),
     (4, 'HIDDEN',     'Скрыто'),
     (5, 'BLOCKED',    'Заблокировано');
--rollback DELETE FROM listing_status_type WHERE status_id IN (1, 2, 3, 4, 5);


-- =========================================================================
-- 12. property_type (справочник)
-- =========================================================================
--changeset maxim:015-create-property_type
CREATE TABLE property_type (
   property_type_id BIGINT PRIMARY KEY,
   code             VARCHAR(30)  NOT NULL UNIQUE,
   label            VARCHAR(100) NOT NULL,
   is_active        BOOL NOT NULL DEFAULT true
);
--rollback DROP TABLE property_type;


--changeset maxim:016-insert-property_type
INSERT INTO property_type (property_type_id, code, label) VALUES
  (1, 'APARTMENT', 'Квартира'),
  (2, 'ROOM',      'Комната'),
  (3, 'HOUSE',     'Дом'),
  (4, 'TOWNHOUSE', 'Таунхаус');
--rollback DELETE FROM property_type WHERE property_type_id IN (1, 2, 3, 4);


-- =========================================================================
-- 13. listings
-- =========================================================================
--changeset maxim:017-create-listings
CREATE TABLE listings (
  listing_id        uuid PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
  seller_id         BIGINT NOT NULL REFERENCES users(user_id),
  building_id       BIGINT NOT NULL REFERENCES buildings(building_id),
  title             VARCHAR(200),
  description       TEXT,
  price             NUMERIC(12, 2),
  is_primary_market BOOL NOT NULL DEFAULT false,
  is_rent           BOOL NOT NULL DEFAULT false,
  total_area        NUMERIC(6, 2),
  living_area       NUMERIC(6, 2),
  kitchen_area      NUMERIC(6, 2),
  address_details   VARCHAR(128),
  renovation        renovation_type NOT NULL,
  property_type_id  BIGINT NOT NULL REFERENCES property_type(property_type_id),
  floor             INTEGER,
  number_of_rooms   INTEGER,
  status_id         BIGINT NOT NULL DEFAULT 1 REFERENCES listing_status_type(status_id),
  created_at        TIMESTAMP NOT NULL DEFAULT now(),
  deleted_at        TIMESTAMP,
  deleted_by        BIGINT REFERENCES users(user_id) ON DELETE SET NULL,

  CHECK (price IS NULL OR price >= 0),
  CHECK (total_area IS NULL OR total_area > 0),
  CHECK (living_area IS NULL OR living_area > 0),
  CHECK (kitchen_area IS NULL OR kitchen_area > 0),
  CHECK (floor IS NULL OR floor > 0),
  CHECK (number_of_rooms IS NULL OR number_of_rooms >= 0)
);
--rollback DROP TABLE listings;


-- =========================================================================
-- 14. listing_status_history
-- =========================================================================
--changeset maxim:018-create-listing_status_history
CREATE TABLE listing_status_history (
    log_id        uuid PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    updated_by    BIGINT REFERENCES users(user_id) ON DELETE SET NULL,
    listing_id    BIGINT REFERENCES listings(listing_id) ON DELETE SET NULL,
    old_status_id BIGINT NOT NULL REFERENCES listing_status_type(status_id),
    new_status_id BIGINT NOT NULL REFERENCES listing_status_type(status_id),
    updated_at    TIMESTAMP NOT NULL DEFAULT now(),
    description   TEXT
);
--rollback DROP TABLE listing_status_history;


-- =========================================================================
-- 15. listing_images
-- =========================================================================
--changeset maxim:019-create-listing_images
CREATE TABLE listing_images (
    image_id   uuid PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    listing_id BIGINT NOT NULL REFERENCES listings(listing_id) ON DELETE CASCADE,
    image_url  VARCHAR(255) NOT NULL,
    sort_order INTEGER NOT NULL,
    UNIQUE (listing_id, sort_order)
);
--rollback DROP TABLE listing_images;


-- =========================================================================
-- 16. listing_stats
-- =========================================================================
--changeset maxim:020-create-listing_stats
CREATE TABLE listing_stats (
    listing_id  BIGINT PRIMARY KEY REFERENCES listings(listing_id) ON DELETE CASCADE,
    impressions BIGINT NOT NULL DEFAULT 0,
    views       BIGINT NOT NULL DEFAULT 0,
    updated_at  TIMESTAMP NOT NULL DEFAULT now()
);
--rollback DROP TABLE listing_stats;


-- =========================================================================
-- 17. dialogs
-- =========================================================================
--changeset maxim:021-create-dialogs
CREATE TABLE dialogs (
    dialog_id         uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id        BIGINT REFERENCES listings(listing_id) ON DELETE CASCADE,
    buyer_id          BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    assigned_admin_id BIGINT REFERENCES users(user_id) ON DELETE SET NULL,
    created_at        TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (listing_id, buyer_id)
);
--rollback DROP TABLE dialogs;


--changeset maxim:022-create-uq_support_dialog_per_user
CREATE UNIQUE INDEX uq_support_dialog_per_user ON dialogs(buyer_id) WHERE listing_id IS NULL;
--rollback DROP INDEX uq_support_dialog_per_user;


-- =========================================================================
-- 18. messages
-- =========================================================================
--changeset maxim:023-create-messages
CREATE TABLE messages (
    message_id     uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    dialog_id      BIGINT NOT NULL REFERENCES dialogs(dialog_id) ON DELETE CASCADE,
    sender_id      BIGINT NOT NULL REFERENCES users(user_id),
    encrypted_text TEXT NOT NULL,
    is_read        BOOL NOT NULL DEFAULT false,
    sent_at        TIMESTAMP NOT NULL DEFAULT now()
);
--rollback DROP TABLE messages;


-- =========================================================================
-- 19. favorites
-- =========================================================================
--changeset maxim:024-create-favorites
CREATE TABLE favorites (
    listing_id BIGINT NOT NULL REFERENCES listings(listing_id) ON DELETE CASCADE,
    user_id    BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (listing_id, user_id)
);
--rollback DROP TABLE favorites;


-- =========================================================================
-- 20. blocking_users
-- =========================================================================
--changeset maxim:025-create-blocking_users
CREATE TABLE blocking_users (
    blocked_by_user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    blocked_user_id    BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    blocking_at        TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (blocked_by_user_id, blocked_user_id),

    CONSTRAINT check_not_self_block CHECK (blocked_by_user_id != blocked_user_id)
);
--rollback DROP TABLE blocking_users;