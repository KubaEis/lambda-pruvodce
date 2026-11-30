package lambdy;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Pomocné metody testů: zachytí text, který kód vypíše na {@code System.out},
 * aby ho šlo porovnat s očekávaným výstupem z prezentací.
 */
public final class TestPomucky {

    private TestPomucky() {
    }

    /**
     * Spustí kód a vrátí vše, co vypsal na standardní výstup.
     * Konce řádků jsou sjednoceny na {@code \n}, aby testy fungovaly na Windows i Linuxu.
     */
    public static String zachyt(Runnable kod) {
        PrintStream puvodni = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream nahradni = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(nahradni);
            kod.run();
        } finally {
            System.setOut(puvodni);   // vždy obnovit původní výstup
        }
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    /** Vrátí řádky zachyceného výstupu (poslední koncový řádek se neposuzuje). */
    public static List<String> radky(Runnable kod) {
        String text = zachyt(kod);
        if (text.isEmpty()) {
            return List.of();
        }
        String[] casti = text.split("\n", -1);          // za posledním \n vznikne prázdný prvek
        return List.of(casti).subList(0, casti.length - 1);
    }
}
