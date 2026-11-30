package lambdy.procviceni;

import lambdy.spolecne.Spoustec;
import lambdy.spolecne.Spoustec.Ukazka;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Předtestové procvičení lambda výrazů („Generálka před turnajem“, 45 minut).
 *
 * <p>Řešení souboru {@code Reseni.java} ze zadání. Původní soubor se jmenoval {@code Reseni.java},
 * ale obsahoval veřejnou třídu {@code ProcviceniLambdy}; Java vyžaduje, aby se soubor
 * s veřejnou třídou jmenoval stejně jako třída, proto je zde uložen jako
 * {@code ProcviceniLambdy.java}.</p>
 *
 * <p><b>Spuštění:</b> bez argumentů se vypíše nabídka, například
 * {@code java -cp target/classes lambdy.procviceni.ProcviceniLambdy 1}.</p>
 */
public class ProcviceniLambdy {

    public static void main(String[] args) {
        Spoustec.spust("Předtestové procvičení lambda výrazů", katalog(), args);
    }

    /** Katalog úloh procvičení v pořadí zadání. */
    static Map<String, Ukazka> katalog() {
        Map<String, Ukazka> k = new LinkedHashMap<>();
        k.put("rozjezd", new Ukazka("Rozjezd – přiřaď rozhraní ke třem úkolům", ProcviceniLambdy::rozjezd));
        k.put("1", new Ukazka("Úloha 1 – Hlášení délek", ProcviceniLambdy::hlaseniDelek));
        k.put("2", new Ukazka("Úloha 2 – Dvě soupisky", ProcviceniLambdy::dvaSeznamy));
        k.put("3", new Ukazka("Úloha 3 – Ulož hodnotu pro pozdější výpis", ProcviceniLambdy::ulozHodnotu));
        k.put("4", new Ukazka("Úloha 4 – Slož dvě podmínky", ProcviceniLambdy::pocetVRozsahuDemo));
        return k;
    }

    // ------------------------------------------------------------------------------------
    // Rozjezd (5 minut)
    // ------------------------------------------------------------------------------------

    /**
     * Rozjezd: přiřaď vhodné rozhraní ke třem úkolům a řekni, kterou metodou ho zavoláš.
     *
     * <ul>
     *   <li>vrátit délku jména → {@code Function<String, Integer>}, metoda {@code apply};</li>
     *   <li>ověřit, zda jméno začíná na K → {@code Predicate<String>}, metoda {@code test};</li>
     *   <li>dodat nový seznam bez vstupu → {@code Supplier<List<String>>}, metoda {@code get}.</li>
     * </ul>
     *
     * <p>Rozdíl u délky a výpisu: délku <b>vracíme</b> (Function – výsledek je hodnota),
     * výpis je <b>vedlejší účinek</b> (Consumer – nic nevrací, jen něco udělá).</p>
     *
     * <p>Výstup: 4, true, [] a výpis 4.</p>
     */
    static void rozjezd() {
        Function<String, Integer> delka = String::length;
        Predicate<String> zacinaNaK = jmeno -> jmeno.startsWith("K");
        Supplier<List<String>> novySeznam = ArrayList::new;
        Consumer<Integer> vypis = System.out::println;

        System.out.println(delka.apply("Kuba"));        // vrací hodnotu 4
        System.out.println(zacinaNaK.test("Kuba"));     // vrací boolean true
        System.out.println(novySeznam.get());           // vrací nový prázdný seznam []
        vypis.accept(delka.apply("Kuba"));              // nic nevrací, jen vypíše 4 (vedlejší účinek)
    }

    // ------------------------------------------------------------------------------------
    // Úloha 1 – Hlášení délek
    // ------------------------------------------------------------------------------------

    /**
     * Vybere jména začínající na připravený prefix a vypíše jejich délky.
     *
     * @param jmena seznam jmen (může být prázdný)
     */
    static void delkyJmen(List<String> jmena) {
        String prefix = "K";   // lambda ho zachytí; je effectively final
        // Predicate<String>: vstup jméno, výsledek boolean. Provede se při test().
        Predicate<String> zacinaNa = jmeno -> jmeno.startsWith(prefix);
        // Function<String, Integer>: reference na metodu objektu ze vstupu (s -> s.length()).
        Function<String, Integer> delka = String::length;
        // Consumer<Integer>: reference na metodu daného objektu System.out (n -> System.out.println(n)).
        Consumer<Integer> vypis = System.out::println;

        for (String jmeno : jmena) {                // průchod cyklem for-each
            if (zacinaNa.test(jmeno)) {             // test – vybrat
                vypis.accept(delka.apply(jmeno));   // apply – převést na délku, accept – vypsat
            }
        }
    }

