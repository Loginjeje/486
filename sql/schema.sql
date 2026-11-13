CREATE DATABASE IF NOT EXISTS botiga;
USE botiga;

CREATE TABLE IF NOT EXISTS Clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    correu VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS Productes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    preu DECIMAL(10, 2) NOT NULL,
    estoc INT NOT NULL
);

CREATE TABLE IF NOT EXISTS Comandes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    data TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10, 2) NOT NULL DEFAULT 0,
    FOREIGN KEY (client_id) REFERENCES Clients(id)
);

CREATE TABLE IF NOT EXISTS LiniesComanda (
    id INT AUTO_INCREMENT PRIMARY KEY,
    comanda_id INT NOT NULL,
    producte_id INT NOT NULL,
    quantitat INT NOT NULL,
    preuUnitari DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES Comandes(id),
    FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

CREATE TABLE IF NOT EXISTS Descomptes (
        id INT AUTO_INCREMENT PRIMARY KEY,
        producte_id INT NOT NULL,
        tipus ENUM('%', '€') NOT NULL,
        valor DECIMAL(10, 2) NOT NULL,
        FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

INSERT IGNORE INTO Clients (nom, correu) VALUES
    ('Anna', 'anna@example.com'),
    ('Pere', 'pere@example.com');

INSERT INTO Productes (nom, preu, estoc)
SELECT * FROM (
    SELECT 'Ratolí' AS nom, 19.99 AS preu, 20 AS estoc
    UNION ALL SELECT 'Teclat', 29.99, 15
    UNION ALL SELECT 'Pantalla', 120.00, 10
) AS dades
WHERE NOT EXISTS (SELECT 1 FROM Productes);

INSERT INTO Descomptes (producte_id, tipus, valor)
SELECT 1, '%', 10
WHERE EXISTS (SELECT 1 FROM Productes WHERE id = 1)
    AND NOT EXISTS (SELECT 1 FROM Descomptes WHERE producte_id = 1);

INSERT INTO Descomptes (producte_id, tipus, valor)
SELECT 3, '€', 20
WHERE EXISTS (SELECT 1 FROM Productes WHERE id = 3)
    AND NOT EXISTS (SELECT 1 FROM Descomptes WHERE producte_id = 3);
