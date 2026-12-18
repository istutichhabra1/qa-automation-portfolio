-- =====================================================================
-- Data checks for testers, on a small sample shop database
-- =====================================================================
-- How to run (SQLite):
--     sqlite3 -header -column :memory: ".read sql/data-checks.sql"
-- No install: paste the whole file into an online SQLite editor.
--
-- How to read the results:
--   * Checks 1 to 9 look for BAD rows. No rows back = the check passes.
--   * The sample data has mistakes planted on purpose, so checks 1 to 8
--     find something. Check 9 passes. "Expected" says what you should see.
--   * Queries 10 and 11 are reports, not pass/fail checks.
--   * Query 12 puts checks 1 to 9 into one PASS/FAIL table.
--
-- Run on SQLite. The queries use common SQL, but other databases were
-- not tested. Use a practice database: the script drops and recreates
-- tables named customers, orders, order_items and payments.
-- =====================================================================


-- ---------------------------------------------------------------------
-- SETUP: tables
-- There are no PRIMARY KEY, FOREIGN KEY, NOT NULL or CHECK rules here,
-- so that bad rows can get in. In a real database those rules stop many
-- of these problems. The checks matter most where a rule is missing,
-- for example after a data import or migration.
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
  id         INTEGER,
  name       VARCHAR(100),
  email      VARCHAR(100),
  created_at DATE
);

CREATE TABLE orders (
  id           INTEGER,
  customer_id  INTEGER,
  status       VARCHAR(20),    -- allowed: pending, paid, shipped, cancelled
  total        DECIMAL(10, 2),
  ordered_at   DATE,
  shipped_at   DATE            -- empty until the order is shipped
);

CREATE TABLE order_items (
  id         INTEGER,
  order_id   INTEGER,
  product    VARCHAR(100),
  quantity   INTEGER,
  unit_price DECIMAL(10, 2)
);

CREATE TABLE payments (
  id       INTEGER,
  order_id INTEGER,
  amount   DECIMAL(10, 2),
  paid_at  DATE
);


-- ---------------------------------------------------------------------
-- SETUP: sample data (the planted mistakes are marked)
-- ---------------------------------------------------------------------
INSERT INTO customers (id, name, email, created_at) VALUES
  (1, 'Asha',  'asha@example.com',  '2026-01-05'),
  (2, 'Ravi',  'ravi@example.com',  '2026-01-10'),
  (3, 'Meera', NULL,                '2026-01-12'),  -- mistake: no email
  (4, 'Asha',  'ASHA@example.com',  '2026-02-01'),  -- mistake: same email as customer 1
  (5, 'Kabir', 'kabir@example.com', '2026-02-15');  -- fine: has not ordered yet

INSERT INTO orders (id, customer_id, status, total, ordered_at, shipped_at) VALUES
  (101, 1,    'shipped',   1500.00, '2026-03-01', '2026-03-03'),
  (102, 1,    'paid',       500.00, '2026-03-10', NULL),
  (103, 2,    'shipped',    900.00, '2026-03-05', '2026-03-02'),  -- mistake: shipped before ordered
  (104, 2,    'paid',       750.00, '2026-03-12', NULL),          -- mistake: items add up to 700
  (105, 99,   'pending',    300.00, '2026-03-13', NULL),          -- mistake: customer 99 does not exist
  (106, 3,    'paid',       400.00, '2026-03-14', NULL),          -- mistake: paid, but no payment row
  (107, 3,    'shiped',     250.00, '2026-03-15', '2026-03-16'),  -- mistake: status is misspelled
  (108, NULL, 'cancelled',  200.00, '2026-03-16', NULL),          -- mistake: no customer
  (109, 4,    'pending',      0.00, '2026-03-17', NULL);          -- mistake: quantity is 0 (see items)

INSERT INTO order_items (id, order_id, product, quantity, unit_price) VALUES
  (1,  101, 'Keyboard',  1, 1000.00),
  (2,  101, 'Mouse',     1,  500.00),
  (3,  102, 'Mouse',     1,  500.00),
  (4,  103, 'Headset',   1,  900.00),
  (5,  104, 'USB cable', 2,  350.00),
  (6,  105, 'Mouse pad', 1,  300.00),
  (7,  106, 'USB hub',   1,  400.00),
  (8,  107, 'Webcam',    1,  250.00),
  (9,  108, 'Stand',     1,  200.00),
  (10, 109, 'Keyboard',  0, 1000.00);

