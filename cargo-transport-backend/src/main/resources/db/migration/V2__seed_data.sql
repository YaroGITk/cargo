INSERT INTO clients(name, contact_person, phone)
VALUES ('ООО ТрансЛогистик', 'Иван Петров', '+7-900-111-22-33'),
       ('ЗАО СеверКарго', 'Елена Смирнова', '+7-900-333-44-55');

INSERT INTO drivers(full_name, experience_years)
VALUES ('Сергей Козлов', 5),
       ('Дмитрий Орлов', 12),
       ('Антон Морозов', 2);

INSERT INTO users(login, password_hash, role, driver_id)
VALUES ('dispatcher', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiW8H5Q6PvxI6Bf5lHppZArYrusS4vS', 'DISPATCHER', NULL),
       ('accountant', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiW8H5Q6PvxI6Bf5lHppZArYrusS4vS', 'ACCOUNTANT', NULL),
       ('driver1', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiW8H5Q6PvxI6Bf5lHppZArYrusS4vS', 'DRIVER', 1),
       ('driver2', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiW8H5Q6PvxI6Bf5lHppZArYrusS4vS', 'DRIVER', 2);

INSERT INTO client_routes(client_id, route_name, distance, base_payment, status)
VALUES (1, 'Красноярск - Новосибирск', 790, 15000, 'ACTIVE'),
       (1, 'Красноярск - Томск', 620, 12000, 'ACTIVE'),
       (2, 'Красноярск - Иркутск', 1060, 18000, 'ACTIVE');

INSERT INTO experience_coefficients(min_experience, max_experience, coefficient)
VALUES (0, 2, 1.0000),
       (3, 5, 1.1000),
       (6, 10, 1.2000),
       (11, 50, 1.3000);
