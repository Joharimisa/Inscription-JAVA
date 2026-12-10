package mg.scolarite.inscription.filtre;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

public class EncodageFiltre implements Filter {
    @Override
    public void doFilter(ServletRequest requete, ServletResponse reponse, FilterChain chaine)
            throws IOException, ServletException {
        ((HttpServletRequest) requete).setCharacterEncoding("UTF-8");
        chaine.doFilter(requete, reponse);
    }
}
