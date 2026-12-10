package mg.scolarite.inscription.service;

import java.sql.SQLException;
import java.util.List;

import mg.scolarite.inscription.modele.Candidature;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.EntreeFiliere;

public interface FiliereService {
    List<Candidature> candidatures(String niveau, String numeroBacc) throws SQLException;
    List<EntreeFiliere> entrees(String niveau, String numeroBacc, boolean listeVue, String cleChoisie) throws SQLException;
    Candidature autorisee(String niveau, String numeroBacc, String cle) throws SQLException;
    Dossier ouvrir(String niveau, String numeroBacc, Candidature candidature) throws SQLException;
    String cleUniqueAdmise(String niveau, String numeroBacc) throws SQLException;
}
