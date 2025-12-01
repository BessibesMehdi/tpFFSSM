package ffssm;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class FFSSMTest {

    @Test
    public void testLicenceEstValide() {
        Plongeur p = new Plongeur("Dupont");
        Club c = new Club(null, "ClubA");
        Licence l = new Licence(p, "L1", LocalDate.of(2020, 1, 15), c);

        assertTrue(l.estValide(LocalDate.of(2020, 1, 15)), "Licence should be valid on delivery date");
        assertTrue(l.estValide(LocalDate.of(2021, 1, 15)), "Licence should be valid exactly one year later");
        assertFalse(l.estValide(LocalDate.of(2021, 1, 16)), "Licence should be invalid the day after one year");
    }

    @Test
    public void testPlongeeConformeEtNonConforme() {
        Plongeur p1 = new Plongeur("Alice");
        Plongeur p2 = new Plongeur("Bob");
        Club club = new Club(null, "ClubX");

        Licence lp1 = new Licence(p1, "A1", LocalDate.of(2021, 6, 2), club);
        Licence lp2 = new Licence(p2, "B1", LocalDate.of(2020, 5, 1), club);

        p1.ajouteLicence(lp1);
        p2.ajouteLicence(lp2);

        Plongee pl = new Plongee(new Site("S", "d"), null, LocalDate.of(2022, 6, 1), 20, 30);
        pl.ajouteParticipant(lp1);
        pl.ajouteParticipant(lp2);

        assertFalse(pl.estConforme(), "Plongee should not be conforme because p2 licence is expired");

        // Renew licence for p2
        Licence lp2new = new Licence(p2, "B2", LocalDate.of(2022, 1, 1), club);
        p2.ajouteLicence(lp2new);
        Plongee pl2 = new Plongee(new Site("S2", "d2"), null, LocalDate.of(2022, 6, 1), 20, 30);
        pl2.ajouteParticipant(lp1);
        pl2.ajouteParticipant(lp2new);

        assertTrue(pl2.estConforme(), "Plongee should be conforme when all licences are valid");
    }

    @Test
    public void testClubPlongeesNonConformes() {
        Plongeur p = new Plongeur("Judge");
        Club club = new Club(null, "ClubY");
        Licence lGood = new Licence(p, "G1", LocalDate.of(2022, 11, 1), club);
        Licence lBad = new Licence(p, "G2", LocalDate.of(2020, 1, 1), club);

        Plongee good = new Plongee(new Site("GoodSite", "ok"), null, LocalDate.of(2022, 12, 1), 10, 10);
        good.ajouteParticipant(lGood);

        Plongee bad = new Plongee(new Site("BadSite", "nok"), null, LocalDate.of(2022, 12, 1), 10, 10);
        bad.ajouteParticipant(lBad);

        club.organisePlongee(good);
        club.organisePlongee(bad);

        Set<Plongee> nonConformes = club.plongeesNonConformes();
        assertEquals(1, nonConformes.size());
        assertTrue(nonConformes.contains(bad));
    }

    @Test
    public void testDiplomeEtEmbauches() {
        Plongeur poss = new Plongeur("Moniteur");
        DiplomeDeMoniteur dipl = new DiplomeDeMoniteur(poss, 123);
        Club c1 = new Club(dipl, "C1");
        Club c2 = new Club(dipl, "C2");

        dipl.nouvelleEmbauche(c1, LocalDate.of(2020, 1, 1));
        assertEquals(c1, dipl.employeurActuel(), "Après première embauche, employeur actuel doit être c1");
        assertEquals(1, dipl.emplois().size());

        dipl.nouvelleEmbauche(c2, LocalDate.of(2022, 1, 1));
        assertEquals(c2, dipl.employeurActuel(), "Après nouvelle embauche, employeur actuel doit être c2");
        assertEquals(2, dipl.emplois().size());

        Embauche first = dipl.emplois().get(0);
        Embauche second = dipl.emplois().get(1);
        assertNotNull(first.getFin(), "Première embauche doit être terminée lors de la nouvelle embauche");
        assertEquals(LocalDate.of(2022, 1, 1).minusDays(1), first.getFin());
        assertNull(second.getFin(), "Embache courante ne doit pas avoir de date de fin");
    }

    @Test
    public void testPlongeurGestionLicences() {
        Plongeur p = new Plongeur("LicenceGuy");
        Club c = new Club(null, "ClubZ");
        Licence l1 = new Licence(p, "L1", LocalDate.of(2021, 5, 1), c);
        Licence l2 = new Licence(p, "L2", LocalDate.of(2022, 5, 1), c);

        p.ajouteLicence(l1);
        p.ajouteLicence(l2);

        assertEquals(l2, p.derniereLicence());
        assertEquals(l2, p.licenceValide(LocalDate.of(2022, 6, 1)));
        assertNull(p.licenceValide(LocalDate.of(2023, 6, 1)));
    }

}
