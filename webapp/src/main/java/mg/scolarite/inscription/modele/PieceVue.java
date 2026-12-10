package mg.scolarite.inscription.modele;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

public final class PieceVue {
    private final PieceDef def;
    private final boolean requis;
    private final String nomFichier, dateDepot;
    private final long taille;

    public PieceVue(PieceDef def, boolean requis, String nomFichier, long taille, Timestamp date) {
        this.def = def;
        this.requis = requis;
        this.nomFichier = nomFichier;
        this.taille = taille;
        this.dateDepot = date == null ? "" : date.toLocalDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getCode() { return def.getCode(); }
    public String getLibelle() { return def.getLibelle(); }
    public boolean isRequis() { return requis; }
    public boolean isDepose() { return nomFichier != null; }
    public String getNomFichier() { return nomFichier; }
    public long getTailleKo() { return Math.max(1, taille / 1024); }
    public String getDateDepot() { return dateDepot; }
}
