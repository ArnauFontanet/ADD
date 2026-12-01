-- 00_admin.sql  ->  L'executa UN COP l'administrador (root) al MySQL Workbench.
-- Prepara la base de dades 'nba' i dona permisos a l'usuari de classe.

CREATE DATABASE IF NOT EXISTS nba
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- '%' = des de qualsevol maquina de la xarxa.
CREATE USER IF NOT EXISTS 'alumne'@'%' IDENTIFIED BY '123456';

-- Tots els permisos, pero NOMES sobre la BD nba.
-- Inclou CREATE ROUTINE i EXECUTE, que calen per al procediment sp_classificacio.
GRANT ALL PRIVILEGES ON nba.* TO 'alumne'@'%';