INSERT INTO payments (id, order_id, amount, paid_at) VALUES
  (1, 101, 1500.00, '2026-03-01'),
  (2, 102,  500.00, '2026-03-10'),
  (3, 103,  900.00, '2026-03-05'),
  (4, 104,  750.00, '2026-03-12'),
  (5, 107,  250.00, '2026-03-15');


-- ---------------------------------------------------------------------
-- CHECK 1: duplicate emails
-- LOWER and TRIM make 'ASHA@example.com' and 'asha@example.com' match.
-- WHERE runs before grouping; HAVING filters the groups afterwards.
-- Expected: 1 row, asha@example.com used 2 times
-- ---------------------------------------------------------------------
SELECT LOWER(TRIM(email)) AS email_used, COUNT(*) AS times_used
FROM customers
WHERE email IS NOT NULL
GROUP BY LOWER(TRIM(email))
HAVING COUNT(*) > 1;


-- ---------------------------------------------------------------------
-- CHECK 2: required field is missing
-- Use IS NULL. "email = NULL" never matches anything.
-- An empty string is not the same as NULL, so check for both.
-- Expected: 1 row, customer 3
-- ---------------------------------------------------------------------
SELECT id, name, email
FROM customers
WHERE email IS NULL OR TRIM(email) = '';


-- ---------------------------------------------------------------------
-- CHECK 3: orders with no matching customer (orphan rows)
-- LEFT JOIN keeps every order. If no customer matched, c.id is NULL.
-- Expected: 2 rows, order 105 (customer 99) and order 108 (no customer)
-- ---------------------------------------------------------------------
SELECT o.id AS order_id, o.customer_id
FROM orders o
LEFT JOIN customers c ON c.id = o.customer_id
WHERE c.id IS NULL
ORDER BY o.id;


-- ---------------------------------------------------------------------
-- CHECK 4: status is not one of the allowed values
-- NOT IN skips NULL values, so NULL is checked separately.
-- Expected: 1 row, order 107 with 'shiped'
-- ---------------------------------------------------------------------
SELECT id AS order_id, status
FROM orders
WHERE status IS NULL
   OR status NOT IN ('pending', 'paid', 'shipped', 'cancelled');


-- ---------------------------------------------------------------------
-- CHECK 5: quantity or price that makes no sense
-- Expected: 1 row, item 10 with quantity 0
-- ---------------------------------------------------------------------
SELECT id AS item_id, order_id, quantity, unit_price
FROM order_items
WHERE quantity <= 0 OR unit_price < 0;


-- ---------------------------------------------------------------------
-- CHECK 6: order total does not match its items
-- LEFT JOIN also catches an order that has no items at all.
-- COALESCE turns that missing sum into 0.
-- Expected: 1 row, order 104 (saved 750, items add up to 700)
-- ---------------------------------------------------------------------
SELECT o.id AS order_id,
       o.total AS saved_total,
       ROUND(COALESCE(SUM(i.quantity * i.unit_price), 0), 2) AS items_total
FROM orders o
LEFT JOIN order_items i ON i.order_id = o.id
GROUP BY o.id, o.total
HAVING ROUND(o.total, 2) <> ROUND(COALESCE(SUM(i.quantity * i.unit_price), 0), 2);


-- ---------------------------------------------------------------------
-- CHECK 7: order is paid or shipped, but has no payment row
-- Expected: 1 row, order 106
-- ---------------------------------------------------------------------
SELECT o.id AS order_id, o.status, o.total
FROM orders o
WHERE o.status IN ('paid', 'shipped')
  AND NOT EXISTS (SELECT 1 FROM payments p WHERE p.order_id = o.id);


-- ---------------------------------------------------------------------
-- CHECK 8: dates in the wrong order
-- Expected: 1 row, order 103
-- ---------------------------------------------------------------------
SELECT id AS order_id, ordered_at, shipped_at
FROM orders
WHERE shipped_at < ordered_at;


-- ---------------------------------------------------------------------
-- CHECK 9: status and shipping date disagree
-- A shipped order needs a date. A pending, paid or cancelled one
-- should not have a date in this sample shop.
-- Expected: no rows. This is what a passing check looks like.
-- ---------------------------------------------------------------------
SELECT id AS order_id, status, shipped_at
FROM orders
WHERE (status = 'shipped' AND shipped_at IS NULL)
   OR (status IN ('pending', 'paid', 'cancelled') AND shipped_at IS NOT NULL);


