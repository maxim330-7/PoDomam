--liquibase formatted sql

-- =========================================================================
-- 003-seed-data.sql
-- Сид-данные: пользователи, дома, объявления, статистика и изображения.
-- Автор: Maxim Shepelev
-- =========================================================================


-- =========================================================================
-- 1. users
-- =========================================================================
--changeset maxim:301-insert-users
INSERT INTO users (
    first_name, last_name, middle_name,
    login, email, password_hash,
    date_of_birth, phone_number, avatar_url,
    created_at, role_id, is_blocked, deleted_at
) VALUES
      ('Сергей',  'Смирнов',  'Алексеевич',   'smirnov_smart',    'smirnov@smart-agency.ru',  'mock_hash_smirnov', '1988-05-17', '+79322155983', NULL, '2017-12-18 11:36:11', 1, false, NULL),
      ('Анна',    'Иванова',  'Сергеевна',    'anna_ivanova',     'anna.ivanova@mail.ru',     'hash_anna',         '1995-03-12', '+79151234501', NULL, '2024-01-15 10:23:11', 1, false, NULL),
      ('Дмитрий', 'Петров',   'Андреевич',    'dmitry_petrov',    'd.petrov@yandex.ru',       'hash_dmitry',       '1988-07-04', '+79151234502', NULL, '2024-02-20 14:05:44', 1, false, NULL),
      ('Елена',   'Кузнецова','Владимировна', 'elena_kuznetsova', 'e.kuznetsova@gmail.com',   'hash_elena',        '1992-11-28', '+79151234503', NULL, '2024-03-05 09:12:33', 1, false, NULL),
      ('Максим',  'Соколов',  'Игоревич',     'maxim_sokolov',    'm.sokolov@mail.ru',        'hash_maxim',        '1990-01-19', '+79151234504', NULL, '2024-03-18 16:47:02', 2, false, NULL),
      ('Ольга',   'Морозова', 'Петровна',     'olga_morozova',    'o.morozova@bk.ru',         'hash_olga',         '1985-09-02', '+79151234505', NULL, '2024-04-01 11:30:17', 1, true,  NULL),
      ('Иван',    'Волков',   'Дмитриевич',   'ivan_volkov',      'i.volkov@list.ru',         'hash_ivan',         '1998-05-25', '+79151234506', NULL, '2024-04-22 08:55:00', 1, false, NULL),
      ('Татьяна', 'Зайцева',  NULL,           'tatiana_zaytseva', 't.zaytseva@inbox.ru',      'hash_tatiana',      '1993-12-11', '+79151234507', NULL, '2024-05-10 19:41:29', 1, false, NULL),
      ('Алексей', 'Лебедев',  'Николаевич',   'alexey_lebedev',   'a.lebedev@outlook.com',    'hash_alexey',       '1987-04-07', '+79151234508', NULL, '2024-06-03 13:18:50', 2, true,  NULL),
      ('Наталья', 'Новикова', 'Юрьевна',      'natalia_novikova', 'n.novikova@rambler.ru',    'hash_natalia',      '1991-08-23', '+79151234509', NULL, '2024-07-14 07:02:11', 3, false, NULL),
      ('Роман',   'Фёдоров',  'Олегович',     'roman_fedorov',    'r.fedorov@proton.me',      'hash_roman',        '1989-06-30', '+79151234510', NULL, '2024-08-05 21:47:33', 1, false, '2024-09-01 10:00:00');
--rollback DELETE FROM users WHERE login IN ('smirnov_smart','anna_ivanova','dmitry_petrov','elena_kuznetsova','maxim_sokolov','olga_morozova','ivan_volkov','tatiana_zaytseva','alexey_lebedev','natalia_novikova','roman_fedorov');


-- =========================================================================
-- 2. buildings
-- =========================================================================
--changeset maxim:302-insert-buildings
INSERT INTO buildings (
    wall_material, floors_total, year_built,
    country, region, locality, street, house_number,
    elevator, parking, created_at
) VALUES
      ('PANEL',            9,  1980, 'Россия', 'Орловская область',  'Орёл',     'Московское шоссе',      '166', 'PASSENGER', 'NONE',        '2026-09-30 01:57:45'),
      ('MONOLITHIC',       25, 2021, 'Россия', 'Москва',             'Москва',   'Ленинградский проспект','36',  'BOTH',      'UNDERGROUND', '2026-10-04 17:02:43'),
      ('MONOLITHIC_BRICK', 17, 2018, 'Россия', 'Москва',             'Москва',   'улица Профсоюзная',     '104', 'BOTH',      'MULTILEVEL',  '2026-10-04 17:02:43'),
      ('PANEL',            12, 2003, 'Россия', 'Московская область', 'Химки',    'улица Молодёжная',      '12',  'PASSENGER', 'GROUND',      '2026-10-04 17:02:43'),
      ('MONOLITHIC',       22, 2019, 'Россия', 'Московская область', 'Балашиха', 'шоссе Энтузиастов',     '55',  'BOTH',      'UNDERGROUND', '2026-10-04 17:02:43'),
      ('MONOLITHIC_BRICK', 17, 2018, 'Россия', 'Орловская область',  'Орёл',     'улица Раздольная',      '105', 'BOTH',      'GROUND',      '2026-10-04 17:02:43'),
      ('BRICK',            5,  1975, 'Россия', 'Орловская область',  'Орёл',     'улица Комсомольская',   '302', 'NONE',      'NONE',        '2026-10-04 17:02:43'),
      ('PANEL',            9,  1990, 'Россия', 'Орловская область',  'Орёл',     'улица Гагарина',        '24',  'PASSENGER', 'GROUND',      '2026-10-04 17:02:43'),
      ('PANEL',            12, 2003, 'Россия', 'Орловская область',  'Орёл',     'улица Октябрьская',     '51',  'PASSENGER', 'GROUND',      '2026-10-04 17:02:43'),
      ('BRICK',            4,  1962, 'Россия', 'Орловская область',  'Орёл',     'улица Ленина',          '17',  'NONE',      'NONE',        '2026-10-04 17:02:43'),
      ('MONOLITHIC',       22, 2019, 'Россия', 'Орловская область',  'Орёл',     'Наугорское шоссе',      '76',  'BOTH',      'MULTILEVEL',  '2026-10-04 17:02:43');
