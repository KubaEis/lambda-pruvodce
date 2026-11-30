package lambdy.dil04;

import static lambdy.TestPomucky.radky;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class Lekce04Test {

    @Test
    void ukazkaTiskVypiseJavaTrikrat() {
        assertEquals(List.of("Java", "Java", "Java"), radky(Lekce04::ukazkaTisk));
    }

    @Test
    void ctyriTvaryDajiStejnyVysledekJakoLambdy() {
        assertEquals(List.of("42", "42", "Ahoj", "Ahoj", "4", "4", "[]", "[]"), radky(Lekce04::ukazkaCtyriTvary));
    }

    @Test
    void odkudSeVezmeObjekt() {
        assertEquals(List.of("4", "0"), radky(Lekce04::ukazkaOdkudObjekt));
    }

    @Test
    void ulohaCtyriJedna() {
        assertEquals(List.of("Java", "0", "true"), radky(Lekce04::reference));
    }

    @Test
    void referenceNaPevnyRetezecPorovnavaBezOhleduNaVelikostPismen() {
        java.util.function.Predicate<String> same = "JAVA"::equalsIgnoreCase;
        assertTrue(same.test("java"));
        assertFalse(same.test("jav"));
    }

    @Test
    void biPredicateSDvemaVstupy() {
        BiPredicate<String, String> same = String::equalsIgnoreCase;
        assertTrue(same.test("java", "JAVA"));
        assertFalse(same.test("java", "Jav"));
        assertEquals(List.of("true", "false"), radky(Lekce04::ukazkaBiPredicate));
    }

    @Test
    void ulohaCtyriTriTovarny() {
        assertEquals(List.of("Jana", "[A]", "[]"), radky(Lekce04::tovarny));
    }

    @Test
    void kazdeGetVytvoriNezavislySeznam() {
        Supplier<List<String>> tovarna = ArrayList::new;
        List<String> prvni = tovarna.get();
        List<String> druhy = tovarna.get();
        assertNotSame(prvni, druhy);
        prvni.add("A");
        assertEquals(List.of("A"), prvni);
        assertTrue(druhy.isEmpty());
    }

    @Test
    void studentNewVytvoriStudentaSDanymJmenem() {
        Function<String, Student> f = Student::new;
        Student s = f.apply("Eva");
        assertEquals("Eva", s.getName());
        assertNotSame(s, f.apply("Eva"));
    }

    @Test
    void konstruktorSeVolaAzPriApply() {
        List<String> r = radky(Lekce04::ukazkaKdySeVolaKonstruktor);
        assertEquals("Reference vytvořena, konstruktor se zatím nevolal.", r.get(0));
        assertEquals("  konstruktor Hlasic(A) byl zavolán", r.get(1));
        assertEquals("  konstruktor Hlasic(B) byl zavolán", r.get(2));
        assertEquals("true", r.get(3));
    }

    @Test
    void trideniPodleDelky() {
        assertEquals(List.of("[a, pes, kocka]"), radky(Lekce04::trideni));
        List<String> words = new ArrayList<>(List.of("kocka", "pes", "a"));
        Lekce04.seradPodleDelky(words);
        assertEquals(List.of("a", "pes", "kocka"), words);
    }

    @Test
    void trideniPrazdnehoSeznamuAStejneDelky() {
        List<String> prazdny = new ArrayList<>();
        Lekce04.seradPodleDelky(prazdny);
        assertTrue(prazdny.isEmpty());
        List<String> stejne = new ArrayList<>(List.of("pes", "les", "dub"));
        Lekce04.seradPodleDelky(stejne);
        assertEquals(List.of("pes", "les", "dub"), stejne);   // třídění je stabilní
    }

    @Test
    void comparingIntPracujeSKlicemNeSHotovymKomparatorem() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        assertTrue(byLength.compare("a", "pes") < 0);
        assertEquals(0, byLength.compare("pes", "les"));
    }
}
