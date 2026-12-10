-- Sample data for the Simple Banking App.
-- All records are fictional. Login password for every sample customer: password123

USE customer_db;

INSERT INTO customers (id, first_name, last_name, email, phone, address, password_hash) VALUES
    (1, 'Aarav', 'Sharma', 'aarav.sharma@example.com', '9876543210', 'Mumbai', '$2a$10$XlZKMhRmEQlOhwMK4XvijuPdTbsA4iDjRJ7JkFb2dQZRYhs2l2hNi'),
    (2, 'Diya', 'Patel', 'diya.patel@example.com', '9123456780', 'Pune', '$2a$10$XlZKMhRmEQlOhwMK4XvijuPdTbsA4iDjRJ7JkFb2dQZRYhs2l2hNi'),
    (3, 'Rohan', 'Mehta', 'rohan.mehta@example.com', '9988776655', 'Nagpur', '$2a$10$XlZKMhRmEQlOhwMK4XvijuPdTbsA4iDjRJ7JkFb2dQZRYhs2l2hNi');

USE banking_db;

INSERT INTO accounts (id, account_number, customer_id, account_type, balance) VALUES
    (1, 'ACC10000001', 1, 'SAVINGS', 25000.00),
    (2, 'ACC10000002', 1, 'CURRENT', 5000.00),
    (3, 'ACC10000003', 2, 'SAVINGS', 10000.00);

INSERT INTO transactions (id, account_id, type, amount, balance_after) VALUES
    (1, 1, 'DEPOSIT', 500.00, 25500.00),
    (2, 1, 'WITHDRAW', 500.00, 25000.00);
