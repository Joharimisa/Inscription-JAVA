package mg.scolarite.inscription.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration de la base unique {@code scolarite}.
 *
 * Lit d'abord {@code /config.properties} (mêmes clés que le reste de
 * l'application), puis les variables d'environnement {@code INSC_*}, puis
 * des valeurs par défaut locales.
 */
public final class ConfigBd {
    private static final String FICHIER = "/config.properties";
    private static final Properties PROPS = charger();

    private ConfigBd() {}

    private static Properties charger() {
        Properties p = new Properties();
        try (InputStream in = ConfigBd.class.getResourceAsStream(FICHIER)) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire " + FICHIER, e);
        }
        return p;
    }

    private static String valeur(String cle, String variable, String defaut) {
        String v = PROPS.getProperty(cle);
        if (v == null || v.isBlank()) {
            v = System.getenv(variable);
        }
        return v == null || v.isBlank() ? defaut : v;
    }

    public static final String URL = valeur("db.url", "INSC_DB_URL",
            "jdbc:postgresql://localhost:5432/scolarite");
    public static final String UTILISATEUR = valeur("db.utilisateur", "INSC_DB_USER", "postgres");
    public static final String MOT_DE_PASSE = valeur("db.motdepasse", "INSC_DB_PASS", "postgres");
}
