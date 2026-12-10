package mg.univ.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import mg.univ.inscription.config.ConfigBd;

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
        return DriverManager.getConnection(ConfigBd.URL_TEMP, ConfigBd.UTILISATEUR, ConfigBd.MOT_DE_PASSE);
    }

    public static Connection officiel() throws SQLException {
        return DriverManager.getConnection(ConfigBd.URL_OFFICIEL, ConfigBd.UTILISATEUR, ConfigBd.MOT_DE_PASSE);
    }
}
