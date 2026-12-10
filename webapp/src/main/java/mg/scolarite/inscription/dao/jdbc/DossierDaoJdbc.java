package mg.scolarite.inscription.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.config.Sql;
import mg.scolarite.inscription.dao.DossierDao;
import mg.scolarite.inscription.modele.Candidature;
import mg.scolarite.inscription.modele.Champ;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.util.Validateurs;

public class DossierDaoJdbc implements DossierDao {
    @Override
    public Long trouverId(String niveau, String bac, String mention, String parcours) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(String.format(Sql.SELECT_ID_FILIERE, Sql.tableTemp(niveau)))) {
            ps.setString(1, bac);
            ps.setString(2, niveau);
            ps.setString(3, mention);
            ps.setString(4, parcours);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    @Override
    public Dossier creer(String niveau, String bac, Candidature candidature) throws SQLException {
        List<Champ> champs = Sql.champsUtiles(niveau);
        String sql = String.format(Sql.INSERT_DOSSIER, Sql.tableTemp(niveau),
            Sql.colonnes(champs), Sql.colonnes(champs), Sql.tableSource(niveau));
        try (Connection cn = Connexions.temp(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, bac);
            ps.setString(2, niveau);
            ps.setString(3, candidature.getMention());
            ps.setString(4, candidature.getParcours());
            ps.setString(5, bac);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return charger(niveau, rs.getLong(1));
            }
        }
        Long id = trouverId(niveau, bac, candidature.getMention(), candidature.getParcours());
        return id == null ? null : charger(niveau, id);
    }

    @Override
    public Dossier charger(String niveau, long id) throws SQLException {
        List<Champ> champs = Sql.champsUtiles(niveau);
        String sql = String.format(Sql.SELECT_CHAMPS, Sql.colonnes(champs), Sql.tableTemp(niveau));
        try (Connection cn = Connexions.temp(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Dossier d = new Dossier(rs.getLong(1), rs.getString(3), rs.getString(2),
                    rs.getString(4), rs.getString(5));
                d.setSansCin(rs.getBoolean(6));
                d.setInfosConfirmees(rs.getBoolean(7));
                d.setSoumis(rs.getBoolean(8));
                d.setNumeroInscription(rs.getString(9));
                d.getValeurs().put(ReglesMetier.CHAMP_MENTION, rs.getString(4));
                d.getValeurs().put(ReglesMetier.CHAMP_PARCOURS, rs.getString(5));
                for (Champ c : champs) {
                    String v = null;
                    if ("DATE".equals(c.getType())) {
                        java.sql.Date dt = rs.getDate(c.getKey());
                        if (dt != null) v = dt.toLocalDate().toString();
                    } else {
                        Object o = rs.getObject(c.getKey());
                        if (o != null) v = o.toString();
                    }
                    if ("SEXE".equals(c.getType())) v = Validateurs.normaliserSexe(v);
                    d.getValeurs().put(c.getKey(), v);
                }
                return d;
            }
        }
    }

    @Override
    public void modifierChamp(String niveau, long id, String colonne, Object valeur) throws SQLException {
        boolean connu = false;
        for (Champ c : ReglesMetier.CHAMPS) {
            connu |= c.getKey().equals(colonne) && (!c.isM1() || "M1".equals(niveau));
        }
        if (!connu) throw new IllegalArgumentException("Colonne inconnue.");
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(String.format(Sql.UPDATE_CHAMP, Sql.tableTemp(niveau), colonne))) {
            Validateurs.lier(ps, 1, valeur);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void confirmer(String niveau, long id) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(String.format(Sql.CONFIRMER, Sql.tableTemp(niveau)))) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void sansCin(String niveau, long id, boolean valeur) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(String.format(Sql.SANS_CIN, Sql.tableTemp(niveau)))) {
            ps.setBoolean(1, valeur);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void marquerSoumis(String niveau, long id, String numero) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(String.format(Sql.MARQUER_SOUMIS, Sql.tableTemp(niveau)))) {
            ps.setString(1, numero);
            ps.setString(2, ReglesMetier.STATUT_APRES_SUBMIT);
            ps.setLong(3, id);
            ps.executeUpdate();
        }
    }

    @Override
    public String numeroSoumis(String niveau, String bac) throws SQLException {
        try (Connection cn = Connexions.temp();
             PreparedStatement ps = cn.prepareStatement(String.format(Sql.SELECT_SOUMIS, Sql.tableTemp(niveau)))) {
            ps.setString(1, bac);
            ps.setString(2, niveau);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }
}
