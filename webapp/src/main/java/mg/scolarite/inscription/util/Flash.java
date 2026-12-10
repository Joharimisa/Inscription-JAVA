package mg.scolarite.inscription.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import mg.scolarite.inscription.config.Constantes;

public final class Flash {
    private Flash() {}

    public static void ok(HttpSession session, String message) {
        session.setAttribute(Constantes.SESSION_FLASH_OK, message);
    }

    public static void erreur(HttpSession session, String message) {
        session.setAttribute(Constantes.SESSION_FLASH_ERR, message);
    }

    public static void lire(HttpServletRequest requete, HttpSession session) {
        requete.setAttribute(Constantes.REQ_FLASH_OK, session.getAttribute(Constantes.SESSION_FLASH_OK));
        requete.setAttribute(Constantes.REQ_FLASH_ERR, session.getAttribute(Constantes.SESSION_FLASH_ERR));
        session.removeAttribute(Constantes.SESSION_FLASH_OK);
        session.removeAttribute(Constantes.SESSION_FLASH_ERR);
    }
}
