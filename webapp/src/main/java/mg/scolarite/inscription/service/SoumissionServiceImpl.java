package mg.scolarite.inscription.service;

import java.sql.SQLException;

import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.dao.DossierDao;
import mg.scolarite.inscription.dao.InscritDao;
import mg.scolarite.inscription.dao.PieceDao;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.Etat;

public class SoumissionServiceImpl implements SoumissionService {
    private final PieceService pieceService;
    private final CompletudeService completude;
    private final InscritDao inscritDao;
    private final DossierDao dossierDao;
    private final PieceDao pieceDao;

    public SoumissionServiceImpl(PieceService pieceService, CompletudeService completude,
                                 InscritDao inscritDao, DossierDao dossierDao, PieceDao pieceDao) {
        this.pieceService = pieceService;
        this.completude = completude;
        this.inscritDao = inscritDao;
        this.dossierDao = dossierDao;
        this.pieceDao = pieceDao;
    }

    @Override
    public String soumettre(Dossier dossier) throws SQLException {
        if (dossier.isSoumis()) return dossier.getNumeroInscription();
        Etat etat = completude.etat(dossier, pieceService.pieces(dossier));
        if (!etat.isComplet()) throw new IllegalArgumentException(Messages.ERREUR_INCOMPLET);
        String numero = inscritDao.inscrire(dossier, pieceService.piecesRequises(dossier));
        dossierDao.marquerSoumis(dossier.getNiveau(), dossier.getId(), numero);
        pieceDao.supprimer(dossier.getNiveau(), dossier.getId());
        dossier.setSoumis(true);
        dossier.setNumeroInscription(numero);
        return numero;
    }
}
