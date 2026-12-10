package mg.scolarite.inscription.modele;

public final class EntreeFiliere {
    private final String cle, libelle, numeroInscription;
    private final boolean admise, soumise, verrouillee, selectionnee;
    private final int pourcentage;

    public EntreeFiliere(String cle, String libelle, boolean admise, boolean soumise,
                         boolean verrouillee, boolean selectionnee, int pourcentage, String numeroInscription) {
        this.cle = cle;
        this.libelle = libelle;
        this.admise = admise;
        this.soumise = soumise;
        this.verrouillee = verrouillee;
        this.selectionnee = selectionnee;
        this.pourcentage = pourcentage;
        this.numeroInscription = numeroInscription;
    }

    public String getCle() { return cle; }
    public String getLibelle() { return libelle; }
    public boolean isAdmise() { return admise; }
    public boolean isSoumise() { return soumise; }
    public boolean isVerrouillee() { return verrouillee; }
    public boolean isSelectionnee() { return selectionnee; }
    public int getPourcentage() { return pourcentage; }
    public String getNumeroInscription() { return numeroInscription; }
}
