package mg.scolarite.inscription.filtre;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import mg.scolarite.inscription.config.Constantes;
import mg.scolarite.inscription.config.Messages;
import mg.scolarite.inscription.util.Jetons;
import mg.scolarite.inscription.util.Flash;

public class CsrfFiltre implements Filter {
    @Override
    public void doFilter(ServletRequest requete, ServletResponse reponse, FilterChain chaine)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) requete;
        if ("POST".equalsIgnoreCase(http.getMethod())) {
            HttpSession session = http.getSession(false);
            String attendu = session == null ? null : (String) session.getAttribute(Constantes.SESSION_CSRF);
            if (!Jetons.valide(attendu, http.getParameter(Constantes.PARAM_CSRF))) {
                boolean connecte = session != null
                    && session.getAttribute(Constantes.SESSION_BAC) != null;
                if (session != null) Flash.erreur(session, Messages.SESSION_EXPIREE);
                ((HttpServletResponse) reponse).sendRedirect(http.getContextPath()
                    + (connecte ? Constantes.URL_ESPACE : Constantes.URL_CONNEXION));
                return;
            }
        }
        chaine.doFilter(requete, reponse);
    }
}
