package mg.scolarite.inscription.modele;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Dossier {
    private final long id;
    private final String niveau, numeroBacc, mention, parcours;
    private final Map<String, String> valeurs = new LinkedHashMap<>();
    private boolean infosConfirmees, sansCin, soumis;
    private String numeroInscription;

    public Dossier(long id, String niveau, String numeroBacc, String mention, String parcours) {
        this.id = id;
        this.niveau = niveau;
        this.numeroBacc = numeroBacc;
        this.mention = mention;
        this.parcours = parcours;
    }

    public long getId() { return id; }
    public String getNiveau() { return niveau; }
    public String getNumeroBacc() { return numeroBacc; }
    public String getMention() { return mention; }
    public String getParcours() { return parcours; }
    public Map<String, String> getValeurs() { return valeurs; }
    public boolean isM1() { return "M1".equals(niveau); }
    public boolean isInfosConfirmees() { return infosConfirmees; }
    public boolean isSansCin() { return sansCin; }
    public boolean isSoumis() { return soumis; }
    public String getNumeroInscription() { return numeroInscription; }

    public void setInfosConfirmees(boolean v) { infosConfirmees = v; }
    public void setSansCin(boolean v) { sansCin = v; }
    public void setSoumis(boolean v) { soumis = v; }
    public void setNumeroInscription(String v) { numeroInscription = v; }
}
