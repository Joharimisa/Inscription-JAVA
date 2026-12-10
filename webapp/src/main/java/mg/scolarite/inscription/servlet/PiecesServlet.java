package mg.scolarite.inscription.servlet;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import mg.scolarite.inscription.config.Constantes;
import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.config.ReglesMetier;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.util.Flash;
import mg.scolarite.inscription.service.Services;

@WebServlet("/inscription/espace/pieces")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = ReglesMetier.TAILLE_MAX,
                 maxRequestSize = 6L * 1024 * 1024)
public class PiecesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String action = req.getParameter(Constantes.PARAM_ACTION);
        try {
            Dossier dossier = Contexte.dossier(req);
            if (Constantes.ACTION_SANS_CIN.equals(action)) {
                Services.dossiers().sansCin(dossier, "on".equals(req.getParameter(Constantes.PARAM_SANS_CIN)));
                Flash.ok(session, Messages.OK_SANS_CIN);
            } else if (Constantes.ACTION_UPLOAD.equals(action)) {
                televerser(req, dossier);
                Flash.ok(session, Messages.OK_UPLOAD);
            } else {
                throw new IllegalArgumentException(Messages.ERREUR_ACTION);
            }
        } catch (IllegalStateException e) {
            Flash.erreur(session, Messages.ERREUR_TAILLE);
        } catch (IllegalArgumentException e) {
            Flash.erreur(session, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("Erreur SQL (pièces)", e);
            Flash.erreur(session, Messages.ERREUR_TECHNIQUE);
        }
        resp.sendRedirect(Contexte.url(req, Constantes.SECTION_PIECES));
    }

    private void televerser(HttpServletRequest req, Dossier dossier) throws IOException, ServletException, SQLException {
        Part part = req.getPart(Constantes.PARAM_FICHIER);
        if (part == null || part.getSize() == 0)
            throw new IllegalArgumentException(Messages.ERREUR_FICHIER_ABSENT);
        byte[] donnees;
        try (InputStream entree = part.getInputStream()) {
            donnees = entree.readNBytes((int) ReglesMetier.TAILLE_MAX + 1);
        }
        Services.pieces().deposer(dossier, req.getParameter(Constantes.PARAM_CODE),
            part.getSubmittedFileName(), donnees);
    }
}
