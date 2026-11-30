package lambdy.dil05;

import static lambdy.TestPomucky.radky;
import static lambdy.TestPomucky.zachyt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class Lekce05Test {

    @Test
    void lambdaZachytiHodnotuLimitu() {
        assertEquals(List.of("10"), radky(Lekce05::ukazkaLimit));
    }

    @Test
    void lambdaVidiNovyObsahStejnehoSeznamu() {
        assertEquals(List.of("[Eva, Adam]"), radky(Lekce05::ukazkaSeznam));
    }

    @Test
    void zmenaObsahuNeniZmenouReference() {
        List<String> names = new ArrayList<>(List.of("Eva"));
        List<String> reference = names;
        names.add("Adam");
        assertSame(reference, names);
        assertEquals(List.of("Eva", "Adam"), reference);
        assertEquals(List.of("[X, Y]"), radky(Lekce05::ukazkaNovaKolekce));
    }

    @Test
    void ulohaPetJednaOpravaVypiseDva() {
        List<String> r = radky(Lekce05::zachyceni);
        assertEquals("1", r.get(0));      // příklad A
        assertEquals("[A]", r.get(1));    // příklad C
        assertEquals("2", r.get(r.size() - 1));   // opravený příklad B
    }

    @Test
    void snapshotUchovaHodnotuPoPrvnimZvyseni() {
        int changing = 1;
        changing++;
        int snapshot = changing;
        changing++;
        assertEquals(3, changing);
        assertEquals(2, snapshot);
    }

    @Test
    void soucetCyklemAStreamemProNeprazdnyIPrazdnySeznam() {
        assertEquals(6, Lekce05.soucetCyklem(List.of(1, 2, 3)));
        assertEquals(6, Lekce05.soucetStreamem(List.of(1, 2, 3)));
        assertEquals(0, Lekce05.soucetCyklem(List.of()));
        assertEquals(0, Lekce05.soucetStreamem(List.of()));
        assertEquals(List.of("6", "6", "0", "0"), radky(Lekce05::soucet));
    }

    @Test
    void poleJakoDrzakMeniObsahAleNeReferenci() {
        assertEquals(List.of("6"), radky(Lekce05::ukazkaPoleJakoDrzak));
    }

    @Test
    void propojeniVybereAdamaAAlenu() {
        assertEquals(List.of("Adam", "Alena"), radky(Lekce05::propojeni));
    }

    @Test
    void vyberStudentyVraciStudentyAPrazdnyVstupDaPrazdnySeznam() {
        List<Student> studenti = new ArrayList<>();
        // vyberStudenty vypisuje jména; výpis zde zachytíme, aby neplnil konzoli testů
        String vystup = zachyt(() -> studenti.addAll(Lekce05.vyberStudenty(List.of("Eva", "", "Adam", "Alena"), "A")));
        assertEquals("Adam\nAlena\n", vystup);
        assertEquals(2, studenti.size());
        assertEquals("Adam", studenti.get(0).getName());
        assertEquals("Alena", studenti.get(1).getName());
        assertEquals(List.of(), radky(() -> Lekce05.vyberStudenty(List.of(), "A")));   // žádný výpis
    }

    @Test
    void jinyPrefixVybereJinaJmena() {
        List<Student> studenti = new ArrayList<>();
        zachyt(() -> studenti.addAll(Lekce05.vyberStudenty(List.of("Eva", "Evžen", "Adam"), "E")));
        assertEquals(2, studenti.size());
    }
}
