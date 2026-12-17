-- Who created and last changed each row, and when.
-- An empty author means a customer (a new order) or the system (the first admin).
ALTER TABLE categories       ADD COLUMN created_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE product_variants ADD COLUMN created_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE product_images   ADD COLUMN created_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE delivery_slots   ADD COLUMN created_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE shop_settings    ADD COLUMN created_at timestamptz NOT NULL DEFAULT now();

ALTER TABLE categories       ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE product_variants ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE product_images   ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE delivery_slots   ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE products         ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE orders           ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE customers        ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();
ALTER TABLE admin_users      ADD COLUMN updated_at timestamptz NOT NULL DEFAULT now();

ALTER TABLE categories       ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);
ALTER TABLE products         ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);
ALTER TABLE product_variants ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);
ALTER TABLE product_images   ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);
ALTER TABLE delivery_slots   ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);
ALTER TABLE shop_settings    ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);
ALTER TABLE orders           ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);
ALTER TABLE admin_users      ADD COLUMN created_by bigint REFERENCES admin_users (id), ADD COLUMN updated_by bigint REFERENCES admin_users (id);

-- These rows never change, so they only need the author
ALTER TABLE order_history    ADD COLUMN created_by bigint REFERENCES admin_users (id);
ALTER TABLE stock_movements  ADD COLUMN created_by bigint REFERENCES admin_users (id);
