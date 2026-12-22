-- =====================================================================
--  Pizzeria – demo_data.sql: demo dáta do databázy vytvorenej create_script.sql
--  Všetci demo používatelia majú heslo: heslo123
-- =====================================================================

USE pizzeria;
SET NAMES utf8mb4;

-- používatelia: 2 zákazníci, 2 kuchári (zároveň manažéri ponuky), 2 kuriéri
INSERT INTO users (id, email, password_hash, first_name, last_name, phone, street, city, postal_code, role, created_at, updated_at) VALUES
(1, 'zakaznik@pizzeria.sk', '$2a$10$9iGcaw7.AB21Rv8c/p/YvOQnfJLQuyB1w9Ca8NMWue7mxlBb55GmO', 'Ján', 'Novák', '+421901111111', 'Štefánikova 12', 'Nitra', '949 01', 'CUSTOMER', '2026-11-01 10:00:00', '2026-11-01 10:00:00'),
(2, 'zakaznik2@pizzeria.sk', '$2a$10$9iGcaw7.AB21Rv8c/p/YvOQnfJLQuyB1w9Ca8NMWue7mxlBb55GmO', 'Mária', 'Kováčová', '+421902222222', 'Hlavná 5', 'Nitra', '949 01', 'CUSTOMER', '2026-11-01 10:00:00', '2026-11-01 10:00:00'),
(3, 'kuchar@pizzeria.sk', '$2a$10$9iGcaw7.AB21Rv8c/p/YvOQnfJLQuyB1w9Ca8NMWue7mxlBb55GmO', 'Peter', 'Horváth', '+421903333333', NULL, NULL, NULL, 'COOK', '2026-11-01 10:00:00', '2026-11-01 10:00:00'),
(4, 'kuchar2@pizzeria.sk', '$2a$10$9iGcaw7.AB21Rv8c/p/YvOQnfJLQuyB1w9Ca8NMWue7mxlBb55GmO', 'Lucia', 'Balážová', '+421904444444', NULL, NULL, NULL, 'COOK', '2026-11-01 10:00:00', '2026-11-01 10:00:00'),
(5, 'kurier@pizzeria.sk', '$2a$10$9iGcaw7.AB21Rv8c/p/YvOQnfJLQuyB1w9Ca8NMWue7mxlBb55GmO', 'Tomáš', 'Varga', '+421905555555', NULL, NULL, NULL, 'COURIER', '2026-11-01 10:00:00', '2026-11-01 10:00:00'),
(6, 'kurier2@pizzeria.sk', '$2a$10$9iGcaw7.AB21Rv8c/p/YvOQnfJLQuyB1w9Ca8NMWue7mxlBb55GmO', 'Martin', 'Tóth', '+421906666666', NULL, NULL, NULL, 'COURIER', '2026-11-01 10:00:00', '2026-11-01 10:00:00');

-- tagy
INSERT INTO tags (id, name) VALUES
(1, 'Obľúbená'),
(2, 'Pikantná'),
(3, 'Mäsová'),
(4, 'Syrová'),
(5, 'Novinka');

-- ingrediencie (vegetarian / vegan)
INSERT INTO ingredients (id, name, vegetarian, vegan) VALUES
(1, 'Mozzarella', 1, 0),
(2, 'Oregano', 1, 1),
(3, 'Prosciutto', 0, 0),
(4, 'Niva', 1, 0),
(5, 'Šampiňóny', 1, 1),
(6, 'Kukurica', 1, 1),
(7, 'Čierne olivy', 1, 1),
(8, 'Čerstvá paradajka', 1, 1),
(9, 'Brokolica', 1, 1),
(10, 'Slanina', 0, 0),
(11, 'Klobása', 0, 0),
(12, 'Chilli papričky', 1, 1),
(13, 'Červená fazuľa', 1, 1),
(14, 'Morské plody', 0, 0),
(15, 'Parmezán', 1, 0),
(16, 'Eidam', 1, 0),
(17, 'Šunka', 0, 0),
(18, 'Saláma', 0, 0),
(19, 'Vajce', 1, 0),
(20, 'Rukola', 1, 1),
(21, 'Ananás', 1, 1),
(22, 'Cibuľa', 1, 1),
(23, 'Bryndza', 1, 0),
(24, 'Cesnak', 1, 1);

