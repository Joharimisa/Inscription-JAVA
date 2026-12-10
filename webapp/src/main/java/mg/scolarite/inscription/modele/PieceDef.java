package mg.scolarite.inscription.modele;

public final class PieceDef {
    private final String code, libelle;
    private final boolean requis, m1;

    public PieceDef(String code, String libelle, boolean requis, boolean m1) {
        this.code = code;
        this.libelle = libelle;
        this.requis = requis;
        this.m1 = m1;
    }

    public String getCode() { return code; }
    public String getLibelle() { return libelle; }
    public boolean isRequis() { return requis; }
    public boolean isM1() { return m1; }
}
