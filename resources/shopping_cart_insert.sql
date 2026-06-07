-- users
insert into user (id, name, wallet_balance, role, password) values
(1, 'admin', 0.00, 'admin','admin'),
(2, 'alice', 5000.00, 'user','alice'),
(3, 'bob',   3500.00, 'user','bob'),
(4, 'carol',  800.00, 'user','carol');

-- products
insert into product (id, name, category, price, stock) values
(1, 'wireless mouse', 'electronics', 799.00, 50),
(2, 'mechanical keyboard', 'electronics', 2499.00, 30),
(3, 'usb-c hub 7-in-1', 'electronics', 1299.00, 40),
(4, 'noise cancelling headphones', 'electronics', 4999.00, 20),
(5, 'running shoes', 'footwear', 2999.00, 60),
(6, 'canvas sneakers', 'footwear', 1499.00, 80),
(7, 'leather wallet', 'accessories', 599.00, 100),
(8, 'stainless steel bottle', 'kitchen', 799.00, 70),
(9, 'yoga mat', 'fitness', 999.00, 45),
(10, 'protein powder 1kg', 'fitness', 1899.00, 35);

-- carts
insert into cart (id, user_id, total_amount) values
(1, 1, 0.00),
(2, 2, 1598.00),
(3, 3, 2499.00),
(4, 4, 0.00);

-- cart items
insert into cart_item (id, cart_id, product_id, quantity) values
(1, 2, 1, 2),
(2, 3, 2, 1);

-- bill
insert into bill (id, user_id, total_amount, bill_date) values
(1, 2, 1598.00, now());

-- bill items
insert into bill_item (id, bill_id, product_id, quantity, price) values
(1, 1, 1, 2, 799.00);