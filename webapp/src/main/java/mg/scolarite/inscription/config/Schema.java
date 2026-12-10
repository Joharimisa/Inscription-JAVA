package mg.scolarite.inscription.config;

import java.util.Arrays;
import java.util.List;

public final class Schema {
    private Schema() {}

    private static final String DEBUT = "id SERIAL PRIMARY KEY, numero_bacc VARCHAR(50) NOT NULL, "
        + "niveau VARCHAR(10) NOT NULL, mention VARCHAR(100) NOT NULL, parcours VARCHAR(150) NOT NULL, ";
    private static final String CHAMPS = "nom VARCHAR(100), prenom VARCHAR(150), date_naissance DATE, sexe VARCHAR(10), "
        + "annee_univ VARCHAR(9), adresse TEXT, cin VARCHAR(20), email VARCHAR(150), telephone VARCHAR(20), annee_bacc SMALLINT, ";
    private static final String FIN = "statut_inscription VARCHAR(30) NOT NULL DEFAULT 'En attente', "
        + "infos_confirmees BOOLEAN NOT NULL DEFAULT FALSE, sans_cin BOOLEAN NOT NULL DEFAULT FALSE, "
        + "soumis BOOLEAN NOT NULL DEFAULT FALSE, numero_inscription VARCHAR(30), "
        + "date_creation TIMESTAMP NOT NULL DEFAULT now(), date_maj TIMESTAMP NOT NULL DEFAULT now(), "
        + "UNIQUE (numero_bacc, mention, parcours)";

    public static List<String> ddlTemp() {
        return Arrays.asList(
            "CREATE TABLE IF NOT EXISTS " + Sql.ESPACE + " (numero_bacc VARCHAR(50) NOT NULL, "
                + "niveau VARCHAR(2) NOT NULL CHECK (niveau IN ('L1','M1')), "
                + "liste_vue BOOLEAN NOT NULL DEFAULT FALSE, date_creation TIMESTAMP NOT NULL DEFAULT now(), "
                + "PRIMARY KEY (numero_bacc, niveau))",
            "CREATE TABLE IF NOT EXISTS " + Sql.TEMP_L1 + " (" + DEBUT + CHAMPS + FIN + ")",
            "CREATE TABLE IF NOT EXISTS " + Sql.TEMP_M1 + " (" + DEBUT + CHAMPS
                + "licence VARCHAR(150), annee_licence SMALLINT, " + FIN + ")",
            "CREATE TABLE IF NOT EXISTS " + Sql.TEMP_PIECES + " (niveau VARCHAR(2) NOT NULL, "
                + "dossier_id INTEGER NOT NULL, code_piece VARCHAR(40) NOT NULL, nom_fichier VARCHAR(255) NOT NULL, "
                + "type_mime VARCHAR(100) NOT NULL, taille INTEGER NOT NULL, contenu BYTEA NOT NULL, "
                + "date_depot TIMESTAMP NOT NULL DEFAULT now(), PRIMARY KEY (niveau, dossier_id, code_piece))",
            "CREATE TABLE IF NOT EXISTS " + Sql.TEMP_CORRECTIONS + " (id SERIAL PRIMARY KEY, "
                + "niveau VARCHAR(2) NOT NULL, dossier_id INTEGER NOT NULL, champ VARCHAR(40) NOT NULL, "
                + "ancienne_valeur TEXT, nouvelle_valeur TEXT, motif TEXT, "
                + "statut VARCHAR(20) NOT NULL DEFAULT 'En attente', date_demande TIMESTAMP NOT NULL DEFAULT now())"
        );
    }

    public static List<String> ddlOfficiel() {
        return Arrays.asList(
            "CREATE TABLE IF NOT EXISTS " + Sql.PIECES_INSCRITS + " (id SERIAL PRIMARY KEY, "
                + "niveau VARCHAR(2) NOT NULL CHECK (niveau IN ('L1','M1')), numero_inscription VARCHAR(30) NOT NULL, "
                + "code_piece VARCHAR(40) NOT NULL, nom_fichier VARCHAR(255) NOT NULL, type_mime VARCHAR(100) NOT NULL, "
                + "taille INTEGER NOT NULL, contenu BYTEA NOT NULL, date_depot TIMESTAMP NOT NULL, "
                + "UNIQUE (niveau, numero_inscription, code_piece))"
        );
    }
}
