CREATE DATABASE microfinance CHARACTER SET utf8mb4;
USE microfinance;

CREATE TABLE utilisateur (
  identifiant VARCHAR(30) PRIMARY KEY,
  mot_de_passe CHAR(64) NOT NULL,
  nom VARCHAR(60) NOT NULL,
  role ENUM('AGENT','RESPONSABLE') NOT NULL
);

CREATE TABLE client (
  numero VARCHAR(20) PRIMARY KEY,
  nom VARCHAR(60) NOT NULL,
  prenom VARCHAR(60) NOT NULL,
  telephone VARCHAR(20) NOT NULL,
  adresse VARCHAR(120),
  type_piece ENUM('CNIB','PASSEPORT') NOT NULL,
  numero_piece VARCHAR(30) NOT NULL
);

CREATE TABLE compte (
  numero VARCHAR(20) PRIMARY KEY,
  numero_client VARCHAR(20) NOT NULL,
  type ENUM('EPARGNE','COURANT') NOT NULL,
  date_ouverture DATE NOT NULL,
  solde BIGINT NOT NULL DEFAULT 0,
  UNIQUE (numero_client, type),
  FOREIGN KEY (numero_client) REFERENCES client(numero)
);

CREATE TABLE operation (
  reference VARCHAR(40) PRIMARY KEY,
  type ENUM('DEPOT','RETRAIT','VIREMENT') NOT NULL,
  date_operation DATETIME NOT NULL,
  montant BIGINT NOT NULL,
  compte_source VARCHAR(20) NOT NULL,
  compte_destination VARCHAR(20),
  identifiant VARCHAR(30) NOT NULL,
  FOREIGN KEY (compte_source) REFERENCES compte(numero),
  FOREIGN KEY (compte_destination) REFERENCES compte(numero),
  FOREIGN KEY (identifiant) REFERENCES utilisateur(identifiant)
);

CREATE TABLE parametres (
  id INT PRIMARY KEY,
  decouvert_max BIGINT NOT NULL,
  taux_interet DOUBLE NOT NULL
);

INSERT INTO parametres VALUES (1, 50000, 0.05);
INSERT INTO utilisateur VALUES
  ('agent', SHA2('agent123',256), 'Agent test', 'AGENT'),
  ('chef', SHA2('chef123',256), 'Responsable test', 'RESPONSABLE');