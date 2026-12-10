package mg.scolarite.inscription.modele;

import java.util.ArrayList;
import java.util.List;

public final class Etat {
    private boolean infosCompletes, infosConfirmees, piecesCompletes, complet;
    private int piecesRequises, piecesDeposees, pourcentage;
    private final List<String> champsManquants = new ArrayList<>();
    private final List<String> piecesManquantes = new ArrayList<>();

    public boolean isInfosCompletes() { return infosCompletes; }
    public boolean isInfosConfirmees() { return infosConfirmees; }
    public boolean isPiecesCompletes() { return piecesCompletes; }
    public boolean isComplet() { return complet; }
    public int getPiecesRequises() { return piecesRequises; }
    public int getPiecesDeposees() { return piecesDeposees; }
    public int getPourcentage() { return pourcentage; }
    public List<String> getChampsManquants() { return champsManquants; }
    public List<String> getPiecesManquantes() { return piecesManquantes; }

    public void setInfosCompletes(boolean v) { infosCompletes = v; }
    public void setInfosConfirmees(boolean v) { infosConfirmees = v; }
    public void setPiecesCompletes(boolean v) { piecesCompletes = v; }
    public void setComplet(boolean v) { complet = v; }
    public void setPiecesRequises(int v) { piecesRequises = v; }
    public void setPiecesDeposees(int v) { piecesDeposees = v; }
    public void setPourcentage(int v) { pourcentage = v; }
}
