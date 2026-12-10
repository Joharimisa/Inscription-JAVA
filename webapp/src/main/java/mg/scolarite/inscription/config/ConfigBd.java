package mg.univ.inscription.config;

public final class ConfigBd {
    private ConfigBd() {}

    private static String env(String cle, String defaut) {
        String v = System.getenv(cle);
        return v == null || v.isEmpty() ? defaut : v;
    }

    public static final String URL_TEMP = env("INSC_TEMP_URL", "jdbc:postgresql://localhost:5432/inscriptions_temp");
    public static final String URL_OFFICIEL = env("INSC_OFF_URL", "jdbc:postgresql://localhost:5432/gestion_inscriptions");
    public static final String UTILISATEUR = env("INSC_DB_USER", "postgres");
    public static final String MOT_DE_PASSE = env("INSC_DB_PASS", "postgres");
}
