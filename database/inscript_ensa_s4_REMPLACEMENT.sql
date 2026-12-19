-- FICHIER DE RECONSTITUTION PEDAGOGIQUE, PAS LE SCRIPT OFFICIEL DU PROFESSEUR.
-- ATTENTION : detruit la base inscript_ensa actuelle. Sauvegardez-la avant execution.
DROP DATABASE IF EXISTS inscript_ensa;
CREATE DATABASE inscript_ensa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inscript_ensa;

CREATE TABLE module (
    code VARCHAR(4) PRIMARY KEY,
    intitule VARCHAR(255) NOT NULL,
    filiere VARCHAR(2) NOT NULL,
    semestre INT NOT NULL,
    places INT NOT NULL,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT chk_semestre CHECK (semestre BETWEEN 1 AND 10),
    CONSTRAINT chk_places CHECK (places >= 0)
) ENGINE=InnoDB;

CREATE TABLE etudiant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    cne VARCHAR(30) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    filiere VARCHAR(2) NOT NULL,
    mot_de_passe VARCHAR(100) NOT NULL DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE inscription (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    etudiant_id BIGINT NOT NULL,
    module_code VARCHAR(4) NOT NULL,
    date_inscription DATE NOT NULL,
    CONSTRAINT uq_inscription UNIQUE (etudiant_id,module_code),
    CONSTRAINT fk_insc_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiant(id),
    CONSTRAINT fk_insc_module FOREIGN KEY (module_code) REFERENCES module(code)
) ENGINE=InnoDB;

INSERT INTO module(code,intitule,filiere,semestre,places,version) VALUES
('M231','Technologie Jakarta EE et frameworks avancés','GI',3,40,0),
('M232','Bases de données avancées et NoSQL','GI',3,35,0),
('M233','Réseaux et sécurité','GI',3,0,0),
('M241','Intelligence artificielle','GI',4,30,0),
('M311','Mécanique des fluides','GM',3,25,0),
('M312','Conception assistée par ordinateur','GM',3,20,0);

-- Comptes purement pedagogiques (TP3), mots de passe en clair comme le cahier.
INSERT INTO etudiant(cne,nom,prenom,filiere,mot_de_passe) VALUES
('D130000101','Alaoui','Salma','GI','salma2026'),
('D130000102','Bennani','Ahmed','GM','ahmed2026'),
('D130000103','El Idrissi','Youssef','GI','youssef2026'),
('D130000104','Tazi','Hajar','GI','hajar2026');

-- Les trois inscriptions initiales du TP3 indiquees dans le cahier.
INSERT INTO inscription(etudiant_id,module_code,date_inscription)
SELECT id,'M231',CURRENT_DATE() FROM etudiant WHERE cne='D130000103';
INSERT INTO inscription(etudiant_id,module_code,date_inscription)
SELECT id,'M232',CURRENT_DATE() FROM etudiant WHERE cne='D130000103';
INSERT INTO inscription(etudiant_id,module_code,date_inscription)
SELECT id,'M233',CURRENT_DATE() FROM etudiant WHERE cne='D130000104';

CREATE USER IF NOT EXISTS 'inscript'@'localhost' IDENTIFIED BY 'inscript2026';
ALTER USER 'inscript'@'localhost' IDENTIFIED BY 'inscript2026';
GRANT SELECT,INSERT,UPDATE,DELETE ON inscript_ensa.* TO 'inscript'@'localhost';
SELECT 'module' AS nom, COUNT(*) AS total FROM module
UNION ALL SELECT 'etudiant',COUNT(*) FROM etudiant
UNION ALL SELECT 'inscription',COUNT(*) FROM inscription;
