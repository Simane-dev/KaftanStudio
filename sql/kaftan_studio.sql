CREATE DATABASE IF NOT EXISTS kaftan_studio CHARACTER SET utf8mb4;
USE kaftan_studio;

CREATE TABLE IF NOT EXISTS caftan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  couleur VARCHAR(50) NOT NULL,
  taille VARCHAR(10) NOT NULL,
  prix_jour DECIMAL(10,2) NOT NULL,
  image VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS client (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  telephone VARCHAR(20) NOT NULL,
  email VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS reservation (
  id INT AUTO_INCREMENT PRIMARY KEY,
  client_id INT NOT NULL,
  caftan_id INT NOT NULL,
  date_debut DATE NOT NULL,
  date_fin DATE NOT NULL,
  prix_total DECIMAL(10,2) NOT NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'CONFIRMEE',
  FOREIGN KEY (client_id) REFERENCES client(id),
  FOREIGN KEY (caftan_id) REFERENCES caftan(id)
);

-- Données de test
INSERT INTO caftan(nom,couleur,taille,prix_jour,image) VALUES
('Caftan Royal','Vert','M',800,NULL),
('Caftan Fès','Doré','L',1000,NULL),
('Caftan Marrakech','Beige','S',650,NULL);
INSERT INTO client(nom,telephone,email) VALUES
('Salma Benali','0612345678','salma@mail.com'),
('Imane Alaoui','0698765432','imane@mail.com');
