package mg.scolarite.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import mg.scolarite.inscription.config.ConfigBd;

/**
 * Connexions JDBC vers la base unique {@code scolarite}.
 *
 * Les deux méthodes historiques ({@code temp()} et {@code officiel()}) sont
 * conservées pour ne pas modifier les DAO, mais pointent désormais vers la
 * même base.
 */
public final class Connexions {
    private Connexions() {}

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection temp() throws SQLException {
        return ouvrir();
    }

    public static Connection officiel() throws SQLException {
        return ouvrir();
    }

    private static Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(
                ConfigBd.URL, ConfigBd.UTILISATEUR, ConfigBd.MOT_DE_PASSE);
    }
}
