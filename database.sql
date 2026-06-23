-- ============================================================
--  GRAMEEN NARI BAZAR — DATABASE SCRIPT
--  File    : database.sql
--  Version : 1.0
--  Desc    : Full database setup for Grameen Nari Bazar
--            Includes all tables, relationships & sample data
-- ============================================================


-- ============================================================
--  STEP 1 : DATABASE CREATE
-- ============================================================

DROP DATABASE IF EXISTS grameen_nari_bazar;
CREATE DATABASE grameen_nari_bazar
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE grameen_nari_bazar;


-- ============================================================
--  STEP 2 : TABLE — users
--  সব ধরনের user এখানে থাকবে (seller, buyer, admin, delivery)
--  role column দিয়ে আলাদা করা হবে
-- ============================================================

CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)        NOT NULL,
    email         VARCHAR(150)        NOT NULL UNIQUE,
    password      VARCHAR(255)        NOT NULL,           -- hashed password
    phone         VARCHAR(20)         NOT NULL,
    address       TEXT,
    role          ENUM('seller','buyer','admin','delivery') NOT NULL,
    created_at    TIMESTAMP           DEFAULT CURRENT_TIMESTAMP
);


-- ============================================================
--  STEP 3 : TABLE — sellers
--  Buyer register করার পর seller হতে চাইলে এই table-এ entry হবে
--  Admin approval-এর পর verified হবে
-- ============================================================

CREATE TABLE sellers (
    seller_id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT             NOT NULL,
    shop_name           VARCHAR(150)    NOT NULL,
    nid_number          VARCHAR(50),                      -- জাতীয় পরিচয়পত্র নম্বর
    shop_description    TEXT,
    verification_status ENUM('pending','approved','rejected') DEFAULT 'pending',
    created_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);


-- ============================================================
--  STEP 4 : TABLE — products
--  Seller এখানে product add করবে
--  Admin approve করলে status = 'approved' হবে, তখনই buyer দেখতে পাবে
-- ============================================================

CREATE TABLE products (
    product_id      INT AUTO_INCREMENT PRIMARY KEY,
    seller_id       INT             NOT NULL,
    name            VARCHAR(200)    NOT NULL,
    description     TEXT,
    category        VARCHAR(100)    NOT NULL,
    price           DECIMAL(10,2)   NOT NULL,
    stock           INT             NOT NULL DEFAULT 0,
    image_url       VARCHAR(255),
    status          ENUM('pending','approved','rejected') DEFAULT 'pending',
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (seller_id) REFERENCES sellers(seller_id) ON DELETE CASCADE
);


-- ============================================================
--  STEP 5 : TABLE — orders
--  Buyer order place করলে এখানে entry হবে
--  Admin approval লাগবে না — direct order হবে
-- ============================================================

CREATE TABLE orders (
    order_id            INT AUTO_INCREMENT PRIMARY KEY,
    buyer_id            INT             NOT NULL,
    seller_id           INT             NOT NULL,
    delivery_address    TEXT            NOT NULL,
    total_amount        DECIMAL(10,2)   NOT NULL,
    order_status        ENUM(
                            'placed',
                            'confirmed',
                            'packed',
                            'picked_up',
                            'on_the_way',
                            'nearby',
                            'delivered'
                        ) DEFAULT 'placed',
    created_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (buyer_id)  REFERENCES users(user_id)       ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES sellers(seller_id)   ON DELETE CASCADE
);


-- ============================================================
--  STEP 6 : TABLE — order_details
--  একটি order-এ অনেক product থাকতে পারে
--  order ↔ product এর মাঝের bridge table
-- ============================================================

CREATE TABLE order_details (
    order_detail_id     INT AUTO_INCREMENT PRIMARY KEY,
    order_id            INT             NOT NULL,
    product_id          INT             NOT NULL,
    quantity            INT             NOT NULL DEFAULT 1,
    unit_price          DECIMAL(10,2)   NOT NULL,          -- order করার সময়ের price

    FOREIGN KEY (order_id)   REFERENCES orders(order_id)     ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);


