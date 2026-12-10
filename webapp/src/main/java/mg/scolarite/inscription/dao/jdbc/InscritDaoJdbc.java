package mg.scolarite.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.config.Sql;
import mg.scolarite.inscription.dao.InscritDao;
import mg.scolarite.inscription.dao.PieceDao;
import mg.scolarite.inscription.modele.Champ;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.PieceContenu;
import mg.scolarite.inscription.util.Validateurs;

public class InscritDaoJdbc implements InscritDao {
    private final PieceDao pieceDao;

    public InscritDaoJdbc(PieceDao pieceDao) {
        this.pieceDao = pieceDao;
    }

    @Override
    public String numeroExistant(String niveau, String numeroBacc) throws SQLException {
        try (Connection cn = Connexions.officiel()) {
            return chercher(cn, niveau, numeroBacc);
        }
    }

    private String chercher(Connection cn, String niveau, String bac) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(String.format(Sql.NUMERO_EXISTANT, Sql.tableOfficielle(niveau)))) {
            ps.setString(1, bac);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    @Override
    public String inscrire(Dossier dossier, Collection<String> codesPieces) throws SQLException {
        try (Connection cn = Connexions.officiel()) {
            cn.setAutoCommit(false);
            try {
                String numero = chercher(cn, dossier.getNiveau(), dossier.getNumeroBacc());
                if (numero == null) {
                    numero = ecrire(cn, dossier);
                    copierPieces(cn, dossier, numero, codesPieces);
                }
                cn.commit();
                return numero;
            } catch (SQLException | RuntimeException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    private String ecrire(Connection cn, Dossier dossier) throws SQLException {
        List<Champ> champs = Sql.champsUtiles(dossier.getNiveau());
        String sql = String.format(Sql.INSCRIRE, Sql.tableOfficielle(dossier.getNiveau()),
            Sql.colonnes(champs), Sql.marqueurs(champs.size()));
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, dossier.getNiveau());
            ps.setString(2, dossier.getNumeroBacc());
            ps.setString(3, ReglesMetier.STATUT_APRES_SUBMIT);
            ps.setString(4, dossier.getMention());
            ps.setString(5, dossier.getParcours());
            int i = 6;
            for (Champ c : champs) {
                Validateurs.lier(ps, i++, Validateurs.typee(c, dossier.getValeurs().get(c.getKey())));
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }

    private void copierPieces(Connection cn, Dossier dossier, String numero, Collection<String> codes) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(Sql.COPIER_PIECE)) {
            for (String code : codes) {
                PieceContenu p = pieceDao.lire(dossier.getNiveau(), dossier.getId(), code);
                if (p == null) continue;
                ps.setString(1, dossier.getNiveau());
                ps.setString(2, numero);
                ps.setString(3, code);
                ps.setString(4, p.nom);
                ps.setString(5, p.mime);
                ps.setInt(6, (int) p.taille);
                ps.setBytes(7, p.data);
                ps.setTimestamp(8, p.dateDepot);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
