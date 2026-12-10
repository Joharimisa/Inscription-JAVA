package mg.scolarite.inscription.modele;

public final class Champ 
{
    private final String key, label, type;
    private final int max;
    private final boolean requis, m1, modifiable;

    public Champ(String key, String label, String type, int max, boolean requis, boolean m1, boolean modifiable) {
        this.key = key;
        this.label = label;
        this.type = type;
        this.max = max;
        this.requis = requis;
        this.m1 = m1;
        this.modifiable = modifiable;
    }

    public String getKey() { return key; }
    public String getLabel() { return label; }
    public String getType() { return type; }
    public int getMax() { return max; }
    public boolean isRequis() { return requis; }
    public boolean isM1() { return m1; }
    public boolean isModifiable() { return modifiable; }
}
