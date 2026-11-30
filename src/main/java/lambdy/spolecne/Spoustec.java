package lambdy.spolecne;

import java.util.Map;

/**
 * Pomocná třída, která umožňuje spouštět ukázky a úlohy z jedné lekce <b>jednotlivě</b>.
 *
 * <p>Každá lekce (Lekce01 až Lekce05, ProcviceniLambdy) si připraví „katalog“ – mapu
 * z klíče (například {@code "1.1"} nebo {@code "ukazkaRunnable"}) na {@link Ukazka}.
 * Třída {@code Spoustec} pak podle argumentů příkazové řádky spustí právě to, co chceš,
 * takže se konzole nezaplní výpisy všech příkladů najednou.</p>
 *
 * <p>Chování podle argumentů programu:</p>
 * <ul>
 *   <li>žádný argument – vypíše nabídku dostupných ukázek a úloh (nic nespustí),</li>
 *   <li>{@code 1.1} nebo {@code ukazkaRunnable} – spustí jen tuto ukázku,</li>
 *   <li>{@code 1.1 1.2 1.3} – spustí vybrané ukázky za sebou,</li>
 *   <li>{@code vse} – spustí všechno v pořadí katalogu (záměrně až na výslovné přání).</li>
 * </ul>
 */
public final class Spoustec {

    /**
     * Jedna spustitelná ukázka.
     *
     * @param popis stručný popis zobrazený v nabídce a v záhlaví výpisu
     * @param kod   vlastní kód ukázky; {@link Runnable} je funkcionální rozhraní
     *              bez vstupu a bez výsledku, takže se sem hodí reference na metodu
     *              (například {@code Lekce01::ukazkaRunnable})
     */
    public record Ukazka(String popis, Runnable kod) {
    }

    private Spoustec() {
        // Pomocná třída – nemá smysl vytvářet její instance.
    }

    /**
     * Zpracuje argumenty programu a spustí vybrané ukázky.
     *
     * @param nazevLekce název lekce zobrazený v nabídce
     * @param katalog    pořadí je důležité, proto se očekává {@code LinkedHashMap}
     * @param args       argumenty z metody {@code main}
     */
    public static void spust(String nazevLekce, Map<String, Ukazka> katalog, String[] args) {
        if (args.length == 0) {
            vypisNabidku(nazevLekce, katalog);
            return;
        }
        for (String klic : args) {
            if (klic.equals("vse")) {
                katalog.forEach(Spoustec::spustJednu);
            } else if (katalog.containsKey(klic)) {
                spustJednu(klic, katalog.get(klic));
            } else {
                System.out.println("Neznámá ukázka: " + klic);
                vypisNabidku(nazevLekce, katalog);
            }
        }
    }

    /**
     * Vypíše záhlaví a spustí kód jedné ukázky.
     * Metoda má tvar {@code (String, Ukazka)}, takže ji lze předat do {@code Map.forEach}.
     */
    public static void spustJednu(String klic, Ukazka ukazka) {
        System.out.println("=== " + klic + " – " + ukazka.popis() + " ===");
        ukazka.kod().run();   // teprve zde se tělo ukázky skutečně vykoná
        System.out.println();
    }

    private static void vypisNabidku(String nazevLekce, Map<String, Ukazka> katalog) {
        System.out.println(nazevLekce);
        System.out.println("Spuštění: zadej jako argument programu klíč ukázky (nebo více klíčů, nebo 'vse').");
        System.out.println("Dostupné ukázky a úlohy:");
        katalog.forEach((klic, ukazka) ->
                System.out.println("  " + klic + "  –  " + ukazka.popis()));
    }
}
