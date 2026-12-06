-- База данных «Кинотеатр»
-- ВНИМАНИЕ: скрипт удаляет старую базу cinema и создаёт её заново.

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS cinema;
CREATE DATABASE cinema CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema;

-- Фильмы
CREATE TABLE movies (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(150) NOT NULL,
    genre        VARCHAR(50)  NOT NULL,
    duration_min INT          NOT NULL,
    age_limit    INT          NOT NULL DEFAULT 0,
    CHECK (duration_min > 0),
    CHECK (age_limit >= 0)
);

-- Залы
CREATE TABLE halls (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50) NOT NULL UNIQUE,
    row_count     INT         NOT NULL,
    seats_per_row INT         NOT NULL,
    CHECK (row_count > 0),
    CHECK (seats_per_row > 0)
);

-- Сеансы: какой фильм, в каком зале, когда и почём
CREATE TABLE sessions (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    movie_id   INT            NOT NULL,
    hall_id    INT            NOT NULL,
    start_time DATETIME       NOT NULL,
    base_price DECIMAL(10, 2) NOT NULL,
    CHECK (base_price > 0),
    FOREIGN KEY (movie_id) REFERENCES movies (id) ON DELETE RESTRICT,
    FOREIGN KEY (hall_id)  REFERENCES halls (id)  ON DELETE RESTRICT
);

-- Билеты: одно место на один сеанс можно продать только один раз
CREATE TABLE tickets (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    session_id    INT            NOT NULL,
    customer_name VARCHAR(100)   NOT NULL,
    seat_row      INT            NOT NULL,
    seat_number   INT            NOT NULL,
    ticket_type   VARCHAR(20)    NOT NULL,
    price         DECIMAL(10, 2) NOT NULL,
    sold_at       DATETIME       NOT NULL,
    UNIQUE (session_id, seat_row, seat_number),
    FOREIGN KEY (session_id) REFERENCES sessions (id) ON DELETE RESTRICT
);

-- ---------- Тестовые данные ----------

INSERT INTO movies (title, genre, duration_min, age_limit) VALUES
    ('Томирис', 'Исторический', 155, 16),
    ('Интерстеллар', 'Фантастика', 169, 12),
    ('Начало', 'Фантастика', 148, 12),
    ('Кыз Жибек', 'Драма', 140, 6);

INSERT INTO halls (name, row_count, seats_per_row) VALUES
    ('Зал 1', 8, 12),
    ('Зал 2', 6, 10),
    ('VIP', 4, 6);

-- Даты считаются от сегодняшнего дня, поэтому сеансы всегда будущие
INSERT INTO sessions (movie_id, hall_id, start_time, base_price) VALUES
    (1, 1, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '12:00:00'), 2000.00),
    (2, 1, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '18:00:00'), 2500.00),
    (3, 2, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '15:30:00'), 2200.00),
    (2, 3, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '20:00:00'), 5000.00);

-- Только обычные билеты: их цена равна базовой в любой день недели
INSERT INTO tickets (session_id, customer_name, seat_row, seat_number, ticket_type, price, sold_at) VALUES
    (1, 'Айгерим Серикова', 4, 6, 'STANDARD', 2000.00, NOW()),
    (1, 'Данияр Ахметов',   4, 7, 'STANDARD', 2000.00, NOW()),
    (2, 'Алия Нурланова',   5, 5, 'STANDARD', 2500.00, NOW()),
    (4, 'Тимур Касымов',    2, 3, 'STANDARD', 5000.00, NOW());
