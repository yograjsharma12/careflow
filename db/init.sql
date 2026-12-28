-- Run once as the MySQL admin user:  mysql -u root -p < db/init.sql
-- (In Windows PowerShell use MySQL Workbench, or cmd, because "<" does not work there.)
-- Each service has its own database and its own user, so none can read another's data.
-- These passwords are for your own laptop only.

CREATE DATABASE core_db  CHARACTER SET utf8mb4;
CREATE DATABASE auth_db  CHARACTER SET utf8mb4;
CREATE DATABASE rules_db CHARACTER SET utf8mb4;

CREATE USER 'core_user'@'localhost'  IDENTIFIED BY 'core_local_only';
CREATE USER 'auth_user'@'localhost'  IDENTIFIED BY 'auth_local_only';
CREATE USER 'rules_user'@'localhost' IDENTIFIED BY 'rules_local_only';

GRANT ALL PRIVILEGES ON core_db.*  TO 'core_user'@'localhost';
GRANT ALL PRIVILEGES ON auth_db.*  TO 'auth_user'@'localhost';
GRANT ALL PRIVILEGES ON rules_db.* TO 'rules_user'@'localhost';
