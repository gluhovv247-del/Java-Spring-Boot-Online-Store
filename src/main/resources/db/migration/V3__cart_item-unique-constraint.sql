ALTER TABLE cart_items
DROP CONSTRAINT uk_cart_items_product_id;

ALTER TABLE cart_items
    ADD CONSTRAINT uk_cart_items_cart_product
        UNIQUE (cart_id, product_id);