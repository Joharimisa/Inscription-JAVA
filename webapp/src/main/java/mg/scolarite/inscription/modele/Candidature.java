package mg.scolarite.inscription.modele;

public final class Candidature 
{
    private final String numeroBacc, niveau, nom, prenom, mention, parcours;
    private final boolean admis;

    public Candidature(String numeroBacc, String niveau, String nom, String prenom,
                       String mention, String parcours, boolean admis)
    {
        this.numeroBacc = numeroBacc;
        this.niveau = niveau;
        this.nom = nom;
        this.prenom = prenom;
        this.mention = mention;
        this.parcours = parcours;
        this.admis = admis;
    }

    public String getNumeroBacc() { return numeroBacc; }
    public String getNiveau() { return niveau; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getMention() { return mention; }
    public String getParcours() { return parcours; }
    public boolean isAdmis() { return admis; }
    public String getCle() { return mention + "|" + parcours; }
    public String getLibelle() { return mention + " · " + parcours; }
}
