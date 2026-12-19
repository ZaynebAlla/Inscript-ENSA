-- Inscript'ENSA - TP2 : script de remplacement (NON OFFICIEL)
-- Reconstitue uniquement les elements decrits dans le cahier du TP2 :
-- base inscript_ensa, table module, six modules, compte JDBC local.
-- A utiliser pour les travaux pratiques locaux, puis comparer au script du professeur.

CREATE DATABASE IF NOT EXISTS `inscript_ensa`
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `inscript_ensa`;

CREATE TABLE IF NOT EXISTS `module` (
  `code` CHAR(4) NOT NULL,
  `intitule` VARCHAR(255) NOT NULL,
  `filiere` CHAR(2) NOT NULL,
  `semestre` TINYINT UNSIGNED NOT NULL,
  `places` INT UNSIGNED NOT NULL,
  PRIMARY KEY (`code`),
  CONSTRAINT `chk_module_semestre` CHECK (`semestre` BETWEEN 1 AND 10),
  CONSTRAINT `chk_module_filiere` CHECK (`filiere` IN ('GI', 'GM')),
  CONSTRAINT `chk_module_code` CHECK (`code` REGEXP '^[A-Z][0-9]{3}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO `module` (`code`, `intitule`, `filiere`, `semestre`, `places`) VALUES
('M231', 'Technologie Jakarta EE et frameworks avancés', 'GI', 3, 40),
('M232', 'Bases de données avancées et NoSQL', 'GI', 3, 35),
('M233', 'Réseaux et sécurité', 'GI', 3, 0),
('M241', 'Intelligence artificielle', 'GI', 4, 30),
('M311', 'Mécanique des fluides', 'GM', 3, 25),
('M312', 'Conception assistée par ordinateur', 'GM', 3, 20);

-- Identifiants locaux de test mentionnes par le cahier TP2.
CREATE USER IF NOT EXISTS 'inscript'@'localhost' IDENTIFIED BY 'inscript2026';
ALTER USER 'inscript'@'localhost' IDENTIFIED BY 'inscript2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON `inscript_ensa`.* TO 'inscript'@'localhost';

-- Verification : ces six lignes doivent etre retournees.
SELECT `code`, `intitule`, `filiere`, `semestre`, `places`
FROM `module`
ORDER BY `filiere`, `semestre`, `code`;
