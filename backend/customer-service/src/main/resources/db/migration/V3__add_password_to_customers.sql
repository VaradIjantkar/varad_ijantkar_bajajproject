ALTER TABLE customers ADD COLUMN password_hash VARCHAR(100) NULL AFTER address;

-- Every sample customer can log in with the password: password123
UPDATE customers
SET password_hash = '$2a$10$XlZKMhRmEQlOhwMK4XvijuPdTbsA4iDjRJ7JkFb2dQZRYhs2l2hNi';
