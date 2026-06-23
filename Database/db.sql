-- tao bang product
CREATE TABLE product (
                         product_id SERIAL PRIMARY KEY,
                         product_name VARCHAR(100) NOT NULL UNIQUE,
                         product_price NUMERIC(10,2) NOT NULL CHECK (product_price > 0),
                         product_title VARCHAR(200) NOT NULL,
                         product_created DATE NOT NULL,
                         product_catalog VARCHAR(100) NOT NULL,
                         product_status INT DEFAULT 1 CHECK (product_status IN (0, 1))
);

-- 1. function lay tat ca thong tin
CREATE OR REPLACE FUNCTION get_all_products()
RETURNS TABLE(id INT, name VARCHAR, price NUMERIC, title VARCHAR, created DATE, catalog VARCHAR, status INT) AS $$
BEGIN
RETURN QUERY SELECT product_id, product_name, product_price, product_title, product_created, product_catalog, product_status
    FROM product ORDER BY product_id;
END;
$$ LANGUAGE plpgsql;

-- 2. function kiem tra su ton tai cua danh muc
CREATE OR REPLACE FUNCTION check_catalog_exists(p_catalog VARCHAR)
RETURNS BOOLEAN AS $$
DECLARE
is_exist BOOLEAN;
BEGIN
SELECT EXISTS(SELECT 1 FROM product WHERE product_catalog = p_catalog) INTO is_exist;
RETURN is_exist;
END;
$$ LANGUAGE plpgsql;

-- 3. procedure them moi san pham
CREATE OR REPLACE PROCEDURE add_product(
    p_name VARCHAR, p_price NUMERIC, p_title VARCHAR, p_created DATE, p_catalog VARCHAR, p_status INT
) AS $$
BEGIN
INSERT INTO product (product_name, product_price, product_title, product_created, product_catalog, product_status)
VALUES (p_name, p_price, p_title, p_created, p_catalog, p_status);
END;
$$ LANGUAGE plpgsql;

-- 4. procedure cap nhat san pham
CREATE OR REPLACE PROCEDURE update_product(
    p_id INT, p_name VARCHAR, p_price NUMERIC, p_title VARCHAR, p_created DATE, p_catalog VARCHAR, p_status INT
) AS $$
BEGIN
UPDATE product SET product_name = p_name, product_price = p_price, product_title = p_title,
                   product_created = p_created, product_catalog = p_catalog, product_status = p_status
WHERE product_id = p_id;
END;
$$ LANGUAGE plpgsql;

-- 5. procedure xoa san pham
CREATE OR REPLACE PROCEDURE delete_product(p_id INT) AS $$
BEGIN
DELETE FROM product WHERE product_id = p_id;
END;
$$ LANGUAGE plpgsql;

-- 6. function lay thong tin theo ma
CREATE OR REPLACE FUNCTION get_product_by_id(p_id INT)
RETURNS TABLE(id INT, name VARCHAR, price NUMERIC, title VARCHAR, created DATE, catalog VARCHAR, status INT) AS $$
BEGIN
RETURN QUERY SELECT product_id, product_name, product_price, product_title, product_created, product_catalog, product_status
    FROM product WHERE product_id = p_id;
END;
$$ LANGUAGE plpgsql;

-- 7. function tim kiem tuong doi theo ten
CREATE OR REPLACE FUNCTION search_product_by_name(p_name VARCHAR)
RETURNS TABLE(id INT, name VARCHAR, price NUMERIC, title VARCHAR, created DATE, catalog VARCHAR, status INT) AS $$
BEGIN
RETURN QUERY SELECT product_id, product_name, product_price, product_title, product_created, product_catalog, product_status
    FROM product WHERE product_name ILIKE '%' || p_name || '%';
END;
$$ LANGUAGE plpgsql;

-- 8. function thong ke so luong theo danh muc
CREATE OR REPLACE FUNCTION count_product_by_catalog()
RETURNS TABLE(catalog_name VARCHAR, total_count BIGINT) AS $$
BEGIN
RETURN QUERY SELECT product_catalog, COUNT(*) FROM product GROUP BY product_catalog;
END;
$$ LANGUAGE plpgsql;