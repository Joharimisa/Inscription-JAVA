package mg.scolarite.inscription.service;

import java.util.List;

import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.modele.Champ;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.Etat;
import mg.scolarite.inscription.modele.PieceVue;
import mg.scolarite.inscription.util.Validateurs;

public class CompletudeServiceImpl implements CompletudeService {
    @Override
    public Etat etat(Dossier dossier, List<PieceVue> pieces) {
        Etat etat = new Etat();
        for (Champ c : ReglesMetier.CHAMPS) {
            if (c.isM1() && !dossier.isM1()) continue;
            if (Validateurs.manquant(c, dossier.getValeurs().get(c.getKey()))) {
                etat.getChampsManquants().add(c.getLabel());
            }
        }
        for (PieceVue p : pieces) {
            if (!p.isRequis()) continue;
            etat.setPiecesRequises(etat.getPiecesRequises() + 1);
            if (p.isDepose()) etat.setPiecesDeposees(etat.getPiecesDeposees() + 1);
            else etat.getPiecesManquantes().add(p.getLibelle());
        }
        etat.setInfosCompletes(etat.getChampsManquants().isEmpty());
        etat.setInfosConfirmees(dossier.isInfosConfirmees());
        etat.setPiecesCompletes(etat.getPiecesManquantes().isEmpty());
        etat.setComplet(etat.isInfosCompletes() && etat.isInfosConfirmees() && etat.isPiecesCompletes());
        double part = etat.getPiecesRequises() == 0 ? 1.0
            : (double) etat.getPiecesDeposees() / etat.getPiecesRequises();
        etat.setPourcentage((int) Math.round(
            ((etat.isInfosCompletes() ? 1 : 0) + (etat.isInfosConfirmees() ? 1 : 0) + part) / 3.0 * 100));
        return etat;
    }
}
