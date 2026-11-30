package lambdy.dil01;

import static lambdy.TestPomucky.radky;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class Lekce01Test {

    @Test
    void ukazkaRunnableVypiseAhojDvakrat() {
        assertEquals(List.of("Ahoj", "Ahoj"), radky(Lekce01::ukazkaRunnable));
    }

    @Test
    void vytvoreniLambdyJenePuvodniSpusteni() {
        assertEquals(List.of("A", "B", "B"), radky(Lekce01::ukazkaVytvoreniASpusteni));
    }

    @Test
    void runnablePrinterVypiseTriRadky() {
        assertEquals(List.of("Welcome", "Java", ""), radky(Lekce01::runnablePrinter));
    }

    @Test
    void concatenatorSpojiAProtoleZvladnePrazdnyVstup() {
        Concatenator c = (a, b) -> a + b;
        assertEquals("AB", c.concat("A", "B"));
        assertEquals("B", c.concat("", "B"));
        assertEquals(List.of("AB", "B"), radky(Lekce01::spojeni));
    }

    @Test
    void kalkulackaDavaOcekavaneVysledky() {
        Calculator add = (a, b) -> a + b;
        Calculator multiply = (a, b) -> a * b;
        Calculator subtract = (a, b) -> a - b;
        assertEquals(14, add.compute(10, 4));
        assertEquals(40, multiply.compute(10, 4));
        assertEquals(6, subtract.compute(10, 4));
        assertEquals(-2, add.compute(-2, 0));
        assertEquals(0, multiply.compute(-2, 0));
        assertEquals(-2, subtract.compute(-2, 0));
        assertEquals(List.of("14", "40", "6", "-2", "0", "-2"), radky(Lekce01::kalkulacka));
    }

    @Test
    void teloLambdyVyrazoveIBlokove() {
        assertEquals(List.of("5", "7", "7", "4"), radky(Lekce01::ukazkaTeloLambdy));
    }

    @Test
    void stejnyZapisMaPodleCiloveHoTypuJinyVyznam() {
        assertEquals(List.of("5", "23"), radky(Lekce01::ukazkaCilovyTyp));
    }

    @Test
    void porovnaniDelekMaOcekavanaZnamenka() {
        List<String> radky = radky(Lekce01::porovnaniDelek);
        assertEquals(3, radky.size());
        assertTrue(Integer.parseInt(radky.get(0)) < 0);
        assertTrue(Integer.parseInt(radky.get(1)) < 0);
        assertEquals(0, Integer.parseInt(radky.get(2)));
    }

    @Test
    void odcitaniKomparatoruPretekaAIntegerCompareNe() {
        int velke = Integer.MAX_VALUE;
        int male = -1;
        assertTrue(velke - male < 0, "odčítání přeteče a dá chybné záporné znaménko");
        assertTrue(Integer.compare(velke, male) > 0);
        Comparator<Integer> cmp = (a, b) -> Integer.compare(a, b);
        assertEquals(-1, cmp.compare(5, 10));
        assertEquals(0, cmp.compare(5, 5));
    }

    @Test
    void formatovaniPouzivaTomAPrazdneJmeno() {
        assertEquals(List.of(
                "Hello, Tom", "WELCOME, TOM", "User: Tom",
                "Hello, ", "WELCOME, ", "User: "), radky(Lekce01::formatovani));
    }

    @Test
    void thisVLambdeOdkazujeNaOkoliAVAnonymniTridePatriJineInstanci() {
        List<String> r = radky(Lekce01::ukazkaThis);
        assertEquals("this v anonymní třídě: instance anonymní třídy", r.get(0));
        assertEquals("Okoli.this z anonymní třídy: vnější objekt Okoli", r.get(1));
        assertEquals("this v lambdě: vnější objekt Okoli", r.get(2));
        assertEquals(List.of("Spuštění č. 1", "Spuštění č. 2"), r.subList(3, 5));
    }

    @Test
    void varAPodtrzitkoFunguje() {
        assertEquals(List.of("7", "Hotovo"), radky(Lekce01::ukazkaVarAPodtrzitko));
    }

    @Test
    void katalogObsahujeVsechnyUlohyDilu() {
        assertTrue(Lekce01.katalog().keySet().containsAll(List.of("1.1", "1.2", "1.3", "1.4", "1.5")));
    }
}
