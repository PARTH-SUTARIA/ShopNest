alter table cart
add constraint fk_cart_user
foreign key (user_id) references user(id)
on delete cascade;

alter table cart_item
add constraint fk_cart_item_cart
foreign key (cart_id) references cart(id)
on delete cascade;

alter table cart_item
add constraint fk_cart_item_product
foreign key (product_id) references product(id)
on delete cascade;

alter table bill
add constraint fk_bill_user
foreign key (user_id) references user(id)
on delete cascade;

alter table bill_item
add constraint fk_billitem_bill
foreign key (bill_id) references bill(id)
on delete cascade;

alter table bill_item
add constraint fk_billitem_prod
foreign key (product_id) references product(id)
on delete restrict;