-- ============================================================================
-- sql/inscription_officiel.sql  (P3)
-- Tables officielles des inscrits, dans la base unique « scolarite ».
-- À exécuter après sql/schema.sql.
-- ============================================================================
-- ============================================================================
-- 02_base_officielle.sql
-- Base officielle de la scolarité : scolarite
--
-- Contient :
--   - inscrits_l1 / inscrits_m1 : inscrits définitifs (une ligne par étudiant).
--     Le numéro d'inscription est GÉNÉRÉ automatiquement par PostgreSQL :
--        L1 : UAO0001-2027L1
--        M1 : UAO0001-2027M1
--   - pieces_inscrits : copie des pièces justificatives d'un dossier soumis
--     (créée aussi automatiquement par l'application, via Schema.java).
--
-- Exécution (psql) :
--   psql -U postgres -h 127.0.0.1 -f sql/inscription_officiel.sql
-- ============================================================================




-- ----------------------------------------------------------------------------
-- INSCRITS L1
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inscrits_l1 (
    id SERIAL PRIMARY KEY,
    numero_inscription VARCHAR(30)
        GENERATED ALWAYS AS ('UAO' || LPAD(id::TEXT, 4, '0') || '-2027L1') STORED UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(150) NOT NULL,
    date_naissance DATE NOT NULL,
    sexe VARCHAR(10) CHECK (sexe IN ('Masculin', 'Feminin')),
    niveau VARCHAR(10) NOT NULL DEFAULT 'L1' CHECK (niveau = 'L1'),
    mention VARCHAR(100) NOT NULL,
    parcours VARCHAR(150) NOT NULL,
    annee_univ VARCHAR(9) NOT NULL,
    adresse TEXT,
    cin VARCHAR(20),
    email VARCHAR(150),
    telephone VARCHAR(20),
    numero_bacc VARCHAR(50),
    annee_bacc SMALLINT CHECK (annee_bacc BETWEEN 1950 AND 2100),
    statut_inscription VARCHAR(30)
        CHECK (statut_inscription IN ('Inscrit', 'En attente', 'Annule', 'Transfere'))
);

-- ----------------------------------------------------------------------------
-- INSCRITS M1 (mêmes champs + diplôme de licence)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inscrits_m1 (
    id SERIAL PRIMARY KEY,
    numero_inscription VARCHAR(30)
        GENERATED ALWAYS AS ('UAO' || LPAD(id::TEXT, 4, '0') || '-2027M1') STORED UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(150) NOT NULL,
    date_naissance DATE NOT NULL,
    sexe VARCHAR(10) CHECK (sexe IN ('Masculin', 'Feminin')),
    niveau VARCHAR(10) NOT NULL DEFAULT 'M1' CHECK (niveau = 'M1'),
    mention VARCHAR(100) NOT NULL,
    parcours VARCHAR(150) NOT NULL,
    annee_univ VARCHAR(9) NOT NULL,
    adresse TEXT,
    cin VARCHAR(20),
    email VARCHAR(150),
    telephone VARCHAR(20),
    numero_bacc VARCHAR(50),
    annee_bacc SMALLINT CHECK (annee_bacc BETWEEN 1950 AND 2100),
    licence VARCHAR(150) NOT NULL,
    annee_licence SMALLINT CHECK (annee_licence BETWEEN 1950 AND 2100),
    statut_inscription VARCHAR(30)
        CHECK (statut_inscription IN ('Inscrit', 'En attente', 'Annule', 'Transfere'))
);

-- ----------------------------------------------------------------------------
-- PIÈCES DES INSCRITS (copie au moment de la soumission)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pieces_inscrits (
    id SERIAL PRIMARY KEY,
    niveau VARCHAR(2) NOT NULL CHECK (niveau IN ('L1','M1')),
    numero_inscription VARCHAR(30) NOT NULL,
    code_piece VARCHAR(40) NOT NULL,
    nom_fichier VARCHAR(255) NOT NULL,
    type_mime VARCHAR(100) NOT NULL,
    taille INTEGER NOT NULL,
    contenu BYTEA NOT NULL,
    date_depot TIMESTAMP NOT NULL,
    UNIQUE (niveau, numero_inscription, code_piece)
);

-- ----------------------------------------------------------------------------
-- INDEX UTILES
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_inscrits_l1_bacc ON inscrits_l1 (numero_bacc);
CREATE INDEX IF NOT EXISTS idx_inscrits_m1_bacc ON inscrits_m1 (numero_bacc);
CREATE INDEX IF NOT EXISTS idx_pieces_inscrits_numero ON pieces_inscrits (niveau, numero_inscription);
