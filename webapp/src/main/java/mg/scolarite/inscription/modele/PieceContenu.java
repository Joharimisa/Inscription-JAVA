package mg.scolarite.inscription.modele;

import java.sql.Timestamp;

public final class PieceContenu {
    public final String code, nom, mime;
    public final byte[] data;
    public final long taille;
    public final Timestamp dateDepot;

    public PieceContenu(String code, String nom, String mime, byte[] data, long taille, Timestamp dateDepot) {
        this.code = code;
        this.nom = nom;
        this.mime = mime;
        this.data = data;
        this.taille = taille;
        this.dateDepot = dateDepot;
    }
}
