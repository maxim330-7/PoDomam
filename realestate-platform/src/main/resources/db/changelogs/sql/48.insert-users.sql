INSERT INTO users (
    first_name, last_name, middle_name,
    login, email, password_hash,
    date_of_birth, phone_number, avatar_url,
    created_at, role_id, is_blocked, deleted_at
) VALUES
      ('Сергей',  'Смирнов',  'Алексеевич',   'smirnov_smart',     'smirnov@smart-agency.ru',     'mock_hash_smirnov', '1988-05-17', '+79322155983', NULL, '2017-12-18 11:36:11', 1, false, NULL),
      ('Анна',    'Иванова',  'Сергеевна',    'anna_ivanova',      'anna.ivanova@mail.ru',        'hash_anna',         '1995-03-12', '+79151234501', NULL, '2024-01-15 10:23:11', 1, false, NULL),
      ('Дмитрий', 'Петров',   'Андреевич',    'dmitry_petrov',     'd.petrov@yandex.ru',          'hash_dmitry',       '1988-07-04', '+79151234502', NULL, '2024-02-20 14:05:44', 1, false, NULL),
      ('Елена',   'Кузнецова','Владимировна', 'elena_kuznetsova',  'e.kuznetsova@gmail.com',      'hash_elena',        '1992-11-28', '+79151234503', NULL, '2024-03-05 09:12:33', 1, false, NULL),
      ('Максим',  'Соколов',  'Игоревич',     'maxim_sokolov',     'm.sokolov@mail.ru',           'hash_maxim',        '1990-01-19', '+79151234504', NULL, '2024-03-18 16:47:02', 2, false, NULL),
      ('Ольга',   'Морозова', 'Петровна',     'olga_morozova',     'o.morozova@bk.ru',            'hash_olga',         '1985-09-02', '+79151234505', NULL, '2024-04-01 11:30:17', 1, true,  NULL),
      ('Иван',    'Волков',   'Дмитриевич',   'ivan_volkov',       'i.volkov@list.ru',            'hash_ivan',         '1998-05-25', '+79151234506', NULL, '2024-04-22 08:55:00', 1, false, NULL),
      ('Татьяна', 'Зайцева',  NULL,           'tatiana_zaytseva',  't.zaytseva@inbox.ru',         'hash_tatiana',      '1993-12-11', '+79151234507', NULL, '2024-05-10 19:41:29', 1, false, NULL),
      ('Алексей', 'Лебедев',  'Николаевич',   'alexey_lebedev',    'a.lebedev@outlook.com',       'hash_alexey',       '1987-04-07', '+79151234508', NULL, '2024-06-03 13:18:50', 2, true,  NULL),
      ('Наталья', 'Новикова', 'Юрьевна',      'natalia_novikova',  'n.novikova@rambler.ru',       'hash_natalia',      '1991-08-23', '+79151234509', NULL, '2024-07-14 07:02:11', 3, false, NULL),
      ('Роман',   'Фёдоров',  'Олегович',     'roman_fedorov',     'r.fedorov@proton.me',         'hash_roman',        '1989-06-30', '+79151234510', NULL, '2024-08-05 21:47:33', 1, false, '2024-09-01 10:00:00');