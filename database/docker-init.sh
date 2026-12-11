#!/bin/bash
# Creates the two databases and the service users on the first start of the
# MySQL container. Tables and sample rows are created by Flyway afterwards.

set -e

mysql --protocol=socket -uroot -p"${MYSQL_ROOT_PASSWORD}" <<-EOSQL
    CREATE DATABASE IF NOT EXISTS customer_db;
    CREATE DATABASE IF NOT EXISTS banking_db;

    CREATE USER IF NOT EXISTS 'customer_service'@'%' IDENTIFIED BY '${CUSTOMER_SERVICE_PASSWORD}';
    CREATE USER IF NOT EXISTS 'banking_service'@'%' IDENTIFIED BY '${BANKING_SERVICE_PASSWORD}';

    GRANT ALL PRIVILEGES ON customer_db.* TO 'customer_service'@'%';
    GRANT ALL PRIVILEGES ON banking_db.* TO 'banking_service'@'%';
    FLUSH PRIVILEGES;
EOSQL

echo "customer_db and banking_db are ready"
