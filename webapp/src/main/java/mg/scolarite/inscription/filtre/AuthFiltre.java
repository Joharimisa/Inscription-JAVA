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

public class AuthFiltre implements Filter {
    @Override
    public void doFilter(ServletRequest requete, ServletResponse reponse, FilterChain chaine)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) requete;
        HttpSession session = http.getSession(false);
        if (session == null || session.getAttribute(Constantes.SESSION_BAC) == null
                || session.getAttribute(Constantes.SESSION_NIVEAU) == null) {
            ((HttpServletResponse) reponse).sendRedirect(http.getContextPath() + Constantes.URL_CONNEXION);
            return;
        }
        chaine.doFilter(requete, reponse);
    }
}