-- pizze (Funghi je vyradená – soft delete)
INSERT INTO pizzas (id, name, slug, description, image_url, base, created_at, updated_at, deleted_at) VALUES
(1, 'Margherita', 'margherita', 'Klasika s paradajkovým základom, mozzarellou a oreganom.', '/images/pizzas/margherita.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(2, 'Bianco', 'bianco', 'Smotanový základ, mozzarella, prosciutto a niva.', '/images/pizzas/bianco.jpg', 'CREAM', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(3, 'Vegetariana', 'vegetariana', 'Šampiňóny, kukurica, čierne olivy, čerstvá paradajka a brokolica.', '/images/pizzas/vegetariana.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(4, 'Mexicana', 'mexicana', 'Pikantná: slanina, klobása, chilli papričky, kukurica a červená fazuľa.', '/images/pizzas/mexicana.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(5, 'Di Mare', 'di-mare', 'Zmes morských plodov s čiernymi olivami.', '/images/pizzas/di-mare.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(6, 'Quattro Formaggi', 'quattro-formaggi', 'Štyri druhy syra: mozzarella, niva, parmezán a eidam.', '/images/pizzas/quattro-formaggi.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(7, 'O Sole Mio', 'o-sole-mio', 'Šunka, saláma, slanina a volské oko.', '/images/pizzas/o-sole-mio.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(8, 'Di Parma', 'di-parma', 'Tenké plátky prosciutta, čerstvá paradajka, mozzarella a rukola.', '/images/pizzas/di-parma.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(9, 'Hawaii', 'hawaii', 'Šunka a kúsky ananásu.', '/images/pizzas/hawaii.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(10, 'Gazdovská', 'gazdovska', 'Šunka, slanina, šampiňóny, cibuľa, bryndza a cesnak.', '/images/pizzas/gazdovska.jpg', 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', NULL),
(11, 'Funghi', 'funghi', 'Mozzarella a šampiňóny. (Vyradená z ponuky.)', NULL, 'TOMATO', '2026-11-01 10:00:00', '2026-11-01 10:00:00', '2026-12-01 09:00:00');

-- veľkosti a ceny: každá pizza v 3 veľkostiach (id = 3*pizza-2 malá, 3*pizza-1 stredná, 3*pizza veľká)
INSERT INTO pizza_sizes (id, pizza_id, size, price) VALUES
(1, 1, 'SMALL', 6.90),
(2, 1, 'MEDIUM', 8.90),
(3, 1, 'LARGE', 11.90),
(4, 2, 'SMALL', 8.50),
(5, 2, 'MEDIUM', 10.50),
(6, 2, 'LARGE', 13.90),
(7, 3, 'SMALL', 8.50),
(8, 3, 'MEDIUM', 10.50),
(9, 3, 'LARGE', 13.90),
(10, 4, 'SMALL', 8.90),
(11, 4, 'MEDIUM', 10.90),
(12, 4, 'LARGE', 14.50),
(13, 5, 'SMALL', 9.50),
(14, 5, 'MEDIUM', 11.90),
(15, 5, 'LARGE', 15.50),
(16, 6, 'SMALL', 8.90),
(17, 6, 'MEDIUM', 10.90),
(18, 6, 'LARGE', 14.50),
(19, 7, 'SMALL', 8.90),
(20, 7, 'MEDIUM', 10.90),
(21, 7, 'LARGE', 14.50),
(22, 8, 'SMALL', 9.50),
(23, 8, 'MEDIUM', 11.90),
(24, 8, 'LARGE', 15.50),
(25, 9, 'SMALL', 8.20),
(26, 9, 'MEDIUM', 10.20),
(27, 9, 'LARGE', 13.50),
(28, 10, 'SMALL', 8.90),
(29, 10, 'MEDIUM', 10.90),
(30, 10, 'LARGE', 14.50),
(31, 11, 'SMALL', 7.50),
(32, 11, 'MEDIUM', 9.50),
(33, 11, 'LARGE', 12.50);

-- priradenie ingrediencií a tagov
INSERT INTO pizza_ingredients (pizza_id, ingredient_id) VALUES
(1, 1),
(1, 2),
(2, 1),
(2, 3),
(2, 4),
(2, 2),
(3, 1),
(3, 5),
(3, 6),
(3, 7),
(3, 8),
(3, 9),
(3, 2),
(4, 1),
(4, 10),
(4, 11),
(4, 12),
(4, 6),
(4, 7),
(4, 13),
(4, 2),
(5, 1),
(5, 14),
(5, 7),
(5, 2),
(6, 1),
(6, 4),
(6, 15),
(6, 16),
(6, 2),
(7, 1),
(7, 17),
(7, 18),
(7, 10),
(7, 19),
(7, 2),
(8, 1),
(8, 3),
(8, 8),
(8, 20),
(8, 2),
(9, 1),
(9, 17),
(9, 21),
(9, 2),
(10, 1),
(10, 17),
(10, 10),
(10, 5),
(10, 22),
(10, 23),
(10, 24),
(10, 2),
(11, 1),
(11, 5),
(11, 2);

INSERT INTO pizza_tags (pizza_id, tag_id) VALUES
(1, 1),
(2, 4),
(3, 1),
(4, 2),
(4, 3),
(5, 5),
(6, 4),
(7, 3),
(8, 5),
(9, 1),
(10, 3),
(10, 1);

-- naplnený košík zákazníka Jána Nováka (Vegetariana stredná 1x, Margherita malá 2x)
INSERT INTO cart_items (id, user_id, pizza_size_id, quantity) VALUES
(1, 1, 23, 1),
(2, 1, 1, 2);

-- objednávky v rôznych stavoch (údaje zákazníka sú kópia v čase objednania)
INSERT INTO orders (id, customer_id, cook_id, courier_id, customer_name, customer_phone, delivery_street, delivery_city, delivery_postal_code, note, status, payment_method, total_price, version, created_at, updated_at, delivered_at, cancelled_at) VALUES
(1, 1, NULL, NULL, 'Ján Novák', '+421901111111', 'Štefánikova 12', 'Nitra', '949 01', 'Zvoňte dvakrát, prosím.', 'NEW', 'CASH', 32.30, 0, '2026-12-11 11:50:00', '2026-12-11 11:50:00', NULL, NULL),
(2, 2, NULL, NULL, 'Mária Kováčová', '+421902222222', 'Hlavná 5', 'Nitra', '949 01', NULL, 'NEW', 'CARD', 19.70, 0, '2026-12-11 11:55:00', '2026-12-11 11:55:00', NULL, NULL),
(3, 1, 3, NULL, 'Ján Novák', '+421901111111', 'Štefánikova 12', 'Nitra', '949 01', NULL, 'IN_PREPARATION', 'CASH', 14.50, 1, '2026-12-11 11:30:00', '2026-12-11 11:34:00', NULL, NULL),
(4, 2, 4, NULL, 'Mária Kováčová', '+421902222222', 'Hlavná 5', 'Nitra', '949 01', NULL, 'READY', 'CARD', 21.80, 2, '2026-12-11 11:10:00', '2026-12-11 11:31:00', NULL, NULL),
(5, 1, 3, 5, 'Ján Novák', '+421901111111', 'Štefánikova 12', 'Nitra', '949 01', NULL, 'IN_DELIVERY', 'CASH', 19.40, 3, '2026-12-11 10:40:00', '2026-12-11 11:06:00', NULL, NULL),
(6, 2, 4, 6, 'Mária Kováčová', '+421902222222', 'Hlavná 5', 'Nitra', '949 01', NULL, 'DELIVERED', 'CARD', 32.90, 4, '2026-12-10 18:20:00', '2026-12-10 19:05:00', '2026-12-10 19:05:00', NULL),
(7, 1, NULL, NULL, 'Ján Novák', '+421901111111', 'Štefánikova 12', 'Nitra', '949 01', NULL, 'CANCELLED', 'CASH', 11.90, 1, '2026-12-10 17:00:00', '2026-12-10 17:03:00', NULL, '2026-12-10 17:03:00'),
(8, 1, 3, 5, 'Ján Novák', '+421901111111', 'Kmeťova 3', 'Nitra', '949 01', NULL, 'DELIVERED', 'CASH', 18.00, 4, '2026-12-05 19:00:00', '2026-12-05 19:40:00', '2026-12-05 19:40:00', NULL);

-- položky objednávok (názov, veľkosť a cena sú kópia; objednávka 8 má starú cenu a vyradenú pizzu)
INSERT INTO order_items (id, order_id, pizza_size_id, pizza_name, size, unit_price, quantity) VALUES
(1, 1, 2, 'Margherita', 'MEDIUM', 8.90, 2),
(2, 1, 12, 'Mexicana', 'LARGE', 14.50, 1),
(3, 2, 26, 'Hawaii', 'MEDIUM', 10.20, 1),
(4, 2, 13, 'Di Mare', 'SMALL', 9.50, 1),
(5, 3, 21, 'O Sole Mio', 'LARGE', 14.50, 1),
(6, 4, 17, 'Quattro Formaggi', 'MEDIUM', 10.90, 2),
(7, 5, 29, 'Gazdovská', 'MEDIUM', 10.90, 1),
(8, 5, 7, 'Vegetariana', 'SMALL', 8.50, 1),
(9, 6, 3, 'Margherita', 'LARGE', 11.90, 1),
(10, 6, 5, 'Bianco', 'MEDIUM', 10.50, 2),
(11, 7, 14, 'Di Mare', 'MEDIUM', 11.90, 1),
(12, 8, 2, 'Margherita', 'MEDIUM', 8.50, 1),
(13, 8, 32, 'Funghi', 'MEDIUM', 9.50, 1);

-- história stavov (bonus)
INSERT INTO order_status_history (id, order_id, old_status, new_status, changed_by_id, changed_at) VALUES
(1, 1, NULL, 'NEW', 1, '2026-12-11 11:50:00'),
(2, 2, NULL, 'NEW', 2, '2026-12-11 11:55:00'),
(3, 3, NULL, 'NEW', 1, '2026-12-11 11:30:00'),
(4, 3, 'NEW', 'IN_PREPARATION', 3, '2026-12-11 11:34:00'),
(5, 4, NULL, 'NEW', 2, '2026-12-11 11:10:00'),
(6, 4, 'NEW', 'IN_PREPARATION', 4, '2026-12-11 11:12:00'),
(7, 4, 'IN_PREPARATION', 'READY', 4, '2026-12-11 11:31:00'),
(8, 5, NULL, 'NEW', 1, '2026-12-11 10:40:00'),
(9, 5, 'NEW', 'IN_PREPARATION', 3, '2026-12-11 10:42:00'),
(10, 5, 'IN_PREPARATION', 'READY', 3, '2026-12-11 11:02:00'),
(11, 5, 'READY', 'IN_DELIVERY', 5, '2026-12-11 11:06:00'),
(12, 6, NULL, 'NEW', 2, '2026-12-10 18:20:00'),
(13, 6, 'NEW', 'IN_PREPARATION', 4, '2026-12-10 18:22:00'),
(14, 6, 'IN_PREPARATION', 'READY', 4, '2026-12-10 18:41:00'),
(15, 6, 'READY', 'IN_DELIVERY', 6, '2026-12-10 18:45:00'),
(16, 6, 'IN_DELIVERY', 'DELIVERED', 6, '2026-12-10 19:05:00'),
(17, 7, NULL, 'NEW', 1, '2026-12-10 17:00:00'),
(18, 7, 'NEW', 'CANCELLED', 1, '2026-12-10 17:03:00'),
(19, 8, NULL, 'NEW', 1, '2026-12-05 19:00:00'),
(20, 8, 'NEW', 'IN_PREPARATION', 3, '2026-12-05 19:02:00'),
(21, 8, 'IN_PREPARATION', 'READY', 3, '2026-12-05 19:20:00'),
(22, 8, 'READY', 'IN_DELIVERY', 5, '2026-12-05 19:23:00'),
(23, 8, 'IN_DELIVERY', 'DELIVERED', 5, '2026-12-05 19:40:00');
