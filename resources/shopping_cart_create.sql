drop database if exists shopping_cart_db;

create database shopping_cart_db;

use shopping_cart_db;

-- table: user
create table if not exists user (
    id             int not null auto_increment,
    name           varchar(100) not null,
    wallet_balance decimal(12, 2) not null default 0.00,
    role           enum('user', 'admin') not null default 'user',
    password       varchar(255) not null,

    constraint pk_user primary key (id),
    constraint chk_user_wallet check (wallet_balance >= 0)
);

-- table: product
create table if not exists product (
    id       int not null auto_increment,
    name     varchar(200) not null,
    category varchar(100) not null,
    price    decimal(10, 2) not null,
    stock    int not null default 0,

    constraint pk_product primary key (id),
    constraint chk_product_price check (price >= 0),
    constraint chk_product_stock check (stock >= 0)
);

-- table: cart
create table if not exists cart (
    id           int not null auto_increment,
    user_id      int not null,
    total_amount decimal(12, 2) not null default 0.00,

    constraint pk_cart primary key (id),
    constraint uq_cart_user unique (user_id),
    constraint chk_cart_total check (total_amount >= 0)
);

-- table: cart_item
create table if not exists cart_item (
    id         int not null auto_increment,
    cart_id    int not null,
    product_id int not null,
    quantity   int not null default 1,

    constraint pk_cart_item primary key (id),
    constraint uq_cart_item unique (cart_id, product_id),
    constraint chk_cart_qty check (quantity > 0)
);

-- table: bill
create table if not exists bill (
    id           int not null auto_increment,
    user_id      int not null,
    total_amount decimal(12, 2) not null,
    bill_date    datetime not null default current_timestamp,

    constraint pk_bill primary key (id),
    constraint chk_bill_amt check (total_amount >= 0)
);

-- table: bill_item 
create table if not exists bill_item (
    id         int not null auto_increment,
    bill_id    int not null,
    product_id int not null,
    quantity   int not null,
    price      decimal(10, 2) not null,

    constraint pk_bill_item primary key (id),
    constraint chk_billitem_qty check (quantity > 0),
    constraint chk_billitem_pr check (price >= 0)
);
