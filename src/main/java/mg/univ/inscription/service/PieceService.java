package mg.univ.inscription.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import mg.univ.inscription.modele.Dossier;
import mg.univ.inscription.modele.PieceContenu;
import mg.univ.inscription.modele.PieceVue;

public interface PieceService {
    Set<String> piecesRequises(Dossier dossier);
    List<PieceVue> pieces(Dossier dossier) throws SQLException;
    void deposer(Dossier dossier, String code, String nomBrut, byte[] donnees) throws SQLException;
    PieceContenu lire(Dossier dossier, String code) throws SQLException;
    void supprimer(Dossier dossier) throws SQLException;
}
