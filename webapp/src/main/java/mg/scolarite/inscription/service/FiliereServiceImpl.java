package mg.scolarite.inscription.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mg.scolarite.inscription.dao.AdmisDao;
import mg.scolarite.inscription.dao.DossierDao;
import mg.scolarite.inscription.modele.Candidature;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.EntreeFiliere;

public class FiliereServiceImpl implements FiliereService {
    private final AdmisDao admisDao;
    private final DossierDao dossierDao;
    private final PieceService pieceService;
    private final CompletudeService completude;

    public FiliereServiceImpl(AdmisDao admisDao, DossierDao dossierDao,
                              PieceService pieceService, CompletudeService completude) {
        this.admisDao = admisDao;
        this.dossierDao = dossierDao;
        this.pieceService = pieceService;
        this.completude = completude;
    }

    @Override
    public List<Candidature> candidatures(String niveau, String bac) throws SQLException {
        return admisDao.lire(niveau, bac);
    }

    @Override
    public Candidature autorisee(String niveau, String bac, String cle) throws SQLException {
        if (cle == null) return null;
        for (Candidature c : candidatures(niveau, bac)) {
            if (c.isAdmis() && c.getCle().equals(cle)) return c;
        }
        return null;
    }

    @Override
    public String cleUniqueAdmise(String niveau, String bac) throws SQLException {
        String cle = null;
        for (Candidature c : candidatures(niveau, bac)) {
            if (!c.isAdmis()) continue;
            if (cle != null) return null;
            cle = c.getCle();
        }
        return cle;
    }

    @Override
    public Dossier ouvrir(String niveau, String bac, Candidature candidature) throws SQLException {
        Long id = dossierDao.trouverId(niveau, bac, candidature.getMention(), candidature.getParcours());
        return id == null ? dossierDao.creer(niveau, bac, candidature) : dossierDao.charger(niveau, id);
    }

    @Override
    public List<EntreeFiliere> entrees(String niveau, String bac, boolean listeVue, String cleChoisie) throws SQLException {
        List<EntreeFiliere> entrees = new ArrayList<>();
        String numeroSoumis = dossierDao.numeroSoumis(niveau, bac);
        for (Candidature c : candidatures(niveau, bac)) {
            if (!c.isAdmis() && listeVue) continue;
            Dossier d = charger(c);
            boolean soumise = d != null && d.isSoumis();
            boolean admise = c.isAdmis();
            entrees.add(new EntreeFiliere(c.getCle(), c.getLibelle(), admise, soumise,
                admise && numeroSoumis != null && !soumise, c.getCle().equals(cleChoisie),
                d == null ? 0 : completude.etat(d, pieceService.pieces(d)).getPourcentage(),
                d == null ? null : d.getNumeroInscription()));
        }
        return entrees;
    }

    private Dossier charger(Candidature c) throws SQLException {
        Long id = dossierDao.trouverId(c.getNiveau(), c.getNumeroBacc(), c.getMention(), c.getParcours());
        return id == null ? null : dossierDao.charger(c.getNiveau(), id);
    }
}
