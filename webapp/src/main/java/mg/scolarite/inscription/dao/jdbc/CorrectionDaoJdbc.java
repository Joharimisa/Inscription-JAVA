package mg.scolarite.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import mg.scolarite.inscription.config.Sql;
import mg.scolarite.inscription.dao.CorrectionDao;

public class CorrectionDaoJdbc implements CorrectionDao {
    @Override
    public void journaliser(String niveau, long dossierId, String champ, String ancienne,
                            String nouvelle, String motif) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.JOURNALISER)) {
            ps.setString(1, niveau);
            ps.setLong(2, dossierId);
            ps.setString(3, champ);
            ps.setString(4, ancienne);
            ps.setString(5, nouvelle);
            ps.setString(6, motif);
            ps.executeUpdate();
        }
    }
}
