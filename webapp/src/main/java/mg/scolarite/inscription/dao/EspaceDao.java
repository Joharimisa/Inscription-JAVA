package mg.scolarite.inscription.dao;

import java.sql.SQLException;

public interface EspaceDao {
    boolean listeVue(String niveau, String numeroBacc) throws SQLException;
    void creer(String niveau, String numeroBacc) throws SQLException;
    void marquerVue(String niveau, String numeroBacc) throws SQLException;
}
