package mg.univ.inscription.web.listener;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import mg.univ.inscription.config.Schema;
import mg.univ.inscription.dao.CorrectionDao;
import mg.univ.inscription.dao.DossierDao;
import mg.univ.inscription.dao.EspaceDao;
import mg.univ.inscription.dao.InscritDao;
import mg.univ.inscription.dao.PieceDao;
import mg.univ.inscription.dao.AdmisDao;
import mg.univ.inscription.dao.jdbc.AdmisDaoJdbc;
import mg.univ.inscription.dao.jdbc.Connexions;
import mg.univ.inscription.dao.jdbc.CorrectionDaoJdbc;
import mg.univ.inscription.dao.jdbc.DossierDaoJdbc;
import mg.univ.inscription.dao.jdbc.EspaceDaoJdbc;
import mg.univ.inscription.dao.jdbc.InscritDaoJdbc;
import mg.univ.inscription.dao.jdbc.PieceDaoJdbc;
import mg.univ.inscription.service.CompletudeService;
import mg.univ.inscription.service.CompletudeServiceImpl;
import mg.univ.inscription.service.DossierService;
import mg.univ.inscription.service.DossierServiceImpl;
import mg.univ.inscription.service.FiliereService;
import mg.univ.inscription.service.FiliereServiceImpl;
import mg.univ.inscription.service.PieceService;
import mg.univ.inscription.service.PieceServiceImpl;
import mg.univ.inscription.service.SoumissionService;
import mg.univ.inscription.service.SoumissionServiceImpl;
import mg.univ.inscription.web.Services;

@WebListener
public class InitialisationListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent evenement) {
        try {
            executer(Connexions.temp(), Schema.ddlTemp());
            executer(Connexions.officiel(), Schema.ddlOfficiel());
        } catch (SQLException e) {
            throw new IllegalStateException("Initialisation des bases d’inscription impossible", e);
        }
        AdmisDao admis = new AdmisDaoJdbc();
        EspaceDao espace = new EspaceDaoJdbc();
        DossierDao dossier = new DossierDaoJdbc();
        PieceDao piece = new PieceDaoJdbc();
        PieceService pieces = new PieceServiceImpl(piece);
        CompletudeService completude = new CompletudeServiceImpl();
        Services.initialiser(espace,
            new FiliereServiceImpl(admis, dossier, pieces, completude),
            new DossierServiceImpl(dossier, new CorrectionDaoJdbc()),
            pieces, completude,
            new SoumissionServiceImpl(pieces, completude, new InscritDaoJdbc(piece), dossier, piece));
    }

    private void executer(Connection connexion, java.util.List<String> ddl) throws SQLException {
        try (Connection cn = connexion; Statement st = cn.createStatement()) {
            for (String instruction : ddl) st.execute(instruction);
        }
    }
}
