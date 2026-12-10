package mg.scolarite.inscription.servlet;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import mg.scolarite.inscription.config.Constantes;
import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.modele.Candidature;
import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.service.Services;

public final class Contexte {
    private Contexte() {}

    public static String filiere(HttpServletRequest requete) {
        HttpSession session = requete.getSession(false);
        String courante = session == null ? null : (String) session.getAttribute(Constantes.SESSION_FILIERE);
        return courante != null ? courante : requete.getParameter(Constantes.PARAM_FILIERE);
    }

    public static Dossier dossier(HttpServletRequest requete) throws SQLException {
        HttpSession session = requete.getSession(false);
        String niveau = (String) session.getAttribute(Constantes.SESSION_NIVEAU);
        String bac = (String) session.getAttribute(Constantes.SESSION_BAC);
        Candidature candidature = Services.filieres().autorisee(niveau, bac, filiere(requete));
        if (candidature == null) throw new IllegalArgumentException(Messages.ERREUR_FILIERE);
        return Services.filieres().ouvrir(niveau, bac, candidature);
    }

    public static String url(HttpServletRequest requete, String section) {
        String filiere = filiere(requete);
        if (filiere == null) filiere = "";
        return requete.getContextPath() + Constantes.URL_ESPACE + "?section=" + section
            + "&filiere=" + URLEncoder.encode(filiere, StandardCharsets.UTF_8);
    }
}
