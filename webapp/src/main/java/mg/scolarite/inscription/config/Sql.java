package mg.scolarite.inscription.config;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import mg.scolarite.inscription.modele.Champ;

public final class Sql {
    private Sql() {}

    public static final String ESPACE = "espace_etudiant";
    public static final String ADMIS = "liste_admis";
    public static final String TEMP_L1 = "temp_l1";
    public static final String TEMP_M1 = "temp_m1";
    public static final String TEMP_PIECES = "temp_pieces";
    public static final String TEMP_CORRECTIONS = "temp_corrections";
    public static final String SRC_L1 = "preinscrits_l1";
    public static final String SRC_M1 = "preinscrits_m1";
    public static final String INSCRITS_L1 = "inscrits_l1";
    public static final String INSCRITS_M1 = "inscrits_m1";
    public static final String PIECES_INSCRITS = "pieces_inscrits";

    public static final String SELECT_ADMIS = "SELECT numero_bacc, niveau, nom, prenom, mention, parcours, admis FROM liste_admis WHERE numero_bacc = ? AND niveau = ?";
    public static final String SELECT_LISTE_VUE = "SELECT liste_vue FROM espace_etudiant WHERE numero_bacc = ? AND niveau = ?";
    public static final String CREER_ESPACE = "INSERT INTO espace_etudiant (numero_bacc, niveau) VALUES (?, ?) ON CONFLICT (numero_bacc, niveau) DO NOTHING";
    public static final String MARQUER_LISTE_VUE = "UPDATE espace_etudiant SET liste_vue = TRUE WHERE numero_bacc = ? AND niveau = ?";

    public static final String SELECT_ID_FILIERE = "SELECT id FROM %s WHERE numero_bacc = ? AND niveau = ? AND mention = ? AND parcours = ?";
    public static final String SELECT_SOUMIS = "SELECT numero_inscription FROM %s WHERE numero_bacc = ? AND niveau = ? AND soumis = TRUE LIMIT 1";
    public static final String SELECT_CHAMPS = "SELECT id, numero_bacc, niveau, mention, parcours, sans_cin, infos_confirmees, soumis, numero_inscription, %s FROM %s WHERE id = ?";
    public static final String INSERT_DOSSIER = "INSERT INTO %s (numero_bacc, niveau, mention, parcours, %s) "
        + "SELECT ?, ?, ?, ?, %s FROM %s WHERE numero_bacc = ? "
        + "ON CONFLICT (numero_bacc, mention, parcours) DO NOTHING RETURNING id";
    public static final String UPDATE_CHAMP = "UPDATE %s SET %s = ?, infos_confirmees = FALSE, date_maj = now() WHERE id = ? AND soumis = FALSE";
    public static final String CONFIRMER = "UPDATE %s SET infos_confirmees = TRUE, date_maj = now() WHERE id = ? AND soumis = FALSE";
    public static final String SANS_CIN = "UPDATE %s SET sans_cin = ?, infos_confirmees = FALSE, date_maj = now() WHERE id = ? AND soumis = FALSE";
    public static final String MARQUER_SOUMIS = "UPDATE %s SET soumis = TRUE, numero_inscription = ?, statut_inscription = ?, date_maj = now() WHERE id = ?";

    public static final String SELECT_PIECES = "SELECT code_piece, nom_fichier, type_mime, taille, date_depot FROM temp_pieces WHERE niveau = ? AND dossier_id = ?";
    public static final String INSERT_PIECE = "INSERT INTO temp_pieces (niveau, dossier_id, code_piece, nom_fichier, type_mime, taille, contenu) VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (niveau, dossier_id, code_piece) DO UPDATE SET nom_fichier = EXCLUDED.nom_fichier, type_mime = EXCLUDED.type_mime, taille = EXCLUDED.taille, contenu = EXCLUDED.contenu, date_depot = now()";
    public static final String LIRE_PIECE = "SELECT code_piece, nom_fichier, type_mime, taille, contenu, date_depot FROM temp_pieces WHERE niveau = ? AND dossier_id = ? AND code_piece = ?";
    public static final String SUPPRIMER_PIECES = "DELETE FROM temp_pieces WHERE niveau = ? AND dossier_id = ?";
    public static final String PIECES_A_COPIER = "SELECT code_piece, nom_fichier, type_mime, taille, contenu, date_depot FROM temp_pieces WHERE niveau = ? AND dossier_id = ?";

    public static final String JOURNALISER = "INSERT INTO temp_corrections (niveau, dossier_id, champ, ancienne_valeur, nouvelle_valeur, motif) VALUES (?, ?, ?, ?, ?, ?)";

    public static final String NUMERO_EXISTANT = "SELECT numero_inscription FROM %s WHERE numero_bacc = ? LIMIT 1";
    public static final String INSCRIRE = "INSERT INTO %s (niveau, numero_bacc, statut_inscription, mention, parcours, %s) VALUES (?, ?, ?, ?, ?%s) RETURNING numero_inscription";
    public static final String COPIER_PIECE = "INSERT INTO pieces_inscrits (niveau, numero_inscription, code_piece, nom_fichier, type_mime, taille, contenu, date_depot) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    public static String tableTemp(String niveau) {
        return "M1".equals(niveau) ? TEMP_M1 : TEMP_L1;
    }

    public static String tableOfficielle(String niveau) {
        return "M1".equals(niveau) ? INSCRITS_M1 : INSCRITS_L1;
    }

    public static String tableSource(String niveau) {
        return "M1".equals(niveau) ? SRC_M1 : SRC_L1;
    }

    public static List<Champ> champsUtiles(String niveau) {
        List<Champ> liste = new ArrayList<>();
        for (Champ c : ReglesMetier.CHAMPS) {
            if ((!c.isM1() || "M1".equals(niveau)) && !c.getKey().equals(ReglesMetier.CHAMP_MENTION)
                    && !c.getKey().equals(ReglesMetier.CHAMP_PARCOURS)) liste.add(c);
        }
        return liste;
    }

    public static String colonnes(List<Champ> champs) {
        return champs.stream().map(Champ::getKey).collect(Collectors.joining(", "));
    }

    public static String marqueurs(int nombre) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < nombre; i++) s.append(", ?");
        return s.toString();
    }
}
