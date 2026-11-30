package lambdy.dil03;

import static lambdy.TestPomucky.radky;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class Lekce03Test {

    @Test
    void consumerVypiseTextADelkuProJavaIPrazdnyRetezec() {
        assertEquals(List.of("Java", "4", "", "0"), radky(Lekce03::consumer));
    }

    @Test
    void consumerAndThenProvedeAkceVPoradi() {
        assertEquals(List.of("Java", "Java", "4", "[Eva]"), radky(Lekce03::ukazkaConsumer));
    }

    @Test
    void intervalOtevreneDolniAUzavreneHorniMeze() {
        assertEquals(List.of(
                "10: false, true", "11: true, false", "100: true, false", "101: false, true"),
                radky(Lekce03::interval));
    }

    @Test
    void predicateSkladaniAHranice() {
        Predicate<Integer> above10 = n -> n > 10;
        Predicate<Integer> atMost100 = n -> n <= 100;
        Predicate<Integer> inRange = above10.and(atMost100);
        assertFalse(inRange.test(10));
        assertTrue(inRange.test(11));
        assertTrue(inRange.test(100));
        assertFalse(inRange.test(101));
        assertTrue(inRange.negate().test(10));
    }

    @Test
    void ukazkaPredikatuMaOcekavaneVystupy() {
        assertEquals(List.of("false", "true", "true", "false", "true", "true", "false", "false"),
                radky(Lekce03::ukazkaPredikaty));
    }

    @Test
    void delkaRetezceJeVPovolenemRozsahuJenProSestAzDevet() {
        assertEquals(List.of("true", "false", "false"), radky(Lekce03::ukazkaHranice));
    }

    @Test
    void predicateNotAIsEqual() {
        assertTrue(Predicate.not((String s) -> s.isEmpty()).test("a"));
        assertTrue(Predicate.isEqual("Java").test("Java"));
        assertFalse(Predicate.isEqual("Java").test("java"));
    }

    @Test
    void skladaniFunkciAndThenACompose() {
        assertEquals(List.of("18", "14", "Vysledek: JAVA", "délka=4"), radky(Lekce03::ukazkaSkladaniFunkci));
    }

    @Test
    void transformaceMaTriOcekavaneVystupy() {
        assertEquals(List.of("Vysledek: JAVA", "Vysledek: ", "Java"), radky(Lekce03::transformace));
    }

    @Test
    void poradiAndThenAComposeSeLisi() {
        Function<Integer, Integer> plusDva = n -> n + 2;
        Function<Integer, Integer> krat3 = n -> n * 3;
        int andThenVysledek = plusDva.andThen(krat3).apply(4);   // (4 + 2) * 3
        int composeVysledek = plusDva.compose(krat3).apply(4);   // 4 * 3 + 2
        assertEquals(18, andThenVysledek);
        assertEquals(14, composeVysledek);
        Function<String, String> id = Function.identity();
        assertEquals("x", id.apply("x"));
    }

    @Test
    void znamkaNaTextMapujeJedenAzPetAMimoRozsahVyhodiVyjimku() {
        assertEquals("vyborne", Lekce03.ZNAMKA_NA_TEXT.apply(1));
        assertEquals("chvalitebne", Lekce03.ZNAMKA_NA_TEXT.apply(2));
        assertEquals("dobre", Lekce03.ZNAMKA_NA_TEXT.apply(3));
        assertEquals("dostatecne", Lekce03.ZNAMKA_NA_TEXT.apply(4));
        assertEquals("nedostatecne", Lekce03.ZNAMKA_NA_TEXT.apply(5));
        assertThrows(IllegalArgumentException.class, () -> Lekce03.ZNAMKA_NA_TEXT.apply(0));
        assertThrows(IllegalArgumentException.class, () -> Lekce03.ZNAMKA_NA_TEXT.apply(6));
    }

    @Test
    void dodavateleOvereniPouzeStabilnichVlastnosti() {
        List<String> r = radky(Lekce03::dodavatele);
        assertEquals("vyborne", r.get(0));
        assertEquals("nedostatecne", r.get(1));
        // náhodná známka: ověříme jen, že je jednou z pěti možných hodnot
        assertTrue(List.of("vyborne", "chvalitebne", "dobre", "dostatecne", "nedostatecne").contains(r.get(2)));
        // aktuální čas: ověříme jen tvar HH:mm, ne hodnotu
        assertTrue(r.get(3).matches("\\d{2}:\\d{2}"));
        assertEquals("09:05", r.get(4));
        assertEquals("Neplatná známka: znamka", r.get(5));
    }

    @Test
    void formatCasuHHmmDaDevetPetProLocalTime() {
        assertEquals("09:05", LocalTime.of(9, 5).format(DateTimeFormatter.ofPattern("HH:mm")));
    }

    @Test
    void supplierVytvariNovouHodnotuPriKazdemGet() {
        List<String> r = radky(Lekce03::ukazkaSupplier);
        assertEquals("Supplier je vytvořen.", r.get(0));
        assertEquals("  (tělo supplieru se právě provádí)", r.get(1));
        assertEquals("hodnota", r.get(2));
        assertEquals("A", r.get(3));
        assertEquals("", r.get(4));                     // druhý builder je jiný objekt
        for (int i = 5; i < 8; i++) {                   // kostka: 1 až 6
            int hod = Integer.parseInt(r.get(i));
            assertTrue(hod >= 1 && hod <= 6);
        }
        for (int i = 8; i < 10; i++) {                  // Math.random: [0, 1)
            double d = Double.parseDouble(r.get(i));
            assertTrue(d >= 0.0 && d < 1.0);
        }
    }

    @Test
    void rozsireneRozhraniDajiOcekavanyVystup() {
        assertEquals(List.of("Java", "4", "16", "0", "AB", "dobre", "true", "false"),
                radky(Lekce03::ukazkaRozsirena));
    }

    @Test
    void greetingVypiseTriRadkyAProNuluNic() {
        assertEquals(List.of("Ahoj", "Ahoj", "Ahoj"), radky(Lekce03::pozdrav));
        Greeting g = (text, count) -> {
            for (int i = 0; i < count; i++) {
                System.out.println(text);
            }
        };
        assertEquals(List.of(), radky(() -> g.repeat("x", 0)));
    }

    @Test
    void delitelNulouVyhodiArithmeticException() {
        Calculator divide = (a, b) -> a / b;
        assertEquals(3, divide.compute(7, 2));
        assertEquals(-3, divide.compute(-7, 2));
        assertThrows(ArithmeticException.class, () -> divide.compute(7, 0));
        assertEquals(List.of("3", "-3", "ArithmeticException: / by zero"), radky(Lekce03::ukazkaDeleni));
    }

    @Test
    void zpracovaniJmenVybereAVelkaPismena() {
        assertEquals(List.of("ADAM", "ALENA"), radky(Lekce03::jmena));
        assertEquals(List.of(), radky(() -> Lekce03.jmena(List.of())));
        assertEquals(List.of("AGNES"), radky(() -> Lekce03.jmena(List.of("agnes", "Agnes", "Bob"))));
    }

    @Test
    void funkcionalniRozhraniSDefaultAStatickouMetodou() {
        assertEquals(List.of("Text: Java", "Pripraveno", "z továrny"), radky(Lekce03::ukazkaFunkcionalniRozhrani));
    }

    @Test
    void localeRootDavaStejnyVysledekBezOhleduNaJazyk() {
        assertEquals("I", "i".toUpperCase(Locale.ROOT));
    }
}
