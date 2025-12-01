package ffssm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Plongeur extends Personne {

    private List<Licence> licences = new ArrayList<>();

    public Plongeur(String nom) {
        super(nom);
    }

    public void ajouteLicence(Licence l) {
        if (l != null) licences.add(l);
    }

    public Licence derniereLicence() {
        if (licences.isEmpty()) return null;
        return licences.get(licences.size() - 1);
    }

    public Licence licenceValide(LocalDate d) {
        for (int i = licences.size() - 1; i >= 0; i--) {
            Licence l = licences.get(i);
            if (l.estValide(d)) return l;
        }
        return null;
    }

}
