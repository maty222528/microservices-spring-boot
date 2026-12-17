-- Crea tres usuarios de PostgreSQL.
-- Crea tres bases de datos independientes.
-- Asigna cada base a su microservicio correspondiente.
CREATE USER user_service WITH PASSWORD 'user_dev_password';
CREATE USER product_service WITH PASSWORD 'product_dev_password';
CREATE USER order_service WITH PASSWORD 'order_dev_password';

CREATE DATABASE userdb OWNER user_service;
CREATE DATABASE productdb OWNER product_service;
CREATE DATABASE orderdb OWNER order_service;
