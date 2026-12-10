package mg.univ.inscription.service;

import java.util.List;

import mg.univ.inscription.modele.Dossier;
import mg.univ.inscription.modele.Etat;
import mg.univ.inscription.modele.PieceVue;

public interface CompletudeService 
{
    Etat etat(Dossier dossier, List<PieceVue> pieces);
}
