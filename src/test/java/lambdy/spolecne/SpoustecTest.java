package lambdy.spolecne;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;
import lambdy.TestPomucky;
import lambdy.spolecne.Spoustec.Ukazka;
import org.junit.jupiter.api.Test;

class SpoustecTest {

    private Map<String, Ukazka> katalog() {
        Map<String, Ukazka> k = new LinkedHashMap<>();
        k.put("a", new Ukazka("první", () -> System.out.println("A")));
        k.put("b", new Ukazka("druhá", () -> System.out.println("B")));
        return k;
    }

    @Test
    void bezArgumentuVypiseNabidkuANicNespusti() {
        String vystup = TestPomucky.zachyt(() -> Spoustec.spust("Lekce", katalog(), new String[]{}));
        assertTrue(vystup.contains("Dostupné ukázky"));
        assertTrue(vystup.contains("a  –  první"));
        assertTrue(!vystup.contains("=== a"));
    }

    @Test
    void spustiJenVybranouUkazku() {
        String vystup = TestPomucky.zachyt(() -> Spoustec.spust("Lekce", katalog(), new String[]{"b"}));
        assertTrue(vystup.contains("=== b – druhá ==="));
        assertTrue(vystup.contains("B\n"));
        assertTrue(!vystup.contains("=== a"));
    }

    @Test
    void argumentVseSpustiVsechnyVPoradiKatalogu() {
        String vystup = TestPomucky.zachyt(() -> Spoustec.spust("Lekce", katalog(), new String[]{"vse"}));
        assertTrue(vystup.indexOf("=== a") < vystup.indexOf("=== b"));
    }

    @Test
    void neznamyKlicVypiseHlaseniANabidku() {
        String vystup = TestPomucky.zachyt(() -> Spoustec.spust("Lekce", katalog(), new String[]{"x"}));
        assertTrue(vystup.startsWith("Neznámá ukázka: x"));
        assertEquals(1, vystup.split("Dostupné ukázky", -1).length - 1);
    }
}
