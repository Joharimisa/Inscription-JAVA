package mg.scolarite.inscription.dao;

import java.sql.SQLException;
import java.util.Map;

import mg.scolarite.inscription.modele.PieceContenu;

public interface PieceDao {
    void deposer(String niveau, long dossierId, String code, String nomBrut, byte[] donnees) throws SQLException;
    Map<String, PieceContenu> lire(String niveau, long dossierId) throws SQLException;
    PieceContenu lire(String niveau, long dossierId, String code) throws SQLException;
    void supprimer(String niveau, long dossierId) throws SQLException;
}