-- ============================================================
--  STEP 7 : TABLE — payments
--  প্রতিটি order-এর একটি payment record থাকবে
--  COD হলে status = 'pending', বাকিগুলো 'paid' (demo)
-- ============================================================

CREATE TABLE payments (
    payment_id          INT AUTO_INCREMENT PRIMARY KEY,
    order_id            INT             NOT NULL UNIQUE,    -- একটি order-এ একটিই payment
    payment_method      ENUM('cod','bkash','nagad','card') NOT NULL,
    payment_status      ENUM('pending','paid')             DEFAULT 'pending',
    slip_generated      BOOLEAN                            DEFAULT FALSE,
    paid_at             TIMESTAMP                          NULL,

    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);


-- ============================================================
--  STEP 8 : TABLE — delivery_persons
--  Admin এই account তৈরি করবে
--  Demo-তে একটি account-ই থাকবে (Sundarban/Steadfast style)
-- ============================================================

CREATE TABLE delivery_persons (
    delivery_person_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT             NOT NULL,
    area_coverage       VARCHAR(200),                      -- কোন এলাকায় deliver করে
    total_deliveries    INT             DEFAULT 0,

    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);


-- ============================================================
--  STEP 9 : TABLE — delivery_tracking
--  প্রতিটি status update এখানে log হবে
--  Buyer "Track Your Product" থেকে এটা দেখবে
-- ============================================================

CREATE TABLE delivery_tracking (
    tracking_id         INT AUTO_INCREMENT PRIMARY KEY,
    order_id            INT             NOT NULL,
    delivery_person_id  INT             NOT NULL,
    status              ENUM(
                            'assigned',
                            'picked_up',
                            'on_the_way',
                            'nearby',
                            'delivered'
                        ) NOT NULL,
    note                VARCHAR(255),                      -- optional message
    updated_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (order_id)           REFERENCES orders(order_id)                     ON DELETE CASCADE,
    FOREIGN KEY (delivery_person_id) REFERENCES delivery_persons(delivery_person_id) ON DELETE CASCADE
);


-- ============================================================
--  STEP 10 : TABLE — reviews
--  Buyer product delivered হওয়ার পর review দিতে পারবে
-- ============================================================

CREATE TABLE reviews (
    review_id       INT AUTO_INCREMENT PRIMARY KEY,
    buyer_id        INT             NOT NULL,
    product_id      INT             NOT NULL,
    order_id        INT             NOT NULL,
    rating          TINYINT         NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment         TEXT,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY unique_review (buyer_id, product_id, order_id), -- একবারই review দিতে পারবে

    FOREIGN KEY (buyer_id)   REFERENCES users(user_id)        ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id)  ON DELETE CASCADE,
    FOREIGN KEY (order_id)   REFERENCES orders(order_id)      ON DELETE CASCADE
);


-- ============================================================
--  STEP 11 : TABLE — complaints
--  Buyer complaint করতে পারবে — late delivery, wrong product ইত্যাদি
--  Admin এটা handle করবে
-- ============================================================

