package mg.scolarite.inscription.service;

import java.sql.SQLException;

import mg.scolarite.inscription.modele.Dossier;

public interface SoumissionService {
    String soumettre(Dossier dossier) throws SQLException;
}