    /**
     * Úloha 1 – Hlášení délek.
     *
     * <p>Výstup: dvakrát 4 (Kuba, Kuba); pro prázdný seznam nic.</p>
     */
    static void hlaseniDelek() {
        List<String> jmena = List.of("Kuba", "Dan", "Lukáš", "", "Kuba", "Míša");
        delkyJmen(jmena);
        delkyJmen(List.of());   // hranice: prázdný seznam, konzole zůstane prázdná
    }

    // ------------------------------------------------------------------------------------
    // Úloha 2 – Dvě soupisky
    // ------------------------------------------------------------------------------------

    /**
     * Úloha 2 – Dvě soupisky.
     *
     * <p>Výstup: [Vašek] a [Ondra].</p>
     */
    static void dvaSeznamy() {
        // Supplier<List<String>>: bez vstupu, výsledek nový seznam. ArrayList::new = () -> new ArrayList<>().
        Supplier<List<String>> soupisky = ArrayList::new;
        // Každé get() provede new ArrayList<>() znovu, takže vzniknou dva NEZÁVISLÉ objekty.
        List<String> prvni = soupisky.get();
        List<String> druhy = soupisky.get();
        prvni.add("Vašek");
        druhy.add("Ondra");
        System.out.println(prvni);
        System.out.println(druhy);
    }

    // ------------------------------------------------------------------------------------
    // Úloha 3 – Ulož hodnotu
    // ------------------------------------------------------------------------------------

    /**
     * Úloha 3 – správné řešení. Původní kód
     * <pre>
     *   int limit = 2;
     *   limit++;
     *   Runnable vypis = () -&gt; System.out.println(limit);
     *   limit++;
     *   vypis.run();
     * </pre>
     * se nepřeloží, protože {@code limit} se mění i po vytvoření lambdy (a před ní),
     * takže není effectively final.
     *
     * <p>Výstup: 3.</p>
     */
    static void ulozHodnotu() {
        int limit = 2;
        limit++;                              // limit je 3
        int ulozenyLimit = limit;             // nová proměnná, přiřazená jen jednou → effectively final
        Runnable vypis = () -> System.out.println(ulozenyLimit);   // zachytí hodnotu 3
        limit++;                              // limit je 4, ale lambda používá ulozenyLimit
        vypis.run();                          // vypíše 3
    }

    // ------------------------------------------------------------------------------------
    // Úloha 4 – Slož dvě podmínky
    // ------------------------------------------------------------------------------------

    /**
     * Spočítá hodnoty z intervalu [minimum, maximum) = alespoň minimum a menší než maximum.
     *
     * @param body hodnoty k posouzení
     * @return počet hodnot v intervalu
     */
    static int pocetVRozsahu(List<Integer> body) {
        int minimum = 3;
        int maximum = 6;
        // Predicate<Integer>: vstup hodnota, výsledek boolean. >= zahrnuje minimum (uzavřená mez).
        Predicate<Integer> odMinima = hodnota -> hodnota >= minimum;
        // < nezahrnuje maximum (otevřená mez).
        Predicate<Integer> podMaximem = hodnota -> hodnota < maximum;
        // and(): hodnota projde, jen když platí obě podmínky zároveň.
        Predicate<Integer> vRozsahu = odMinima.and(podMaximem);

        int pocet = 0;
        for (int hodnota : body) {
            if (vRozsahu.test(hodnota)) {
                pocet++;   // počítadlo je obyčejná lokální proměnná v cyklu, ne v lambdě
            }
        }
        return pocet;
    }

    /**
     * Úloha 4 – Slož dvě podmínky.
     *
     * <p>Výstup: 4 (hodnoty 3, 4, 5, 3; hodnota 3 se započítá, hodnota 6 ne).</p>
     */
    static void pocetVRozsahuDemo() {
        List<Integer> body = List.of(2, 3, 4, 6, 5, 7, 3);
        System.out.println(pocetVRozsahu(body));
    }
}
