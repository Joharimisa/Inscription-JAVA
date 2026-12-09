package mg.univ.inscription.dao;

import java.sql.SQLException;
import java.util.List;

import mg.univ.inscription.modele.Candidature;

public interface AdmisDao {
    List<Candidature> lire(String niveau, String numeroBacc) throws SQLException;
}
