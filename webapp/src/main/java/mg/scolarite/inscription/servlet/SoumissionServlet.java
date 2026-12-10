package mg.scolarite.inscription.servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mg.scolarite.inscription.config.Constantes;
import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.util.Flash;
import mg.scolarite.inscription.service.Services;

@WebServlet("/inscription/espace/soumission")
public class SoumissionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        try {
            if (!"on".equals(req.getParameter(Constantes.PARAM_CERTIFIE)))
                throw new IllegalArgumentException(Messages.ERREUR_CERTIFICATION);
            Dossier dossier = Contexte.dossier(req);
            String numero = Services.soumission().soumettre(dossier);
            Flash.ok(session, Messages.soumission(numero));
        } catch (IllegalArgumentException e) {
            Flash.erreur(session, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("Erreur SQL (soumission)", e);
            Flash.erreur(session, Messages.ERREUR_TECHNIQUE);
        }
        resp.sendRedirect(Contexte.url(req, Constantes.SECTION_SUIVI));
    }
}
