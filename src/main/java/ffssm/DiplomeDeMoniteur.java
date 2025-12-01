/**
 * @(#) Moniteur.java
 */
package ffssm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DiplomeDeMoniteur {

    private final int numeroDiplome;
    private final Plongeur possesseur;

    private List<Embauche> emplois = new ArrayList<>();

    public DiplomeDeMoniteur(Plongeur possesseur, int numeroDiplome) {
        this.numeroDiplome = numeroDiplome;
        this.possesseur = possesseur;
    }

    /**
     * Si ce moniteur n'a pas d'embauche, ou si sa dernière embauche est terminée,
     * ce moniteur n'a pas d'employeur.
     * @return l'employeur actuel de ce moniteur ou null s'il n'en a pas
     */
    public Club employeurActuel() {
         // Retourne le club de la dernière embauche si elle n'a pas de date de fin
        if (emplois.isEmpty()) return null;
        Embauche last = emplois.get(emplois.size() - 1);
        if (last.getFin() == null) {
            // Embauche en cours : il faut retrouver l'employeur. Embauche ne stocke pas l'employeur, donc on modifie Embauche ultérieurement.
            return last.getEmployeur();
        }
        return null;
    }
    
    /**
     * Enregistrer une nouvelle embauche pour cet employeur
     * @param employeur le club employeur
     * @param debutNouvelle la date de début de l'embauche
     */
    public void nouvelleEmbauche(Club employeur, LocalDate debutNouvelle) {   
         // Terminer l'embauche en cours si existante
        if (!emplois.isEmpty()) {
            Embauche last = emplois.get(emplois.size() - 1);
            if (last.getFin() == null) {
                last.setFin(debutNouvelle.minusDays(1));
            }
        }
        Embauche e = new Embauche(debutNouvelle, this, employeur);
        emplois.add(e);
    }

    public List<Embauche> emplois() {
         // Retourne la liste des emplois
        return emplois;
    }

}
