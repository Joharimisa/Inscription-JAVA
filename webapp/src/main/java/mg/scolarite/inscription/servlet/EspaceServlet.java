package mg.scolarite.inscription.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mg.scolarite.inscription.config.Constantes;
import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.modele.Candidature;
import mg.scolarite.inscription.modele.ChampVue;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.EntreeFiliere;
import mg.scolarite.inscription.modele.Etat;
import mg.scolarite.inscription.modele.PieceVue;
import mg.scolarite.inscription.util.Flash;
import mg.scolarite.inscription.service.Services;

@WebServlet("/inscription/espace")
public class EspaceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Set<String> SECTIONS = Set.of(
        Constantes.SECTION_SUIVI, Constantes.SECTION_INFORMATIONS,
        Constantes.SECTION_PAIEMENT, Constantes.SECTION_PIECES);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String niveau = (String) session.getAttribute(Constantes.SESSION_NIVEAU);
        String bac = (String) session.getAttribute(Constantes.SESSION_BAC);
        String demande = req.getParameter(Constantes.PARAM_FILIERE);
        String courante = (String) session.getAttribute(Constantes.SESSION_FILIERE);

        try {
            Candidature candidature = Services.filieres().autorisee(niveau, bac, demande);
            if (candidature != null) {
                session.setAttribute(Constantes.SESSION_FILIERE, demande);
            } else {
                boolean demandeeConnue = demande != null
                    && Services.filieres().candidatures(niveau, bac).stream()
                        .anyMatch(c -> c.getCle().equals(demande));
                if (demandeeConnue) Flash.erreur(session, Messages.ERREUR_FILIERE);
                candidature = Services.filieres().autorisee(niveau, bac, courante);
                if (candidature == null) {
                    String unique = Services.filieres().cleUniqueAdmise(niveau, bac);
                    if (unique != null) {
                        session.setAttribute(Constantes.SESSION_FILIERE, unique);
                        resp.sendRedirect(req.getContextPath() + Constantes.URL_ESPACE + "?filiere="
                            + URLEncoder.encode(unique, StandardCharsets.UTF_8));
                        return;
                    }
                }
            }
            String cle = candidature == null ? null : candidature.getCle();
            req.setAttribute(Constantes.REQ_FILIERE, cle);
            Flash.lire(req, session);
            req.setAttribute(Constantes.REQ_CSRF, session.getAttribute(Constantes.SESSION_CSRF));
            boolean listeVue = Services.espace().listeVue(niveau, bac);
            req.setAttribute(Constantes.REQ_LISTE_VUE, listeVue);
            req.setAttribute(Constantes.REQ_ENTREES, Services.filieres().entrees(niveau, bac, listeVue, cle));
            req.setAttribute(Constantes.REQ_CANDIDATURES, Services.filieres().candidatures(niveau, bac));

            Dossier dossier = candidature == null ? null
                : Services.filieres().ouvrir(niveau, bac, candidature);
            if (dossier != null) {
                req.setAttribute(Constantes.REQ_DOSSIER, dossier);
                req.setAttribute(Constantes.REQ_CHAMPS, Services.dossiers().vues(dossier));
                List<PieceVue> pieces = Services.pieces().pieces(dossier);
                req.setAttribute(Constantes.REQ_PIECES, pieces);
                req.setAttribute(Constantes.REQ_ETAT, Services.completude().etat(dossier, pieces));
            }
            String section = req.getParameter(Constantes.PARAM_SECTION);
            if (section == null || !SECTIONS.contains(section)) section = Constantes.SECTION_SUIVI;
            req.setAttribute(Constantes.REQ_SECTION, section);
            if (!listeVue) Services.espace().marquerVue(niveau, bac);
            req.getRequestDispatcher(Constantes.JSP_ESPACE).forward(req, resp);
        } catch (SQLException e) {
            getServletContext().log("Erreur SQL (espace)", e);
            Flash.erreur(session, Messages.ERREUR_SERVICE);
            resp.sendRedirect(req.getContextPath() + Constantes.URL_CONNEXION);
        }
    }
}
