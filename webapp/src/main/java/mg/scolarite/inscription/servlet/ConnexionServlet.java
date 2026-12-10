package mg.scolarite.inscription.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mg.scolarite.inscription.config.Constantes;
import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.util.Jetons;
import mg.scolarite.inscription.util.Flash;
import mg.scolarite.inscription.service.Services;

@WebServlet("/inscription/connexion")
public class ConnexionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(true);
        Flash.lire(req, session);
        String jeton = (String) session.getAttribute(Constantes.SESSION_CSRF);
        if (jeton == null) {
            jeton = Jetons.nouveau();
            session.setAttribute(Constantes.SESSION_CSRF, jeton);
        }
        req.setAttribute(Constantes.REQ_CSRF, jeton);
        req.getRequestDispatcher(Constantes.JSP_CONNEXION).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String niveau = req.getParameter(Constantes.PARAM_NIVEAU);
        String bac = req.getParameter(Constantes.PARAM_BAC);
        bac = bac == null ? "" : bac.trim();
        String retour = req.getContextPath() + Constantes.URL_CONNEXION;

        try {
            if (!"L1".equals(niveau) && !"M1".equals(niveau))
                throw new IllegalArgumentException(Messages.ERREUR_NIVEAU);
            if (!ReglesMetier.BAC.matcher(bac).matches())
                throw new IllegalArgumentException(Messages.ERREUR_BAC);
            if (Services.filieres().candidatures(niveau, bac).isEmpty())
                throw new IllegalArgumentException(Messages.ERREUR_CANDIDATURE);
            Services.espace().creer(niveau, bac);
        } catch (IllegalArgumentException e) {
            Flash.erreur(session, e.getMessage());
            resp.sendRedirect(retour);
            return;
        } catch (SQLException e) {
            getServletContext().log("Erreur SQL (connexion)", e);
            Flash.erreur(session, Messages.ERREUR_SERVICE);
            resp.sendRedirect(retour);
            return;
        }

        session.invalidate();
        HttpSession nouvelle = req.getSession(true);
        nouvelle.setMaxInactiveInterval(30 * 60);
        nouvelle.setAttribute(Constantes.SESSION_NIVEAU, niveau);
        nouvelle.setAttribute(Constantes.SESSION_BAC, bac);
        nouvelle.setAttribute(Constantes.SESSION_CSRF, Jetons.nouveau());

        String cle = null;
        try {
            cle = Services.filieres().cleUniqueAdmise(niveau, bac);
        } catch (SQLException e) {
            getServletContext().log("Erreur SQL (filières)", e);
        }
        String cible = cle == null ? Constantes.URL_ESPACE
            : Constantes.URL_ESPACE + "?filiere=" + URLEncoder.encode(cle, StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + cible);
    }
}
