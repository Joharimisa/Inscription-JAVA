package mg.scolarite.inscription.dao;

import java.sql.SQLException;
import java.util.Collection;

import mg.scolarite.inscription.modele.Dossier;

public interface InscritDao {
    String numeroExistant(String niveau, String numeroBacc) throws SQLException;
    String inscrire(Dossier dossier, Collection<String> codesPieces) throws SQLException;
}
