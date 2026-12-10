-- ============================================================================
-- sql/inscription_donnees_test.sql  (P1)
-- Jeu de données de démonstration (base unique « scolarite »).
-- ============================================================================
-- ============================================================================
-- 03_donnees_test.sql
-- Jeu de données de démonstration / recette (base scolarite).
--
-- À exécuter APRÈS 01_base_temporaire.sql.
-- Vide les tables de travail puis recharge les candidats de test.
--
-- Exécution (psql) :
--   psql -U postgres -h 127.0.0.1 -f sql/inscription_donnees_test.sql
--
-- Comptes de test :
--   TEST-L1-001 : 2 filières admises (Informatique, Physique)
--   TEST-L1-002 : 1 admise (Physique) + 1 non admise (Chimie)
--   TEST-L1-003 : admise en Chimie, mineure (née en 2010)
--   TEST-M1-001 : admise en Chimie (M1, avec licence)
--   INCONNU-999 : aucune candidature
-- ============================================================================


TRUNCATE liste_admis, preinscrits_l1, preinscrits_m1,
         temp_l1, temp_m1, temp_pieces, temp_corrections, espace_etudiant
    RESTART IDENTITY CASCADE;

INSERT INTO liste_admis (numero_bacc, niveau, nom, prenom, mention, parcours, admis) VALUES
('TEST-L1-001','L1','RAKOTO','Andry','Informatique','Informatique générale',TRUE),
('TEST-L1-001','L1','RAKOTO','Andry','Physique','Physique fondamentale',TRUE),
('TEST-L1-002','L1','RAZAFY','Hanta','Physique','Physique fondamentale',TRUE),
('TEST-L1-002','L1','RAZAFY','Hanta','Chimie','Chimie analytique',FALSE),
('TEST-L1-003','L1','RANDRIA','Toky','Chimie','Chimie analytique',TRUE),
('TEST-M1-001','M1','RANDRIA','Miora','Chimie','Chimie analytique',TRUE);

INSERT INTO preinscrits_l1
(numero_bacc, nom, prenom, date_naissance, sexe, mention, parcours, annee_univ,
 adresse, cin, email, telephone, annee_bacc) VALUES
('TEST-L1-001','RAKOTO','Andry','2005-03-12','Masculin','Informatique','Informatique générale',
 '2026-2027','Lot 12 Antananarivo','101 234 567 890','andry@exemple.mg','034 00 000 01',2025),
('TEST-L1-002','RAZAFY','Hanta','2005-07-05','F','Physique','Physique fondamentale',
 '2026-2027',NULL,NULL,NULL,NULL,2025),
('TEST-L1-003','RANDRIA','Toky','2010-05-12','Feminin','Chimie','Chimie analytique',
 '2026-2027','Lot 8 Antananarivo',NULL,'toky@exemple.mg','034 00 000 04',2025);

INSERT INTO preinscrits_m1
(numero_bacc, nom, prenom, date_naissance, sexe, mention, parcours, annee_univ,
 adresse, cin, email, telephone, annee_bacc, licence, annee_licence) VALUES
('TEST-M1-001','RANDRIA','Miora','2000-11-21','Feminin','Chimie','Chimie analytique',
 '2026-2027','Lot 5 Toamasina',NULL,'miora@exemple.mg','034 00 000 03',2018,
 'Licence en Chimie',2021);
