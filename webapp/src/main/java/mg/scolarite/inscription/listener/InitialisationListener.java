package mg.scolarite.inscription.listener;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import mg.scolarite.inscription.config.Schema;
import mg.scolarite.inscription.dao.CorrectionDao;
import mg.scolarite.inscription.dao.DossierDao;
import mg.scolarite.inscription.dao.EspaceDao;
import mg.scolarite.inscription.dao.InscritDao;
import mg.scolarite.inscription.dao.PieceDao;
import mg.scolarite.inscription.dao.AdmisDao;
import mg.scolarite.inscription.dao.jdbc.AdmisDaoJdbc;
import mg.scolarite.inscription.dao.jdbc.Connexions;
import mg.scolarite.inscription.dao.jdbc.CorrectionDaoJdbc;
import mg.scolarite.inscription.dao.jdbc.DossierDaoJdbc;
import mg.scolarite.inscription.dao.jdbc.EspaceDaoJdbc;
import mg.scolarite.inscription.dao.jdbc.InscritDaoJdbc;
import mg.scolarite.inscription.dao.jdbc.PieceDaoJdbc;
import mg.scolarite.inscription.service.CompletudeService;
import mg.scolarite.inscription.service.CompletudeServiceImpl;
import mg.scolarite.inscription.service.DossierService;
import mg.scolarite.inscription.service.DossierServiceImpl;
import mg.scolarite.inscription.service.FiliereService;
import mg.scolarite.inscription.service.FiliereServiceImpl;
import mg.scolarite.inscription.service.PieceService;
import mg.scolarite.inscription.service.PieceServiceImpl;
import mg.scolarite.inscription.service.SoumissionService;
import mg.scolarite.inscription.service.SoumissionServiceImpl;
import mg.scolarite.inscription.service.Services;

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
