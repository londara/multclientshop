-- Each product belongs to a shop (seller), with its own name and phone.
-- Products that exist already get the name and phone of the main shop.
ALTER TABLE products
  ADD COLUMN shop_name  text,
  ADD COLUMN shop_phone text;

UPDATE products p
SET shop_name  = s.shop_name,
    shop_phone = s.phone
FROM shop_settings s;
