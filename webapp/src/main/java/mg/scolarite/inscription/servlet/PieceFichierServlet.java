package mg.scolarite.inscription.servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mg.scolarite.inscription.config.Constantes;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.PieceContenu;
import mg.scolarite.inscription.service.Services;

@WebServlet("/inscription/espace/piece")
public class PieceFichierServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Dossier dossier = Contexte.dossier(req);
            PieceContenu piece = Services.pieces().lire(dossier, req.getParameter(Constantes.PARAM_CODE));
            if (piece == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            resp.setContentType(piece.mime);
            resp.setContentLength(piece.data.length);
            resp.setHeader("Content-Disposition", "inline; filename=\"" + piece.nom + "\"");
            resp.getOutputStream().write(piece.data);
        } catch (SQLException e) {
            getServletContext().log("Erreur SQL (lecture pièce)", e);
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }
}
