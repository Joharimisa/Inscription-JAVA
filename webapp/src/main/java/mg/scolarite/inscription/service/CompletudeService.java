package mg.scolarite.inscription.service;

import java.util.List;

import mg.scolarite.inscription.modele.Dossier;
import mg.scolarite.inscription.modele.Etat;
import mg.scolarite.inscription.modele.PieceVue;

public interface CompletudeService 
{
    Etat etat(Dossier dossier, List<PieceVue> pieces);
}
