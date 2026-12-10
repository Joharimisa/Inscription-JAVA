-- ============================================================================
-- sql/inscription_temp.sql  (P2)
-- Tables de travail du dossier, dans la base unique « scolarite ».
-- À exécuter après sql/schema.sql.
-- ============================================================================
-- 2. TABLES DE TRAVAIL (identiques au DDL de Schema.java)
-- ----------------------------------------------------------------------------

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
