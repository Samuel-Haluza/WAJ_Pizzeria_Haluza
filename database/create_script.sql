-- =====================================================================
--  Pizzeria – KI/WAJ/22 semestrálny projekt
--  create_script.sql: vytvorenie celej databázy BEZ demo dát
--  Kompatibilné s MySQL 8+ a MariaDB 10.5+ (XAMPP / phpMyAdmin)
-- =====================================================================

DROP DATABASE IF EXISTS pizzeria;
CREATE DATABASE pizzeria CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE pizzeria;

-- ---------------------------------------------------------------------
-- users – zákazníci, kuchári (zároveň manažéri ponuky) a kuriéri
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    phone         VARCHAR(20)  NOT NULL,
    street        VARCHAR(120) NULL,
    city          VARCHAR(60)  NULL,
    postal_code   VARCHAR(10)  NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at    DATETIME     NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER', 'COOK', 'COURIER'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- pizzas – ponuka; vyradenie = soft delete cez deleted_at
-- ---------------------------------------------------------------------
CREATE TABLE pizzas (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)  NOT NULL,
    slug        VARCHAR(120)  NOT NULL,
    description VARCHAR(1000) NULL,
    image_url   VARCHAR(500)  NULL,
    base        VARCHAR(10)   NOT NULL,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at  DATETIME      NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_pizzas_slug UNIQUE (slug),
    CONSTRAINT chk_pizzas_base CHECK (base IN ('TOMATO', 'CREAM')),
    INDEX idx_pizzas_name (name)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- pizza_sizes – veľkosti a aktuálne ceny jednej pizze
-- ---------------------------------------------------------------------
CREATE TABLE pizza_sizes (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    pizza_id   BIGINT       NOT NULL,
    size       VARCHAR(10)  NOT NULL,
    price      DECIMAL(8,2) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME     NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_pizza_sizes_pizza_size UNIQUE (pizza_id, size),
    CONSTRAINT chk_pizza_sizes_size CHECK (size IN ('SMALL', 'MEDIUM', 'LARGE')),
    CONSTRAINT chk_pizza_sizes_price CHECK (price > 0),
    CONSTRAINT fk_pizza_sizes_pizza FOREIGN KEY (pizza_id) REFERENCES pizzas (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- ingredients – suroviny; vegetariánska / vegánska vlastnosť pizze
-- sa odvodzuje z jej ingrediencií
-- ---------------------------------------------------------------------
CREATE TABLE ingredients (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(60) NOT NULL,
    vegetarian TINYINT(1)  NOT NULL DEFAULT 0,
    vegan      TINYINT(1)  NOT NULL DEFAULT 0,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME    NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_ingredients_name UNIQUE (name),
    -- vegánska surovina je vždy aj vegetariánska
    CONSTRAINT chk_ingredients_vegan CHECK (vegan = 0 OR vegetarian = 1)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- tags – štítky na filtrovanie ponuky (pikantná, novinka, ...)
-- ---------------------------------------------------------------------
CREATE TABLE tags (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(40) NOT NULL,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME    NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_tags_name UNIQUE (name)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- spojovacie tabuľky M:N
-- ---------------------------------------------------------------------
CREATE TABLE pizza_ingredients (
    pizza_id      BIGINT NOT NULL,
    ingredient_id BIGINT NOT NULL,
    PRIMARY KEY (pizza_id, ingredient_id),
    CONSTRAINT fk_pizza_ingredients_pizza FOREIGN KEY (pizza_id) REFERENCES pizzas (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_pizza_ingredients_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredients (id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE pizza_tags (
    pizza_id BIGINT NOT NULL,
    tag_id   BIGINT NOT NULL,
    PRIMARY KEY (pizza_id, tag_id),
    CONSTRAINT fk_pizza_tags_pizza FOREIGN KEY (pizza_id) REFERENCES pizzas (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_pizza_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- cart_items – košík prihláseného zákazníka uložený v DB
-- jedna veľkosť pizze je v košíku najviac raz (mení sa množstvo)
-- ---------------------------------------------------------------------
CREATE TABLE cart_items (
    id            BIGINT   NOT NULL AUTO_INCREMENT,
    user_id       BIGINT   NOT NULL,
    pizza_size_id BIGINT   NOT NULL,
    quantity      INT      NOT NULL DEFAULT 1,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_cart_items_user_size UNIQUE (user_id, pizza_size_id),
    CONSTRAINT chk_cart_items_quantity CHECK (quantity BETWEEN 1 AND 50),
    CONSTRAINT fk_cart_items_user FOREIGN KEY (user_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_cart_items_pizza_size FOREIGN KEY (pizza_size_id) REFERENCES pizza_sizes (id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- orders – objednávka; kontaktné a doručovacie údaje sú KÓPIA
-- (neskoršia zmena profilu neprepíše históriu objednávky)
-- version = optimistické zamykanie (dvaja kuchári naraz)
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    customer_id          BIGINT        NOT NULL,
    cook_id              BIGINT        NULL,
    courier_id           BIGINT        NULL,
    customer_name        VARCHAR(101)  NOT NULL,
    customer_phone       VARCHAR(20)   NOT NULL,
    delivery_street      VARCHAR(120)  NOT NULL,
    delivery_city        VARCHAR(60)   NOT NULL,
    delivery_postal_code VARCHAR(10)   NOT NULL,
    note                 VARCHAR(500)  NULL,
    status               VARCHAR(20)   NOT NULL DEFAULT 'NEW',
    payment_method       VARCHAR(10)   NOT NULL,
    total_price          DECIMAL(10,2) NOT NULL,
    version              INT           NOT NULL DEFAULT 0,
    created_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delivered_at         DATETIME      NULL,
    cancelled_at         DATETIME      NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_orders_status CHECK (status IN
        ('NEW', 'IN_PREPARATION', 'READY', 'IN_DELIVERY', 'DELIVERED', 'CANCELLED')),
    CONSTRAINT chk_orders_payment CHECK (payment_method IN ('CASH', 'CARD')),
    CONSTRAINT chk_orders_total CHECK (total_price >= 0),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_orders_cook FOREIGN KEY (cook_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_orders_courier FOREIGN KEY (courier_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_orders_status_created (status, created_at)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- order_items – položky objednávky; názov, veľkosť a cena sú KÓPIA
-- pizza_size_id je len odkaz (pri zmazaní veľkosti sa nastaví NULL)
-- ---------------------------------------------------------------------
CREATE TABLE order_items (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    order_id      BIGINT       NOT NULL,
    pizza_size_id BIGINT       NULL,
    pizza_name    VARCHAR(100) NOT NULL,
    size          VARCHAR(10)  NOT NULL,
    unit_price    DECIMAL(8,2) NOT NULL,
    quantity      INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_order_items_quantity CHECK (quantity BETWEEN 1 AND 50),
    CONSTRAINT chk_order_items_price CHECK (unit_price > 0),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_order_items_pizza_size FOREIGN KEY (pizza_size_id) REFERENCES pizza_sizes (id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- order_status_history – BONUS: história zmien stavov objednávky
-- (kto a kedy zmenil stav)
-- ---------------------------------------------------------------------
CREATE TABLE order_status_history (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    order_id      BIGINT      NOT NULL,
    old_status    VARCHAR(20) NULL,
    new_status    VARCHAR(20) NOT NULL,
    changed_by_id BIGINT      NULL,
    changed_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_status_history_order FOREIGN KEY (order_id) REFERENCES orders (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_order_status_history_user FOREIGN KEY (changed_by_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_order_status_history_order (order_id, changed_at)
) ENGINE = InnoDB;
