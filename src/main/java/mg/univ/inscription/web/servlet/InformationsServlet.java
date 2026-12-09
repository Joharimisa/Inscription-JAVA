package mg.univ.inscription.web.servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mg.univ.inscription.config.Constantes;
import mg.univ.inscription.config.Messages;
import mg.univ.inscription.modele.Dossier;
import mg.univ.inscription.web.Flash;
import mg.univ.inscription.web.Services;

@WebServlet("/espace/informations")
public class InformationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String action = req.getParameter(Constantes.PARAM_ACTION);
        try {
            Dossier dossier = Contexte.dossier(req);
            if (Constantes.ACTION_CORRIGER.equals(action)) {
                Services.dossiers().corriger(dossier, req.getParameter(Constantes.PARAM_CHAMP),
                    req.getParameter(Constantes.PARAM_VALEUR), req.getParameter(Constantes.PARAM_MOTIF));
                Flash.ok(session, Messages.OK_CORRECTION);
            } else if (Constantes.ACTION_CONFIRMER.equals(action)) {
                Services.dossiers().confirmer(dossier);
                Flash.ok(session, Messages.OK_CONFIRMATION);
            } else {
                throw new IllegalArgumentException(Messages.ERREUR_ACTION);
            }
        } catch (IllegalArgumentException e) {
            Flash.erreur(session, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("Erreur SQL (informations)", e);
            Flash.erreur(session, Messages.ERREUR_TECHNIQUE);
        }
        resp.sendRedirect(Contexte.url(req, Constantes.SECTION_INFORMATIONS));
    }
}
