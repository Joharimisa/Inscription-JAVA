package mg.scolarite.inscription.modele;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class ChampVue 
{
    private final Champ champ;
    private final String valeur;
    private final boolean manquant;

    public ChampVue(Champ champ, String valeur, boolean manquant) {
        this.champ = champ;
        this.valeur = valeur;
        this.manquant = manquant;
    }

    public String getKey() { return champ.getKey(); }
    public String getLabel() { return champ.getLabel(); }
    public String getType() { return champ.getType(); }
    public int getMax() { return champ.getMax(); }
    public boolean isRequis() { return champ.isRequis(); }
    public boolean isM1() { return champ.isM1(); }
    public boolean isModifiable() { return champ.isModifiable(); }
    public boolean isManquant() { return manquant; }
    public String getValeur() { return valeur == null ? "" : valeur; }
    public boolean isVide() { return valeur == null || valeur.trim().isEmpty(); }

    public String getAffichage() {
        if (isVide()) return "";
        if ("DATE".equals(champ.getType())) {
            try {
                return LocalDate.parse(valeur).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (DateTimeParseException e) {
                return valeur;
            }
        }
        if ("SEXE".equals(champ.getType()) && "Feminin".equals(valeur)) return "Féminin";
        return valeur;
    }
}
