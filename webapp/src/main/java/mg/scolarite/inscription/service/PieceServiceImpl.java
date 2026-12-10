package mg.scolarite.inscription.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.dao.PieceDao;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.PieceContenu;
import mg.scolarite.inscription.modele.PieceDef;
import mg.scolarite.inscription.modele.PieceVue;
import mg.scolarite.inscription.util.Validateurs;

public class PieceServiceImpl implements PieceService {
    private final PieceDao pieceDao;

    public PieceServiceImpl(PieceDao pieceDao) {
        this.pieceDao = pieceDao;
    }

    @Override
    public Set<String> piecesRequises(Dossier dossier) {
        Set<String> codes = new HashSet<>();
        if (!dossier.isSansCin()) codes.add(ReglesMetier.CODE_CIN);
        if (dossier.isSansCin() || age(dossier) < ReglesMetier.MAJORITE) codes.add(ReglesMetier.CODE_ACTE);
        codes.add(ReglesMetier.CODE_BACC);
        codes.add(ReglesMetier.CODE_QUITTANCE);
        codes.add(ReglesMetier.CODE_PHOTOS);
        if (dossier.isM1()) codes.add(ReglesMetier.CODE_DIPLOME);
        return codes;
    }

    private int age(Dossier dossier) {
        String naissance = dossier.getValeurs().get(ReglesMetier.CHAMP_DATE_NAISSANCE);
        if (naissance == null || naissance.isEmpty()) return ReglesMetier.MAJORITE;
        try {
            return Period.between(LocalDate.parse(naissance), LocalDate.now()).getYears();
        } catch (DateTimeParseException e) {
            return ReglesMetier.MAJORITE;
        }
    }

    @Override
    public List<PieceVue> pieces(Dossier dossier) throws SQLException {
        Map<String, PieceContenu> stockees = pieceDao.lire(dossier.getNiveau(), dossier.getId());
        Set<String> requises = piecesRequises(dossier);
        List<PieceVue> resultat = new ArrayList<>();
        for (PieceDef def : ReglesMetier.PIECES) {
            if (def.isM1() && !dossier.isM1()) continue;
            if (def.getCode().equals(ReglesMetier.CODE_CIN) && dossier.isSansCin()) continue;
            PieceContenu p = stockees.get(def.getCode());
            resultat.add(new PieceVue(def, requises.contains(def.getCode()),
                p == null ? null : p.nom, p == null ? 0 : p.taille, p == null ? null : p.dateDepot));
        }
        return resultat;
    }

    @Override
    public void deposer(Dossier dossier, String code, String nomBrut, byte[] donnees) throws SQLException {
        if (dossier.isSoumis()) throw new IllegalArgumentException(Messages.ERREUR_SOUMIS);
        boolean applicable = false;
        for (PieceDef def : ReglesMetier.PIECES) {
            applicable |= def.getCode().equals(code) && (!def.isM1() || dossier.isM1());
        }
        if (!applicable) throw new IllegalArgumentException(Messages.ERREUR_PIECE);
        if (donnees == null || donnees.length == 0) throw new IllegalArgumentException(Messages.ERREUR_FICHIER_VIDE);
        if (donnees.length > ReglesMetier.TAILLE_MAX) throw new IllegalArgumentException(Messages.ERREUR_TAILLE);
        if (Validateurs.detecterMime(donnees) == null) throw new IllegalArgumentException(Messages.ERREUR_FORMAT);
        pieceDao.deposer(dossier.getNiveau(), dossier.getId(), code, nomBrut, donnees);
    }

    @Override
    public PieceContenu lire(Dossier dossier, String code) throws SQLException {
        return pieceDao.lire(dossier.getNiveau(), dossier.getId(), code);
    }

    @Override
    public void supprimer(Dossier dossier) throws SQLException {
        pieceDao.supprimer(dossier.getNiveau(), dossier.getId());
    }
}
