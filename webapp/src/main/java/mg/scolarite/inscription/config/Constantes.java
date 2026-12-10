package mg.scolarite.inscription.config;

public final class Constantes {
    private Constantes() {}

    public static final String SESSION_NIVEAU = "niveau";
    public static final String SESSION_BAC = "bac";
    public static final String SESSION_CSRF = "csrf";
    public static final String SESSION_FILIERE = "filiereCourante";
    public static final String SESSION_FLASH_OK = "flashOk";
    public static final String SESSION_FLASH_ERR = "flashErr";

    public static final String REQ_CANDIDATURES = "candidatures";
    public static final String REQ_ENTREES = "entrees";
    public static final String REQ_SELECTIONNEE = "selectionnee";
    public static final String REQ_DOSSIER = "dossier";
    public static final String REQ_CHAMPS = "champs";
    public static final String REQ_PIECES = "pieces";
    public static final String REQ_ETAT = "etat";
    public static final String REQ_CSRF = "csrf";
    public static final String REQ_FLASH_OK = "flashOk";
    public static final String REQ_FLASH_ERR = "flashErr";
    public static final String REQ_SECTION = "section";
    public static final String REQ_LISTE_VUE = "listeVue";
    public static final String REQ_FILIERE = "cle";

    public static final String PARAM_NIVEAU = "niveau";
    public static final String PARAM_BAC = "numeroBacc";
    public static final String PARAM_FILIERE = "filiere";
    public static final String PARAM_SECTION = "section";
    public static final String PARAM_ACTION = "action";
    public static final String PARAM_CHAMP = "champ";
    public static final String PARAM_VALEUR = "valeur";
    public static final String PARAM_MOTIF = "motif";
    public static final String PARAM_CODE = "code";
    public static final String PARAM_FICHIER = "fichier";
    public static final String PARAM_SANS_CIN = "sansCin";
    public static final String PARAM_CERTIFIE = "certifie";
    public static final String PARAM_CSRF = "csrf";
    public static final String PARAM_TELECHARGER = "telecharger";

    public static final String ACTION_CORRIGER = "corriger";
    public static final String ACTION_CONFIRMER = "confirmer";
    public static final String ACTION_SANS_CIN = "sansCin";
    public static final String ACTION_UPLOAD = "upload";
    public static final String ACTION_SOUMETTRE = "soumettre";

    public static final String SECTION_SUIVI = "suivi";
    public static final String SECTION_INFORMATIONS = "informations";
    public static final String SECTION_PAIEMENT = "paiement";
    public static final String SECTION_PIECES = "pieces";

    public static final String URL_CONNEXION = "/inscription/connexion";
    public static final String URL_ESPACE = "/inscription/espace";
    public static final String URL_DECONNEXION = "/inscription/deconnexion";
    public static final String JSP_CONNEXION = "/inscription/connexion.jsp";
    public static final String JSP_ESPACE = "/inscription/espace.jsp";
}
