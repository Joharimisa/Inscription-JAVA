package mg.scolarite.inscription.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import mg.scolarite.inscription.modele.Champ;
import mg.scolarite.inscription.modele.PieceDef;

public final class ReglesMetier {
    private ReglesMetier() {}

    public static final int MAJORITE = 18;
    public static final long TAILLE_MAX = 5L * 1024 * 1024;
    public static final int ANNEE_MIN = 1950;
    public static final int ANNEE_MAX = 2100;
    public static final int ANNEE_NAISSANCE_MIN = 1900;
    public static final int LONGUEUR_MOTIF = 200;
    public static final String STATUT_APRES_SUBMIT = "En attente";
    public static final String CODE_CIN = "CIN";
    public static final String CODE_ACTE = "ACTE_NAISSANCE";
    public static final String CODE_BACC = "BACCALAUREAT";
    public static final String CODE_QUITTANCE = "QUITTANCE";
    public static final String CODE_PHOTOS = "PHOTOS";
    public static final String CODE_DIPLOME = "DIPLOME_LICENCE";
    public static final String CHAMP_DATE_NAISSANCE = "date_naissance";
    public static final String CHAMP_MENTION = "mention";
    public static final String CHAMP_PARCOURS = "parcours";

    public static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    public static final Pattern TEL = Pattern.compile("^[0-9 +().-]{6,20}$");
    public static final Pattern BAC = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9 /_.-]{2,49}$");

    public static final List<Champ> CHAMPS = Collections.unmodifiableList(Arrays.asList(
        new Champ("nom", "Nom", "TEXT", 100, true, false, true),
        new Champ("prenom", "Prénoms", "TEXT", 150, true, false, true),
        new Champ("date_naissance", "Date de naissance", "DATE", 10, true, false, true),
        new Champ("sexe", "Sexe", "SEXE", 10, true, false, true),
        new Champ("mention", "Mention", "TEXT", 100, true, false, false),
        new Champ("parcours", "Parcours", "TEXT", 150, true, false, false),
        new Champ("annee_univ", "Année universitaire", "TEXT", 9, true, false, true),
        new Champ("adresse", "Adresse", "TEXT", 500, true, false, true),
        new Champ("cin", "CIN", "TEXT", 20, false, false, true),
        new Champ("email", "Adresse électronique", "EMAIL", 150, false, false, true),
        new Champ("telephone", "Téléphone", "TEL", 20, true, false, true),
        new Champ("annee_bacc", "Année du baccalauréat", "INT", 4, true, false, true),
        new Champ("licence", "Nom de la licence", "TEXT", 150, true, true, true),
        new Champ("annee_licence", "Année d’obtention de la licence", "INT", 4, true, true, true)
    ));

    public static final List<PieceDef> PIECES = Collections.unmodifiableList(Arrays.asList(
        new PieceDef("CIN", "CIN", false, false),
        new PieceDef("ACTE_NAISSANCE", "Acte de naissance", false, false),
        new PieceDef("BACCALAUREAT", "Baccalauréat (original ou copie certifiée)", true, false),
        new PieceDef("QUITTANCE", "Quittance des droits d’inscription", true, false),
        new PieceDef("PHOTOS", "Photos d’identité", true, false),
        new PieceDef("DIPLOME_LICENCE", "Diplôme ou attestation de licence", true, true)
    ));
}