--rollback DELETE FROM buildings WHERE (country, locality, street, house_number) IN (('Россия','Орёл','Московское шоссе','166'),('Россия','Москва','Ленинградский проспект','36'),('Россия','Москва','улица Профсоюзная','104'),('Россия','Химки','улица Молодёжная','12'),('Россия','Балашиха','шоссе Энтузиастов','55'),('Россия','Орёл','улица Раздольная','105'),('Россия','Орёл','улица Комсомольская','302'),('Россия','Орёл','улица Гагарина','24'),('Россия','Орёл','улица Октябрьская','51'),('Россия','Орёл','улица Ленина','17'),('Россия','Орёл','Наугорское шоссе','76'));


-- =========================================================================
-- 3. listings
-- =========================================================================
--changeset maxim:303-insert-listing-1
INSERT INTO listings (
    listing_id, seller_id, building_id,
    title, description, price,
    is_primary_market, is_rent,
    total_area, living_area, kitchen_area,
    address_details, renovation, property_type_id,
    floor, number_of_rooms, status_id,
    created_at, deleted_at, deleted_by
) VALUES (
         1,
         (SELECT user_id     FROM users     WHERE login  = 'smirnov_smart'),
         (SELECT building_id FROM buildings WHERE street = 'Московское шоссе' AND house_number = '166'),
         'Продается 3-комн. квартира, 66 м²',
         'Пpoдаётся cветлaя 3-кoмнатная квартиpа в Cеверном райoнe (Mocкoвcкoe шосce) — чиcтый хoлст для вашего идеальногo дoма! O квартирe: Плoщaдь 66,7 кв.м. Прocтранcтва хвaтит и для большой семьи, и для peaлизации cмелыx дизaйнеpcкиx идeй. Этaж 7/9. Зoлотaя ceредина — oтличный вид из окон. Планировка: три изолированные комнаты, раздельный санузел, кладовая и просторная лоджия. Кухня 7,8 кв.м. Состояние: под ремонт. Локация: Северный район, всё в шаговой доступности. Готовы показать квартиру в удобное время. Звоните!',
         4150000.00,
         false, false,
         66.00, NULL, 7.80,
         NULL, 'NONE', 1,
         7, 3, 3,
         '2026-09-14 12:43:33', NULL, NULL
     );
--rollback DELETE FROM listings WHERE listing_id = 1;


-- =========================================================================
-- 4. listing_stats
-- =========================================================================
--changeset maxim:304-insert-listing-stats
INSERT INTO listing_stats (listing_id, impressions, views, updated_at) VALUES
    (1, 142, 38, now());
--rollback DELETE FROM listing_stats WHERE listing_id = 1;


-- =========================================================================
-- 5. listing_images
-- =========================================================================
--changeset maxim:305-insert-listing-images
INSERT INTO listing_images (listing_id, image_url, sort_order) VALUES
    (1, 'https://images.cdn-cian.ru/images/2964490470-1.jpg', 1),
    (1, 'https://images.cdn-cian.ru/images/2964490464-1.jpg', 2),
    (1, 'https://images.cdn-cian.ru/images/2964490458-1.jpg', 3),
    (1, 'https://images.cdn-cian.ru/images/2964490468-1.jpg', 4),
    (1, 'https://images.cdn-cian.ru/images/2964490465-1.jpg', 5),
    (1, 'https://images.cdn-cian.ru/images/2964490457-1.jpg', 6),
    (1, 'https://images.cdn-cian.ru/images/2964490469-1.jpg', 7),
    (1, 'https://images.cdn-cian.ru/images/2964490463-1.jpg', 8),
    (1, 'https://images.cdn-cian.ru/images/2964490462-1.jpg', 9),
    (1, 'https://images.cdn-cian.ru/images/2964481896-1.jpg', 10),
    (1, 'https://images.cdn-cian.ru/images/2964490467-1.jpg', 11),
    (1, 'https://images.cdn-cian.ru/images/2964490471-1.jpg', 12),
    (1, 'https://images.cdn-cian.ru/images/2964489771-1.jpg', 13),
    (1, 'https://images.cdn-cian.ru/images/2964490466-1.jpg', 14);
    --rollback DELETE FROM listing_images WHERE listing_id = 1;


-- =========================================================================
-- 6. Выравнивание сиквенсов под вставленные id
-- =========================================================================
--changeset maxim:306-setval-sequences
SELECT setval('users_user_id_seq',           (SELECT MAX(user_id)     FROM users));
SELECT setval('buildings_building_id_seq',   (SELECT MAX(building_id) FROM buildings));
SELECT setval('listings_listing_id_seq',     (SELECT MAX(listing_id)  FROM listings));
SELECT setval('listing_images_image_id_seq', (SELECT MAX(image_id)    FROM listing_images));
--rollback SELECT setval('users_user_id_seq',           1, false);
--rollback SELECT setval('buildings_building_id_seq',   1, false);
--rollback SELECT setval('listings_listing_id_seq',     1, false);
--rollback SELECT setval('listing_images_image_id_seq', 1, false);