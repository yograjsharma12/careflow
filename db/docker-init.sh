#!/bin/bash
# The Docker version of init.sql. MySQL runs it once, the first time it starts.
# The passwords come from .env.
mysql -u root -p"$MYSQL_ROOT_PASSWORD" <<SQL
CREATE DATABASE core_db  CHARACTER SET utf8mb4;
CREATE DATABASE auth_db  CHARACTER SET utf8mb4;
CREATE DATABASE rules_db CHARACTER SET utf8mb4;

CREATE USER 'core_user'@'%'  IDENTIFIED BY '$CORE_DB_PASSWORD';
CREATE USER 'auth_user'@'%'  IDENTIFIED BY '$AUTH_DB_PASSWORD';
CREATE USER 'rules_user'@'%' IDENTIFIED BY '$RULES_DB_PASSWORD';

GRANT ALL PRIVILEGES ON core_db.*  TO 'core_user'@'%';
GRANT ALL PRIVILEGES ON auth_db.*  TO 'auth_user'@'%';
GRANT ALL PRIVILEGES ON rules_db.* TO 'rules_user'@'%';
SQL
