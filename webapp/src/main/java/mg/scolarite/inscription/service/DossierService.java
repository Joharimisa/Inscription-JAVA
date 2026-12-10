package mg.univ.inscription.service;

import java.sql.SQLException;
import java.util.List;

import mg.univ.inscription.modele.ChampVue;
import mg.univ.inscription.modele.Dossier;

public interface DossierService {
    List<ChampVue> vues(Dossier dossier);
    void corriger(Dossier dossier, String champ, String valeur, String motif) throws SQLException;
    void confirmer(Dossier dossier) throws SQLException;
    void sansCin(Dossier dossier, boolean valeur) throws SQLException;
    void exigirModifiable(Dossier dossier);
}