-- ---------------------------------------------------------------------
-- REPORT 10: latest order for each customer
-- ROW_NUMBER gives 1 to the newest order of each customer. The id breaks
-- a tie when two orders have the same date.
-- Useful after placing an order in the UI: is the newest row yours?
-- Expected: customer 1 -> 102, 2 -> 104, 3 -> 107, 4 -> 109, 99 -> 105
-- ---------------------------------------------------------------------
SELECT customer_id, order_id, status, ordered_at
FROM (
  SELECT customer_id, id AS order_id, status, ordered_at,
         ROW_NUMBER() OVER (
           PARTITION BY customer_id
           ORDER BY ordered_at DESC, id DESC
         ) AS row_num
  FROM orders
  WHERE customer_id IS NOT NULL
) ranked
WHERE row_num = 1
ORDER BY customer_id;


-- ---------------------------------------------------------------------
-- REPORT 11: customers with no orders, and the NOT IN trap
-- Both queries look right. Only the second one works here.
-- Order 108 has customer_id NULL. When the list inside NOT IN has a NULL,
-- SQL cannot be sure that 5 is "not in" it, so no row is returned.
-- A check written this way can look like a pass when it is not.
-- ---------------------------------------------------------------------
-- 11a, the trap. Expected: no rows (wrong, Kabir has no orders)
SELECT id, name
FROM customers
WHERE id NOT IN (SELECT customer_id FROM orders);

-- 11b, the safe way. Expected: 1 row, customer 5 (Kabir)
SELECT c.id, c.name
FROM customers c
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id);


-- ---------------------------------------------------------------------
-- SUMMARY 12: checks 1 to 9 in one PASS/FAIL table
-- Each line counts the bad rows; 0 bad rows = PASS.
-- Expected: check 9 is PASS and the other eight are FAIL
-- ---------------------------------------------------------------------
SELECT check_no, check_name, bad_rows,
       CASE WHEN bad_rows = 0 THEN 'PASS' ELSE 'FAIL' END AS result
FROM (
  SELECT 1 AS check_no, 'duplicate emails' AS check_name, COUNT(*) AS bad_rows
  FROM (SELECT LOWER(TRIM(email)) AS email_used
        FROM customers
        WHERE email IS NOT NULL
        GROUP BY LOWER(TRIM(email))
        HAVING COUNT(*) > 1) d
  UNION ALL
  SELECT 2, 'missing email', COUNT(*)
  FROM customers
  WHERE email IS NULL OR TRIM(email) = ''
  UNION ALL
  SELECT 3, 'orders without a customer', COUNT(*)
  FROM orders o LEFT JOIN customers c ON c.id = o.customer_id
  WHERE c.id IS NULL
  UNION ALL
  SELECT 4, 'status not allowed', COUNT(*)
  FROM orders
  WHERE status IS NULL
     OR status NOT IN ('pending', 'paid', 'shipped', 'cancelled')
  UNION ALL
  SELECT 5, 'bad quantity or price', COUNT(*)
  FROM order_items
  WHERE quantity <= 0 OR unit_price < 0
  UNION ALL
  SELECT 6, 'total does not match items', COUNT(*)
  FROM (SELECT o.id
        FROM orders o LEFT JOIN order_items i ON i.order_id = o.id
        GROUP BY o.id, o.total
        HAVING ROUND(o.total, 2) <> ROUND(COALESCE(SUM(i.quantity * i.unit_price), 0), 2)) t
  UNION ALL
  SELECT 7, 'paid or shipped, no payment', COUNT(*)
  FROM orders o
  WHERE o.status IN ('paid', 'shipped')
    AND NOT EXISTS (SELECT 1 FROM payments p WHERE p.order_id = o.id)
  UNION ALL
  SELECT 8, 'shipped before ordered', COUNT(*)
  FROM orders
  WHERE shipped_at < ordered_at
  UNION ALL
  SELECT 9, 'status and ship date disagree', COUNT(*)
  FROM orders
  WHERE (status = 'shipped' AND shipped_at IS NULL)
     OR (status IN ('pending', 'paid', 'cancelled') AND shipped_at IS NOT NULL)
) all_checks
ORDER BY check_no;