CREATE TABLE complaints (
    complaint_id    INT AUTO_INCREMENT PRIMARY KEY,
    buyer_id        INT             NOT NULL,
    order_id        INT             NOT NULL,
    issue_type      ENUM(
                        'late_delivery',
                        'wrong_product',
                        'damaged_product',
                        'missing_item',
                        'other'
                    ) NOT NULL,
    description     TEXT,
    status          ENUM('open','in_review','resolved') DEFAULT 'open',
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (buyer_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    FOREIGN KEY (order_id)  REFERENCES orders(order_id) ON DELETE CASCADE
);


-- ============================================================
--  STEP 12 : SAMPLE DATA INSERT
--  Testing-এর জন্য dummy data
--  Password সব: "password123" (production-এ অবশ্যই hash করতে হবে)
-- ============================================================


-- ── Users ──────────────────────────────────────────────────

INSERT INTO users (name, email, password, phone, address, role) VALUES
-- Admin
('Admin Karim',     'admin@gnb.com',        'password123', '01700000001', 'Dhaka, Bangladesh',        'admin'),
-- Delivery Person
('Rahim Delivery',  'delivery@gnb.com',     'password123', '01700000002', 'Dhaka, Bangladesh',        'delivery'),
-- Sellers
('Ayesha Begum',    'ayesha@seller.com',    'password123', '01711111111', 'Rajshahi, Bangladesh',     'seller'),
('Fatema Khatun',   'fatema@seller.com',    'password123', '01722222222', 'Khulna, Bangladesh',       'seller'),
('Nasrin Akter',    'nasrin@seller.com',    'password123', '01733333333', 'Sylhet, Bangladesh',       'seller'),
-- Buyers
('Raju Ahmed',      'raju@buyer.com',       'password123', '01811111111', 'Mirpur, Dhaka',            'buyer'),
('Sumaiya Islam',   'sumaiya@buyer.com',    'password123', '01822222222', 'Uttara, Dhaka',            'buyer');


-- ── Sellers (Shop) ─────────────────────────────────────────

INSERT INTO sellers (user_id, shop_name, nid_number, shop_description, verification_status) VALUES
(3, 'Ayeshar Hater Kaj',    '1234567890', 'নকশি কাঁথা ও হাতের কাজের পণ্য',    'approved'),
(4, 'Fatema Handicraft',    '0987654321', 'বাঁশ, বেত ও কাপড়ের হ্যান্ডিক্র্যাফট', 'approved'),
(5, 'Nasrin Ghar er Khabar','1122334455', 'ঘরে তৈরি আচার, পিঠা ও অর্গানিক খাবার', 'approved');


-- ── Products ───────────────────────────────────────────────

INSERT INTO products (seller_id, name, description, category, price, stock, status) VALUES
-- Ayeshar Hater Kaj (seller_id = 1)
(1, 'নকশি কাঁথা (ছোট)',    'হাতে সেলাই করা ছোট নকশি কাঁথা, বিভিন্ন রঙ',    'নকশি কাঁথা',  850.00,  20, 'approved'),
(1, 'নকশি কাঁথা (বড়)',     'হাতে সেলাই করা বড় নকশি কাঁথা, প্রিমিয়াম মান',  'নকশি কাঁথা', 1500.00,  10, 'approved'),
(1, 'হ্যান্ডমেইড কুশন',    'সুতার কাজ করা সুন্দর কুশন কভার',               'Handmade Bag',  450.00,  30, 'approved'),

-- Fatema Handicraft (seller_id = 2)
(2, 'পাটের ব্যাগ',          'পরিবেশবান্ধব পাটের হাতব্যাগ',                  'Handmade Bag',  350.00,  50, 'approved'),
(2, 'বাঁশের ঝুড়ি',         'হাতে বোনা বাঁশের ঝুড়ি, টেকসই',              'বাঁশ ও বেত',   200.00,  40, 'approved'),
(2, 'ঐতিহ্যবাহী শাড়ি',     'হাতে বোনা ঐতিহ্যবাহী তাঁতের শাড়ি',           'Traditional Dress', 2200.00, 15, 'approved'),

-- Nasrin Ghar er Khabar (seller_id = 3)
(3, 'আমের আচার (৫০০গ্রাম)', 'ঘরে তৈরি টক-মিষ্টি আমের আচার',               'আচার',          180.00, 100, 'approved'),
(3, 'ভাপা পিঠা (৬ পিস)',    'তাজা ঘরে তৈরি ভাপা পিঠা, অর্ডারে তৈরি',      'পিঠা',          120.00,  50, 'approved'),
(3, 'খাঁটি সরিষার তেল',     'গ্রামীণ ঘানি ভাঙা খাঁটি সরিষার তেল ১লিটার',  'Organic Food',  320.00,  60, 'approved');


-- ── Delivery Person ────────────────────────────────────────

INSERT INTO delivery_persons (user_id, area_coverage, total_deliveries) VALUES
(2, 'Dhaka, Chittagong, Rajshahi, Khulna, Sylhet — সারাদেশ', 0);


-- ── Sample Order (Buyer: Raju, Shop: Ayeshar Hater Kaj) ───

INSERT INTO orders (buyer_id, seller_id, delivery_address, total_amount, order_status) VALUES
(6, 1, 'বাড়ি ৫, রোড ১২, মিরপুর-১০, ঢাকা', 1300.00, 'on_the_way');

INSERT INTO order_details (order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1,  850.00),   -- নকশি কাঁথা ছোট × ১
(1, 3, 1,  450.00);   -- হ্যান্ডমেইড কুশন × ১

INSERT INTO payments (order_id, payment_method, payment_status, slip_generated) VALUES
(1, 'cod', 'pending', TRUE);

INSERT INTO delivery_tracking (order_id, delivery_person_id, status, note) VALUES
(1, 1, 'assigned',  'Order assigned to delivery'),
(1, 1, 'picked_up', 'Product collected from seller'),
(1, 1, 'on_the_way','On the way to buyer');


-- ── Sample Review ──────────────────────────────────────────

-- (delivered order-এর জন্য আলাদা একটি completed order)
INSERT INTO orders (buyer_id, seller_id, delivery_address, total_amount, order_status) VALUES
(7, 3, 'বাড়ি ২, সেক্টর ৭, উত্তরা, ঢাকা', 300.00, 'delivered');

INSERT INTO order_details (order_id, product_id, quantity, unit_price) VALUES
(2, 7, 1, 180.00),   -- আমের আচার × ১
(2, 8, 1, 120.00);   -- ভাপা পিঠা × ১

INSERT INTO payments (order_id, payment_method, payment_status, slip_generated) VALUES
(2, 'bkash', 'paid', TRUE);

INSERT INTO reviews (buyer_id, product_id, order_id, rating, comment) VALUES
(7, 7, 2, 5, 'অসাধারণ আচার! একদম ঘরের মতো স্বাদ। আবার অর্ডার করব।');


-- ── Sample Complaint ───────────────────────────────────────

INSERT INTO complaints (buyer_id, order_id, issue_type, description, status) VALUES
(6, 1, 'late_delivery', 'Order দেওয়ার ৫ দিন পরেও delivery হয়নি।', 'open');


-- ============================================================
--  STEP 13 : VERIFY — সব ঠিকঠাক তৈরি হয়েছে কিনা দেখো
-- ============================================================

SELECT 'users'              AS table_name, COUNT(*) AS total_rows FROM users
UNION ALL
SELECT 'sellers',           COUNT(*) FROM sellers
UNION ALL
SELECT 'products',          COUNT(*) FROM products
UNION ALL
SELECT 'orders',            COUNT(*) FROM orders
UNION ALL
SELECT 'order_details',     COUNT(*) FROM order_details
UNION ALL
SELECT 'payments',          COUNT(*) FROM payments
UNION ALL
SELECT 'delivery_persons',  COUNT(*) FROM delivery_persons
UNION ALL
SELECT 'delivery_tracking', COUNT(*) FROM delivery_tracking
UNION ALL
SELECT 'reviews',           COUNT(*) FROM reviews
UNION ALL
SELECT 'complaints',        COUNT(*) FROM complaints;

-- ============================================================
--  DATABASE SETUP COMPLETE ✅
--  এখন application.properties-এ এই database connect করো:
--
--  spring.datasource.url=jdbc:mysql://localhost:3306/grameen_nari_bazar
--  spring.datasource.username=root
--  spring.datasource.password=তোমার_password
-- ============================================================