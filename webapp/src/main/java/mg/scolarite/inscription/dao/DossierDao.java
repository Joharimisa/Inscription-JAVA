package mg.scolarite.inscription.dao;

import java.sql.SQLException;

import mg.scolarite.inscription.modele.Candidature;
import mg.scolarite.inscription.modele.Dossier;

public interface DossierDao {
    Long trouverId(String niveau, String numeroBacc, String mention, String parcours) throws SQLException;
    Dossier creer(String niveau, String numeroBacc, Candidature candidature) throws SQLException;
    Dossier charger(String niveau, long id) throws SQLException;
    void modifierChamp(String niveau, long id, String colonne, Object valeur) throws SQLException;
    void confirmer(String niveau, long id) throws SQLException;
    void sansCin(String niveau, long id, boolean valeur) throws SQLException;
    void marquerSoumis(String niveau, long id, String numero) throws SQLException;
    String numeroSoumis(String niveau, String numeroBacc) throws SQLException;
}
