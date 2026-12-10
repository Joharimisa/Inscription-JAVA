package mg.scolarite.inscription.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.dao.CorrectionDao;
import mg.scolarite.inscription.dao.DossierDao;
import mg.scolarite.inscription.modele.Champ;
import mg.scolarite.inscription.modele.ChampVue;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.util.Validateurs;

public class DossierServiceImpl implements DossierService {
    private final DossierDao dossierDao;
    private final CorrectionDao correctionDao;

    public DossierServiceImpl(DossierDao dossierDao, CorrectionDao correctionDao) {
        this.dossierDao = dossierDao;
        this.correctionDao = correctionDao;
    }

    @Override
    public List<ChampVue> vues(Dossier dossier) {
        List<ChampVue> vues = new ArrayList<>();
        for (Champ c : ReglesMetier.CHAMPS) {
            if (c.isM1() && !dossier.isM1()) continue;
            String valeur = dossier.getValeurs().get(c.getKey());
            vues.add(new ChampVue(c, valeur, Validateurs.manquant(c, valeur)));
        }
        return vues;
    }

    @Override
    public void corriger(Dossier dossier, String cle, String brute, String motif) throws SQLException {
        Champ champ = null;
        for (Champ c : ReglesMetier.CHAMPS) {
            if (c.getKey().equals(cle) && (!c.isM1() || dossier.isM1())) champ = c;
        }
        if (champ == null || !champ.isModifiable()) throw new IllegalArgumentException(Messages.ERREUR_CHAMP);
        exigirModifiable(dossier);
        Object valeur = Validateurs.normaliser(champ, brute);
        String motifNet = motif == null ? null : motif.trim();
        if (motifNet != null && motifNet.length() > ReglesMetier.LONGUEUR_MOTIF) {
            motifNet = motifNet.substring(0, ReglesMetier.LONGUEUR_MOTIF);
        }
        dossierDao.modifierChamp(dossier.getNiveau(), dossier.getId(), cle, valeur);
        correctionDao.journaliser(dossier.getNiveau(), dossier.getId(), cle,
            dossier.getValeurs().get(cle), valeur == null ? null : valeur.toString(), motifNet);
        dossier.getValeurs().put(cle, valeur == null ? null : valeur.toString());
    }

    @Override
    public void confirmer(Dossier dossier) throws SQLException {
        exigirModifiable(dossier);
        for (ChampVue v : vues(dossier)) {
            if (v.isManquant()) throw new IllegalArgumentException(Messages.completer(v.getLabel()));
        }
        dossierDao.confirmer(dossier.getNiveau(), dossier.getId());
        dossier.setInfosConfirmees(true);
    }

    @Override
    public void sansCin(Dossier dossier, boolean valeur) throws SQLException {
        exigirModifiable(dossier);
        dossierDao.sansCin(dossier.getNiveau(), dossier.getId(), valeur);
        dossier.setSansCin(valeur);
    }

    @Override
    public void exigirModifiable(Dossier dossier) {
        if (dossier.isSoumis()) throw new IllegalArgumentException(Messages.ERREUR_SOUMIS);
    }
}
