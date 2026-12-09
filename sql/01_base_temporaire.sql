-- ============================================================================
-- 01_base_temporaire.sql
-- Base de travail de la section « Inscription » : inscriptions_temp
--
-- Contient :
--   1. les tables SOURCE fournies par la Faculté (hypothèse à adapter) :
--        - liste_admis       : candidats admis par filière
--        - preinscrits_l1    : données de préinscription L1
--        - preinscrits_m1    : données de préinscription M1 (avec licence)
--   2. les tables de TRAVAIL du formulaire (créées aussi automatiquement
--      par l'application au démarrage, via Schema.java) :
--        - espace_etudiant   : état de la connexion (liste des non-admis vue)
--        - temp_l1 / temp_m1 : dossiers en cours de constitution
--        - temp_pieces       : pièces justificatives déposées
--        - temp_corrections  : journal des corrections demandées
--
-- Exécution (psql) :
--   psql -U postgres -h 127.0.0.1 -f sql/01_base_temporaire.sql
-- ============================================================================

\set ON_ERROR_STOP on

SELECT 'CREATE DATABASE inscriptions_temp'
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'inscriptions_temp')\gexec

\connect inscriptions_temp

-- ----------------------------------------------------------------------------
-- 1. TABLES SOURCE (fournies par la Faculté — contrat à adapter si besoin)
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS liste_admis (
    numero_bacc VARCHAR(50)  NOT NULL,
    niveau      VARCHAR(2)   NOT NULL CHECK (niveau IN ('L1','M1')),
    nom         VARCHAR(100),
    prenom      VARCHAR(150),
    mention     VARCHAR(100) NOT NULL,
    parcours    VARCHAR(150) NOT NULL,
    admis       BOOLEAN      NOT NULL,
    PRIMARY KEY (numero_bacc, niveau, mention, parcours)
);

CREATE TABLE IF NOT EXISTS preinscrits_l1 (
    numero_bacc   VARCHAR(50) PRIMARY KEY,
    nom           VARCHAR(100),
    prenom        VARCHAR(150),
    date_naissance DATE,
    sexe          VARCHAR(10),
    mention       VARCHAR(100),
    parcours      VARCHAR(150),
    annee_univ    VARCHAR(9),
    adresse       TEXT,
    cin           VARCHAR(20),
    email         VARCHAR(150),
    telephone     VARCHAR(20),
    annee_bacc    SMALLINT
);

CREATE TABLE IF NOT EXISTS preinscrits_m1 (
    numero_bacc   VARCHAR(50) PRIMARY KEY,
    nom           VARCHAR(100),
    prenom        VARCHAR(150),
    date_naissance DATE,
    sexe          VARCHAR(10),
    mention       VARCHAR(100),
    parcours      VARCHAR(150),
    annee_univ    VARCHAR(9),
    adresse       TEXT,
    cin           VARCHAR(20),
    email         VARCHAR(150),
    telephone     VARCHAR(20),
    annee_bacc    SMALLINT,
    licence       VARCHAR(150),
    annee_licence SMALLINT
);

-- ----------------------------------------------------------------------------
-- 2. TABLES DE TRAVAIL (identiques au DDL de Schema.java)
-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS espace_etudiant (
    numero_bacc  VARCHAR(50) NOT NULL,
    niveau       VARCHAR(2)  NOT NULL CHECK (niveau IN ('L1','M1')),
    liste_vue    BOOLEAN     NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP  NOT NULL DEFAULT now(),
    PRIMARY KEY (numero_bacc, niveau)
);

CREATE TABLE IF NOT EXISTS temp_l1 (
    id SERIAL PRIMARY KEY,
    numero_bacc VARCHAR(50) NOT NULL,
    niveau VARCHAR(10) NOT NULL,
    mention VARCHAR(100) NOT NULL,
    parcours VARCHAR(150) NOT NULL,
    nom VARCHAR(100), prenom VARCHAR(150), date_naissance DATE, sexe VARCHAR(10),
    annee_univ VARCHAR(9), adresse TEXT, cin VARCHAR(20), email VARCHAR(150),
    telephone VARCHAR(20), annee_bacc SMALLINT,
    statut_inscription VARCHAR(30) NOT NULL DEFAULT 'En attente',
    infos_confirmees BOOLEAN NOT NULL DEFAULT FALSE,
    sans_cin BOOLEAN NOT NULL DEFAULT FALSE,
    soumis BOOLEAN NOT NULL DEFAULT FALSE,
    numero_inscription VARCHAR(30),
    date_creation TIMESTAMP NOT NULL DEFAULT now(),
    date_maj TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (numero_bacc, mention, parcours)
);

CREATE TABLE IF NOT EXISTS temp_m1 (
    id SERIAL PRIMARY KEY,
    numero_bacc VARCHAR(50) NOT NULL,
    niveau VARCHAR(10) NOT NULL,
    mention VARCHAR(100) NOT NULL,
    parcours VARCHAR(150) NOT NULL,
    nom VARCHAR(100), prenom VARCHAR(150), date_naissance DATE, sexe VARCHAR(10),
    annee_univ VARCHAR(9), adresse TEXT, cin VARCHAR(20), email VARCHAR(150),
    telephone VARCHAR(20), annee_bacc SMALLINT,
    licence VARCHAR(150), annee_licence SMALLINT,
    statut_inscription VARCHAR(30) NOT NULL DEFAULT 'En attente',
    infos_confirmees BOOLEAN NOT NULL DEFAULT FALSE,
    sans_cin BOOLEAN NOT NULL DEFAULT FALSE,
    soumis BOOLEAN NOT NULL DEFAULT FALSE,
    numero_inscription VARCHAR(30),
    date_creation TIMESTAMP NOT NULL DEFAULT now(),
    date_maj TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (numero_bacc, mention, parcours)
);

CREATE TABLE IF NOT EXISTS temp_pieces (
    niveau VARCHAR(2) NOT NULL,
    dossier_id INTEGER NOT NULL,
    code_piece VARCHAR(40) NOT NULL,
    nom_fichier VARCHAR(255) NOT NULL,
    type_mime VARCHAR(100) NOT NULL,
    taille INTEGER NOT NULL,
    contenu BYTEA NOT NULL,
    date_depot TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (niveau, dossier_id, code_piece)
);

CREATE TABLE IF NOT EXISTS temp_corrections (
    id SERIAL PRIMARY KEY,
    niveau VARCHAR(2) NOT NULL,
    dossier_id INTEGER NOT NULL,
    champ VARCHAR(40) NOT NULL,
    ancienne_valeur TEXT,
    nouvelle_valeur TEXT,
    motif TEXT,
    statut VARCHAR(20) NOT NULL DEFAULT 'En attente',
    date_demande TIMESTAMP NOT NULL DEFAULT now()
);

-- ----------------------------------------------------------------------------
-- 3. INDEX UTILES
-- ----------------------------------------------------------------------------

CREATE INDEX IF NOT EXISTS idx_temp_l1_bacc ON temp_l1 (numero_bacc);
CREATE INDEX IF NOT EXISTS idx_temp_m1_bacc ON temp_m1 (numero_bacc);
CREATE INDEX IF NOT EXISTS idx_temp_corrections_dossier ON temp_corrections (niveau, dossier_id);
