-- Приводим тестовые аккаунты к известному состоянию (пароль: password)
-- Хэш BCrypt для "password"
DO $$
DECLARE
    pwd_hash VARCHAR := '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiW8H5Q6PvxI6Bf5lHppZArYrusS4vS';
    first_driver_id BIGINT;
    second_driver_id BIGINT;
BEGIN
    SELECT id INTO first_driver_id FROM drivers ORDER BY id LIMIT 1;
    SELECT id INTO second_driver_id FROM drivers ORDER BY id OFFSET 1 LIMIT 1;

    UPDATE users
    SET password_hash = pwd_hash,
        is_active = TRUE,
        role = 'DISPATCHER',
        driver_id = NULL
    WHERE login = 'dispatcher';

    UPDATE users
    SET password_hash = pwd_hash,
        is_active = TRUE,
        role = 'ACCOUNTANT',
        driver_id = NULL
    WHERE login = 'accountant';

    UPDATE users
    SET password_hash = pwd_hash,
        is_active = TRUE,
        role = 'DRIVER',
        driver_id = first_driver_id
    WHERE login = 'driver1';

    UPDATE users
    SET password_hash = pwd_hash,
        is_active = TRUE,
        role = 'DRIVER',
        driver_id = second_driver_id
    WHERE login = 'driver2';

    IF NOT EXISTS (SELECT 1 FROM users WHERE login = 'dispatcher') THEN
        INSERT INTO users(login, password_hash, role, driver_id, is_active, created_at)
        VALUES ('dispatcher', pwd_hash, 'DISPATCHER', NULL, TRUE, now());
    END IF;

    IF NOT EXISTS (SELECT 1 FROM users WHERE login = 'accountant') THEN
        INSERT INTO users(login, password_hash, role, driver_id, is_active, created_at)
        VALUES ('accountant', pwd_hash, 'ACCOUNTANT', NULL, TRUE, now());
    END IF;

    IF NOT EXISTS (SELECT 1 FROM users WHERE login = 'driver1') THEN
        INSERT INTO users(login, password_hash, role, driver_id, is_active, created_at)
        VALUES ('driver1', pwd_hash, 'DRIVER', first_driver_id, TRUE, now());
    END IF;

    IF NOT EXISTS (SELECT 1 FROM users WHERE login = 'driver2') THEN
        INSERT INTO users(login, password_hash, role, driver_id, is_active, created_at)
        VALUES ('driver2', pwd_hash, 'DRIVER', second_driver_id, TRUE, now());
    END IF;
END $$;
