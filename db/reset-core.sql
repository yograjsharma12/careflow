-- Deletes all care-core data, so the demo starts clean. Stop care-core first.
DROP DATABASE IF EXISTS core_db;
CREATE DATABASE core_db CHARACTER SET utf8mb4;
