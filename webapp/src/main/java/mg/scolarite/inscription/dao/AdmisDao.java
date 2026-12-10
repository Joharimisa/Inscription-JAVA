package mg.scolarite.inscription.dao;

import java.sql.SQLException;
import java.util.List;

import mg.scolarite.inscription.modele.Candidature;

public interface AdmisDao {
    List<Candidature> lire(String niveau, String numeroBacc) throws SQLException;
}
