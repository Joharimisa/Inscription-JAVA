package mg.scolarite.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.config.Sql;
import mg.scolarite.inscription.dao.PieceDao;
import mg.scolarite.inscription.modele.PieceContenu;
import mg.scolarite.inscription.util.Validateurs;

public class PieceDaoJdbc implements PieceDao {
    @Override
    public void deposer(String niveau, long dossierId, String code, String nomBrut, byte[] donnees) throws SQLException {
        boolean connu = false;
        for (int i = 0; i < ReglesMetier.PIECES.size(); i++) {
            connu |= ReglesMetier.PIECES.get(i).getCode().equals(code);
        }
        if (!connu) throw new IllegalArgumentException("Pièce inconnue.");
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.INSERT_PIECE)) {
            String mime = Validateurs.detecterMime(donnees);
            ps.setString(1, niveau);
            ps.setLong(2, dossierId);
            ps.setString(3, code);
            ps.setString(4, Validateurs.nomSur(nomBrut, mime));
            ps.setString(5, mime);
            ps.setInt(6, donnees.length);
            ps.setBytes(7, donnees);
            ps.executeUpdate();
        }
    }

    @Override
    public Map<String, PieceContenu> lire(String niveau, long dossierId) throws SQLException {
        Map<String, PieceContenu> resultat = new HashMap<>();
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.SELECT_PIECES)) {
            ps.setString(1, niveau);
            ps.setLong(2, dossierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.put(rs.getString(1), new PieceContenu(rs.getString(1), rs.getString(2),
                        rs.getString(3), null, rs.getLong(4), rs.getTimestamp(5)));
                }
            }
        }
        return resultat;
    }

    @Override
    public PieceContenu lire(String niveau, long dossierId, String code) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.LIRE_PIECE)) {
            ps.setString(1, niveau);
            ps.setLong(2, dossierId);
            ps.setString(3, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new PieceContenu(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getBytes(5), rs.getLong(4), rs.getTimestamp(6));
            }
        }
    }

    @Override
    public void supprimer(String niveau, long dossierId) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(Sql.SUPPRIMER_PIECES)) {
            ps.setString(1, niveau);
            ps.setLong(2, dossierId);
            ps.executeUpdate();
        }
    }
}
