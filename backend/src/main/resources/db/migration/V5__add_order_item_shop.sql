-- Each order line keeps the shop name it was sold with, so old orders never change.
ALTER TABLE order_items ADD COLUMN shop_name text;

UPDATE order_items oi
SET shop_name = p.shop_name
FROM product_variants v
JOIN products p ON p.id = v.product_id
WHERE v.id = oi.variant_id;
