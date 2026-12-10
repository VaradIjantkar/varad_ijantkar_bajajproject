-- Customer ids 1, 2 and 3 come from the sample customers in customer-service.
INSERT INTO accounts (id, account_number, customer_id, account_type, balance) VALUES
    (1, 'ACC10000001', 1, 'SAVINGS', 25000.00),
    (2, 'ACC10000002', 1, 'CURRENT', 5000.00),
    (3, 'ACC10000003', 2, 'SAVINGS', 10000.00);
