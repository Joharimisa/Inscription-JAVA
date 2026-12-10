-- ============================================================================
-- sql/inscription_source.sql  (P1)
-- Tables source + état de connexion, dans la base unique « scolarite ».
-- À exécuter après sql/schema.sql.
-- ============================================================================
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

-- ----------------------------------------------------------------------------
-- État de connexion de l'étudiant (P1)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS espace_etudiant (
    numero_bacc  VARCHAR(50) NOT NULL,
    niveau       VARCHAR(2)  NOT NULL CHECK (niveau IN ('L1','M1')),
    liste_vue    BOOLEAN     NOT NULL DEFAULT FALSE,
    date_creation TIMESTAMP  NOT NULL DEFAULT now(),
    PRIMARY KEY (numero_bacc, niveau)
);
