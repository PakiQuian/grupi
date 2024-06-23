-- DELETE FROM categories;
-- DELETE FROM companies;
-- DELETE FROM documents;
-- DELETE FROM locations;
-- DELETE FROM pools;
-- DELETE FROM products;
-- DELETE FROM reports;
-- DELETE FROM requests;
-- DELETE FROM reviews;
-- DELETE FROM users;

-- Insert default categories if they do not exist
INSERT INTO categories(id, name, icon_name)
VALUES  (1, 'category1', 'icon1'),
        (2, 'category2', 'icon2'),
        (3, 'category3', 'icon3');

-- Insert default locations if they do not exist
INSERT INTO locations(id, name)
VALUES  (1, 'location1'),
        (2, 'location2'),
        (3, 'location3');

-- Insert default images if they do not exist
INSERT INTO documents(id, bytes, filetype, name)
VALUES  (1, '1111', 'image/png', 'image1'),
        (2, '2222', 'image/png', 'image2'),
        (3, '3333', 'image/png', 'image3'),
        (4, '4444', 'image/png', 'image4'),
        (5, '5555', 'image/png', 'image5'),
        (6, '6666', 'image/png', 'image6');

INSERT INTO users(id, email, password, first_name, last_name, location_id, token, validated, admin, block_level, blocked_until)
VALUES  (1, 'user1@email.com', 'password1', 'user1', 'user1', 1, 'a', TRUE, FALSE, 0, NULL),
        (2, 'user2@email.com', 'password2', 'user2', 'user2', 2, 'b', TRUE, FALSE, 0, NULL),
        (3, 'user3@email.com', 'password3', 'user3', 'user3', 3, 'c', TRUE, FALSE, 0, NULL),
        (4, 'user4@email.com', 'password4', 'user4', 'user4', 1, 'd', TRUE, FALSE, 0, NULL),
        (5, 'user5@email.com', 'password5', 'user5', 'user5', 2, 'e', FALSE, FALSE, 0, NULL),
        (6, 'user6@email.com', 'password6', 'user6', 'user6', 3, 'f', TRUE, TRUE, 0, NULL);

-- Insert default companies if they do not exist
INSERT INTO companies(id, name, address, email, phone, validated, owner_id, document_id, cbu)
VALUES  (1, 'company1', 'address1', 'company1@email.com', 'phone1', TRUE, 1, 1, 'cbu1'),
        (2, 'company2', 'address2', 'company2@email.com', 'phone2', FALSE, 2, 2, 'cbu2');

-- Insert default products if they do not exist
INSERT INTO products(id, name, description, price, company_id, document_id, category_id, active)
VALUES  (1, 'product1', 'description1', 100, 1, 3, 1, TRUE),
        (2, 'product2', 'description2', 200, 1, 3, 2, TRUE),
        (3, 'product3', 'description3', 300, 1, 3, 3, FALSE);

-- Insert default pools if they do not exist
INSERT INTO pools(id, min_quantity, product_id, location_id, status, created_at, down_payment, price)
VALUES  (1, 100, 1, 1, 0, current_timestamp, 0, 100),
        (2, 100, 1, 1, 1, current_timestamp, 5, 200),
        (3, 100, 1, 1, 4, current_timestamp, 10, 300);

-- Insert default requests if they do not exist
INSERT INTO requests(id, quantity, user_id, pool_id, status, down_payment_document_id, final_payment_document_id)
VALUES  (1, 10, 3, 3, 3, 3, 4),
        (2, 10, 4, 3, 3, 5, 6),
        (3, 10, 3, 2, 1, 3, NULL),
        (4, 10, 4, 2, 1, 5, NULL),
        (5, 10, 3, 1, 0, NULL, NULL),
        (6, 10, 4, 1, 0, NULL, NULL);

-- Insert default reports if they do not exist
INSERT INTO reports(id, description, created_at, user_reported, company_id, user_id)
VALUES  (1, 'description1', current_timestamp, TRUE, 1, 3),
        (2, 'description2', current_timestamp, TRUE, 1, 4);

-- Insert default reviews if they do not exist
INSERT INTO reviews(id, description, rating, product_id, reviewer_id, created_at)
VALUES  (1, 'description1', 5, 3, 3, current_timestamp),
        (2, 'description2', 4, 3, 4, current_timestamp);