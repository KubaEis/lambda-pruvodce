package lambdy.dil02;

import static lambdy.TestPomucky.radky;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class Lekce02Test {

    private static final List<String> VSTUP = List.of("Ahoj", "", "Afrika", "Java", "Ahoj");

    @Test
    void vsechnyTriZapisyDajiStejnyVysledek() {
        assertEquals(List.of(4, 6), Lekce02.delkySlovFor(VSTUP));
        assertEquals(List.of(4, 6), Lekce02.delkySlovForEach(VSTUP));
        assertEquals(List.of(4, 6), Lekce02.delkySlovStream(VSTUP));
    }

    @Test
    void prazdnyVstupDaPrazdnyVysledek() {
        assertEquals(List.of(), Lekce02.delkySlovFor(List.of()));
        assertEquals(List.of(), Lekce02.delkySlovForEach(List.of()));
        assertEquals(List.of(), Lekce02.delkySlovStream(List.of()));
    }

    @Test
    void ulohaDvaJedna() {
        assertEquals(List.of("[4, 6]", "[]"), radky(Lekce02::delkySlov));
    }

    @Test
    void streamVybereJenSlovaZacinajiciaVelkymA() {
        assertEquals(List.of(), Lekce02.delkySlovStream(List.of("ahoj", "africa")));
    }

    @Test
    void souctyDavajiOcekavanyVysledek() {
        assertEquals(List.of("5050", "5050"), radky(Lekce02::ukazkaSoucet));
        assertEquals(List.of("15", "15"), radky(Lekce02::ukazkaImperativni));
        assertEquals(List.of("20"), radky(Lekce02::ukazkaZdrojTransformaceVysledek));
    }

    @Test
    void cistaAnecistaFunkce() {
        assertEquals(List.of("25", "25", "1", "2"), radky(Lekce02::ukazkaCistyVypocet));
        assertEquals(25, Lekce02.ctverec(5));
    }

    @Test
    void vedlejsiUcinekLambdyUlozilJmeno() {
        assertEquals(List.of("[Eva]"), radky(Lekce02::ukazkaVedlejsiUcinek));
    }

    @Test
    void streamNemeniZdrojAcyklusPuvodniSeznamMeni() {
        assertEquals(List.of("[2, 4, 6]", "[1, 2, 3, 4, 5, 6]", "[2, 4, 6]"),
                radky(Lekce02::ukazkaModifikaceKolekci));
    }

    @Test
    void slovaCyklemIStreamem() {
        assertEquals(List.of("Ahoj", "Afrika", "Ahoj", "Afrika"), radky(Lekce02::ukazkaSlova));
    }

    @Test
    void duplicityCyklemIStreamem() {
        List<String> r = radky(Lekce02::ukazkaDuplicity);
        assertEquals("[1, 2, 3]", r.get(0));
        assertEquals("[1, 2, 3]", r.get(1));
        assertTrue(r.get(2).contains("UnsupportedOperationException"));
        assertEquals("[1, 2, 3, 4]", r.get(3));
    }

    @Test
    void toListVraciNemenitelnySeznam() {
        List<Integer> vysledek = List.of(1, 2, 2).stream().distinct().toList();
        assertThrows(UnsupportedOperationException.class, () -> vysledek.add(4));
    }

    @Test
    void streamSeDaPouzitJenJednou() {
        Stream<String> s = VSTUP.stream().filter(x -> x.startsWith("A"));
        assertEquals(3, s.count());
        assertThrows(IllegalStateException.class, s::count);
    }

    @Test
    void streamJeLinyPrvkySeZpracujiAzTerminalniOperaci() {
        List<String> r = radky(Lekce02::ukazkaLinost);
        assertEquals("Stream je vytvořen, zatím se žádný prvek nezpracoval.", r.get(0));
        assertTrue(r.get(1).startsWith("  zpracovávám"));
        assertTrue(r.contains("Počet: 2"));
    }

    @Test
    void paralelniSoucetJeStejnyJakoSekvencni() {
        List<String> r = radky(Lekce02::ukazkaParalelni);
        assertEquals(List.of("500500", "500500", "500500"), r.subList(0, 3));
        // Další dva řádky jsou záměrně nedeterministické, neověřujeme jejich hodnotu.
    }
}
