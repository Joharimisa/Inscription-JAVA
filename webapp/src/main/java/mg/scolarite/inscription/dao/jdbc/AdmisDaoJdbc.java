package mg.scolarite.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mg.scolarite.inscription.config.Sql;
import mg.scolarite.inscription.dao.AdmisDao;
import mg.scolarite.inscription.modele.Candidature;

public class AdmisDaoJdbc implements AdmisDao {
    @Override
    public List<Candidature> lire(String niveau, String numeroBacc) throws SQLException {
        List<Candidature> resultat = new ArrayList<>();
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.SELECT_ADMIS)) {
            ps.setString(1, numeroBacc);
            ps.setString(2, niveau);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new Candidature(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6), rs.getBoolean(7)));
                }
            }
        }
        return resultat;
    }
}
