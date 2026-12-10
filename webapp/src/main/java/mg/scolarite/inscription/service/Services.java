package mg.scolarite.inscription.service;

import mg.scolarite.inscription.service.CompletudeService;
import mg.scolarite.inscription.service.DossierService;
import mg.scolarite.inscription.service.FiliereService;
import mg.scolarite.inscription.service.PieceService;
import mg.scolarite.inscription.service.SoumissionService;
import mg.scolarite.inscription.dao.EspaceDao;

public final class Services {
    private Services() {}

    private static EspaceDao espace;
    private static FiliereService filieres;
    private static DossierService dossiers;
    private static PieceService pieces;
    private static CompletudeService completude;
    private static SoumissionService soumission;

    public static void initialiser(EspaceDao espace, FiliereService filieres, DossierService dossiers,
                                   PieceService pieces, CompletudeService completude, SoumissionService soumission) {
        Services.espace = espace;
        Services.filieres = filieres;
        Services.dossiers = dossiers;
        Services.pieces = pieces;
        Services.completude = completude;
        Services.soumission = soumission;
    }

    public static EspaceDao espace() { return espace; }
    public static FiliereService filieres() { return filieres; }
    public static DossierService dossiers() { return dossiers; }
    public static PieceService pieces() { return pieces; }
    public static CompletudeService completude() { return completude; }
    public static SoumissionService soumission() { return soumission; }
}
