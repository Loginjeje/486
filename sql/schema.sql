-- Taula de clients
CREATE TABLE IF NOT EXISTS Clients (
	id INTEGER PRIMARY KEY AUTOINCREMENT,
	nom VARCHAR(100) NOT NULL,
	correu VARCHAR(100) UNIQUE NOT NULL
);

-- Taula de productes
CREATE TABLE IF NOT EXISTS Productes (
	id INTEGER PRIMARY KEY AUTOINCREMENT,
	nom VARCHAR(100) NOT NULL,
	preu DECIMAL(10,2) NOT NULL,
	estoc INT NOT NULL
);

-- Taula de comandes
CREATE TABLE IF NOT EXISTS Comandes (
	id INTEGER PRIMARY KEY AUTOINCREMENT,
	client_id INT NOT NULL,
	data TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	total DECIMAL(10,2) DEFAULT 0,
	FOREIGN KEY (client_id) REFERENCES Clients(id)
);

-- Taula de línies de comanda
CREATE TABLE IF NOT EXISTS LiniesComanda (
	id INTEGER PRIMARY KEY AUTOINCREMENT,
	comanda_id INT NOT NULL,
	producte_id INT NOT NULL,
	quantitat INT NOT NULL,
	preuUnitari DECIMAL(10,2) NOT NULL,
	FOREIGN KEY (comanda_id) REFERENCES Comandes(id),
	FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

-- Taula de descomptes (per producte)
CREATE TABLE IF NOT EXISTS Descomptes (
	id INTEGER PRIMARY KEY AUTOINCREMENT,
	producte_id INT NOT NULL,
	tipus TEXT NOT NULL CHECK (tipus IN ('%', '€')),
	valor DECIMAL(10,2) NOT NULL,
	FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

-- Dades de prova (OR IGNORE + id fix = no es dupliquen)
INSERT OR IGNORE INTO Clients (id, nom, correu) VALUES
(1, 'Anna', 'anna@example.com'),
(2, 'Pere', 'pere@example.com');

INSERT OR IGNORE INTO Productes (id, nom, preu, estoc) VALUES
(1, 'Ratolí', 19.99, 20),
(2, 'Teclat', 29.99, 15),
(3, 'Pantalla', 120.00, 10);

INSERT OR IGNORE INTO Descomptes (id, producte_id, tipus, valor) VALUES
(1, 1, '%', 10),
(2, 3, '€', 20);