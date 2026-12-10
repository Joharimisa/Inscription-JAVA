package mg.univ.inscription.service;

import java.sql.SQLException;

import mg.univ.inscription.modele.Dossier;

public interface SoumissionService {
    String soumettre(Dossier dossier) throws SQLException;
}
