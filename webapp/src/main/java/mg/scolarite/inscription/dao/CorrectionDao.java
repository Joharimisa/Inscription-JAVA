package mg.scolarite.inscription.dao;

import java.sql.SQLException;

public interface CorrectionDao {
    void journaliser(String niveau, long dossierId, String champ, String ancienne,
                     String nouvelle, String motif) throws SQLException;
}
