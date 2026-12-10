package mg.scolarite.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import mg.scolarite.inscription.config.Sql;
import mg.scolarite.inscription.dao.EspaceDao;

public class EspaceDaoJdbc implements EspaceDao {
    @Override
    public boolean listeVue(String niveau, String numeroBacc) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.SELECT_LISTE_VUE)) {
            ps.setString(1, numeroBacc);
            ps.setString(2, niveau);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    @Override
    public void creer(String niveau, String numeroBacc) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.CREER_ESPACE)) {
            ps.setString(1, numeroBacc);
            ps.setString(2, niveau);
            ps.executeUpdate();
        }
    }

    @Override
    public void marquerVue(String niveau, String numeroBacc) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.MARQUER_LISTE_VUE)) {
            ps.setString(1, numeroBacc);
            ps.setString(2, niveau);
            ps.executeUpdate();
        }
    }
}
