package lambdy.dil02;

import lambdy.spolecne.Spoustec;
import lambdy.spolecne.Spoustec.Ukazka;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * DÍL 2 – Funkcionální styl v Javě.
 *
 * <p>Obsah: imperativní a deklarativní přístup, čisté výpočty a vedlejší účinky,
 * Stream API (zdroj, mezilehlé a terminální operace), líné vyhodnocování, jednorázovost
 * streamu, sekvenční a paralelní stream a úloha 2.1.</p>
 *
 * <p><b>Spuštění:</b> bez argumentů se vypíše nabídka, například
 * {@code java -cp target/classes lambdy.dil02.Lekce02 2.1}.</p>
 */
public class Lekce02 {

    public static void main(String[] args) {
        Spoustec.spust("DÍL 2 – Funkcionální styl v Javě", katalog(), args);
    }

    /** Katalog ukázek a úloh dílu 2 v pořadí prezentace. */
    static Map<String, Ukazka> katalog() {
        Map<String, Ukazka> k = new LinkedHashMap<>();
        k.put("ukazkaImperativni", new Ukazka("Imperativní styl: kroky a změny", Lekce02::ukazkaImperativni));
        k.put("ukazkaCistyVypocet", new Ukazka("Čistý výpočet vs. vedlejší účinky", Lekce02::ukazkaCistyVypocet));
        k.put("ukazkaVedlejsiUcinek", new Ukazka("Lambda může mít vedlejší účinky", Lekce02::ukazkaVedlejsiUcinek));
        k.put("ukazkaModifikaceKolekci", new Ukazka("Změna kolekce vs. nová kolekce", Lekce02::ukazkaModifikaceKolekci));
        k.put("ukazkaSoucet", new Ukazka("Součet 1 až 100: cyklus a IntStream", Lekce02::ukazkaSoucet));
        k.put("ukazkaZdrojTransformaceVysledek", new Ukazka("Zdroj, mezilehlé a terminální operace", Lekce02::ukazkaZdrojTransformaceVysledek));
        k.put("ukazkaSlova", new Ukazka("Výpis vybraných slov cyklem i streamem", Lekce02::ukazkaSlova));
        k.put("ukazkaLinost", new Ukazka("Líné vyhodnocení a jednorázový stream", Lekce02::ukazkaLinost));
        k.put("ukazkaDuplicity", new Ukazka("Odstranění duplicit: cyklus vs. distinct", Lekce02::ukazkaDuplicity));
        k.put("ukazkaParalelni", new Ukazka("Paralelní stream a sdílený stav", Lekce02::ukazkaParalelni));
        k.put("2.1", new Ukazka("Úloha 2.1 – Délky vybraných slov", Lekce02::delkySlov));
        k.put("ukazkaTriZpusoby", new Ukazka("Tři zápisy téže úlohy: for, for-each, stream", Lekce02::ukazkaTriZpusoby));
        return k;
    }

    // ------------------------------------------------------------------------------------
    // Imperativní × deklarativní × funkcionální styl, čisté funkce
    // ------------------------------------------------------------------------------------

    /**
     * Imperativní styl: popisujeme <b>jak</b> se má výpočet provést krok za krokem
     * a řídíme průchod, průběžnou hodnotu i okamžik výpisu.
     *
     * <p>Výstup: 15.</p>
     */
    static void ukazkaImperativni() {
        int sum = 0;                       // průběžný stav, který se v cyklu mění
        for (int i = 1; i <= 5; i++) {     // sami řídíme průchod
            sum += i;                      // sami měníme stav
        }
        System.out.println(sum);

        // Deklarativní/funkcionální pohled: popisujeme CO chceme (součet 1 až 5),
        // ne jak se řídí počítadlo. Výsledek je stejný.
        System.out.println(IntStream.rangeClosed(1, 5).sum());
    }

    /** Čistá funkce: výsledek závisí jen na vstupu a nic mimo sebe nemění. */
    static int ctverec(int x) {
        return x * x;
    }

    private static int pocitadlo = 0;

    /** Nečistá funkce: výsledek závisí na skrytém stavu a zároveň ho mění. */
    static int dalsiCislo() {
        pocitadlo++;
        return pocitadlo;
    }

    /**
     * Čistý výpočet musí splnit dvě podmínky: (1) stejný vstup dá stejný výsledek,
     * (2) metoda nemění pozorovatelný stav mimo sebe. Výpis, změna cizí kolekce nebo
     * čtení aktuálního času čistotu narušují.
     *
     * <p>Výstup: 25, 25, potom 1, 2 (stejné volání bez vstupu dalo jiný výsledek).</p>
     */
    static void ukazkaCistyVypocet() {
        pocitadlo = 0;                       // aby byl výstup ukázky vždy stejný
        System.out.println(ctverec(5));      // čistá: vždy 25
        System.out.println(ctverec(5));      // čistá: opět 25
        System.out.println(dalsiCislo());    // nečistá: 1
        System.out.println(dalsiCislo());    // nečistá: 2, ačkoliv jsme volali stejně
    }

    /**
     * Lambda smí mít vedlejší účinky – zde mění seznam vytvořený v okolí.
     * Takovou lambdu už nepovažujeme za čistou funkci.
     *
     * <p>Výstup: [Eva].</p>
     */
    static void ukazkaVedlejsiUcinek() {
        List<String> names = new ArrayList<>();
        // Consumer<String>: vstup String, bez výsledku. Tělo (names.add) se provede při accept().
        Consumer<String> save = name -> names.add(name);
        save.accept("Eva");
        System.out.println(names);
    }

    /**
     * Modifikace kolekce (imperativně, mění původní seznam) × nová kolekce
     * (funkční styl, původní data zůstanou).
     *
     * <p>Výstup: [2, 4, 6] (změněný seznam), potom [1, 2, 3, 4, 5, 6] a [2, 4, 6].</p>
     */
    static void ukazkaModifikaceKolekci() {
        // Imperativně: seznam změníme, původní obsah je ztracen.
        List<Integer> menitelny = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        menitelny.removeIf(n -> n % 2 != 0);   // odstraní lichá čísla přímo v seznamu
        System.out.println(menitelny);

        // Funkčně: zdroj se nemění, vznikne nový seznam.
        List<Integer> puvodni = List.of(1, 2, 3, 4, 5, 6);
        List<Integer> sude = puvodni.stream()
                .filter(n -> n % 2 == 0)       // ponechá sudá čísla
                .toList();                     // vytvoří nový (neměnný) seznam
        System.out.println(puvodni);
        System.out.println(sude);
    }

    // ------------------------------------------------------------------------------------
    // Stream API
    // ------------------------------------------------------------------------------------

    /**
     * Součet 1 až 100 cyklem a streamem.
     *
     * <p>Výstup: 5050 a 5050.</p>
     */
    static void ukazkaSoucet() {
        int sum = 0;
        for (int i = 1; i <= 100; i++) {
            sum += i;
        }
        System.out.println(sum);
        // IntStream.rangeClosed(1, 100) vytvoří stream čísel 1..100 VČETNĚ obou mezí
        // (range(1, 100) by horní mez nezahrnul). sum() je terminální operace.
        int streamSum = IntStream.rangeClosed(1, 100).sum();
        System.out.println(streamSum);
    }

    /**
     * Stream má tři části: zdroj dat, mezilehlé operace (vrací stream) a
     * terminální operaci (výpočet spustí a vrátí výsledek).
     *
     * <p>Výstup: 20 (sudá čísla 2 a 4 → 4 + 16).</p>
     */
    static void ukazkaZdrojTransformaceVysledek() {
        int result = IntStream.rangeClosed(1, 5)   // ZDROJ: 1, 2, 3, 4, 5
                .filter(n -> n % 2 == 0)           // mezilehlá: ponechá prvky splňující podmínku (2, 4)
                .map(n -> n * n)                   // mezilehlá: každý prvek převede (4, 16)
                .sum();                            // TERMINÁLNÍ: výpočet ukončí a vrátí součet
        System.out.println(result);
    }

    /**
     * Výběr slov začínajících na velké A: cyklus a stream vedle sebe.
     *
     * <p>Výstup: Ahoj, Afrika (cyklus), Ahoj, Afrika (stream).</p>
     */
    static void ukazkaSlova() {
        // List.of vytvoří seznam, který nelze měnit a který nepovoluje null.
        List<String> words = List.of("Ahoj", "svete", "", "Afrika", "Java");

        for (String word : words) {                 // cyklus for-each: řídíme průchod sami
            if (word.startsWith("A")) {
                System.out.println(word);
            }
        }
        words.stream()
                .filter(word -> word.startsWith("A"))     // Predicate<String>: test se provede pro každý prvek
                .forEach(word -> System.out.println(word)); // Consumer<String>: terminální operace s vedlejším účinkem
    }

    /**
     * Líné vyhodnocování: mezilehlé operace se samy neprovedou, dokud nepřijde
     * terminální operace. Stream se dá použít jen jednou.
     *
     * <p>Výstup: hlášení o vytvoření streamu, potom zpracování čtyř prvků,
     * počet 2 a chyba při druhém použití streamu.</p>
     */
    static void ukazkaLinost() {
        List<String> words = List.of("Ahoj", "svete", "", "Afrika", "Java");

        // peek jen pro ukázku: ukáže, kdy se prvky skutečně zpracovávají (ladicí nástroj).
        Stream<String> selected = words.stream()
                .peek(s -> System.out.println("  zpracovávám: '" + s + "'"))
                .filter(word -> word.startsWith("A"));
        System.out.println("Stream je vytvořen, zatím se žádný prvek nezpracoval.");

        long count = selected.count();   // terminální operace – teprve TEĎ se prvky procházejí
        System.out.println("Počet: " + count);

        try {
            selected.count();            // stream už byl použit
        } catch (IllegalStateException e) {
            System.out.println("Chyba: " + e.getMessage());
        }
        // Pro nový průchod vytvoř nový stream ze stejného zdroje: words.stream()...
    }

    /**
     * Odstranění duplicit cyklem a pomocí {@code distinct()}. Výsledek
     * {@code Stream.toList()} je neměnný seznam.
     *
     * <p>Výstup: [1, 2, 3], [1, 2, 3], hlášení o neměnném seznamu a [1, 2, 3, 4].</p>
     */
    static void ukazkaDuplicity() {
        List<Integer> numbers = List.of(1, 2, 2, 3, 1);

        List<Integer> unique = new ArrayList<>();
        for (int n : numbers) {
            if (!unique.contains(n)) {   // contains hledá prvek v dosud vybraných číslech
                unique.add(n);
            }
        }
        System.out.println(unique);

        List<Integer> uniqueStream = numbers.stream()
                .distinct()              // ponechá první výskyt každé hodnoty
                .toList();               // výsledek je neměnný seznam
        System.out.println(uniqueStream);

        try {
            uniqueStream.add(4);         // chyba za běhu: toList() vrací neměnný seznam
        } catch (UnsupportedOperationException e) {
            System.out.println("toList() vrací neměnný seznam: UnsupportedOperationException");
        }

        // Potřebuješ-li měnitelný seznam, zkopíruj výsledek do nového ArrayListu.
        List<Integer> menitelny = new ArrayList<>(uniqueStream);
        menitelny.add(4);
        System.out.println(menitelny);
    }

    /**
     * Paralelní stream není automatická výhra. Bezpečně se spojuje výsledek
     * pomocí {@code sum} nebo {@code reduce}; sdílené měnitelné součty vytvářejí chyby.
     *
     * <p>Výstup: 500500 třikrát; dále dvě <b>nedeterministické</b> ukázky chyb
     * (výsledek se při každém spuštění může lišit).</p>
     */
    static void ukazkaParalelni() {
        // Sekvenční stream (výchozí): jedno vlákno, pořadí je předvídatelné.
        System.out.println(IntStream.rangeClosed(1, 1000).sum());
        // Paralelní stream: práce se rozdělí mezi vlákna. sum() je na to připravené.
        System.out.println(IntStream.rangeClosed(1, 1000).parallel().sum());
        // reduce skládá dílčí výsledky; funkce musí být asociativní (sčítání je).
        System.out.println(IntStream.rangeClosed(1, 1000).parallel().reduce(0, (a, b) -> a + b));

        // NEBEZPEČNÉ: sdílený měnitelný stav. Více vláken zvyšuje stejnou proměnnou naráz,
        // část přičtení se „ztratí“. Očekává se 100000, výsledek bývá menší a pokaždé jiný.
        int[] pocitadlo = {0};
        IntStream.range(0, 100_000).parallel().forEach(i -> pocitadlo[0]++);
        System.out.println("Nebezpečný sdílený součet (očekáváno 100000): " + pocitadlo[0]);

        // NEBEZPEČNÉ: měnit zdroj, který se právě prochází, je chyba.
        List<Integer> zdroj = new ArrayList<>(List.of(1, 2, 3));
        try {
            zdroj.stream().forEach(n -> zdroj.add(n));
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("Změna zdroje během streamu: ConcurrentModificationException");
        }
        // Výkon paralelního streamu vždy změř: u malých dat převáží režie nad ziskem.
    }

    // ------------------------------------------------------------------------------------
    // Úloha 2.1 – délky vybraných slov
    // ------------------------------------------------------------------------------------

    /**
     * Varianta 1 – klasický cyklus {@code for} s indexem. Potřebujeme pomocný seznam
     * pro odstranění duplicit a druhý cyklus pro převod na délky.
     */
    static List<Integer> delkySlovFor(List<String> vstup) {
        List<String> unikatni = new ArrayList<>();
        for (int i = 0; i < vstup.size(); i++) {
            String slovo = vstup.get(i);
            if (slovo.startsWith("A") && !unikatni.contains(slovo)) {
                unikatni.add(slovo);
            }
        }
        List<Integer> delky = new ArrayList<>();
        for (int i = 0; i < unikatni.size(); i++) {
            delky.add(unikatni.get(i).length());
        }
        return delky;
    }

    /**
     * Varianta 2 – cyklus {@code for-each}: nepotřebujeme index, kód je čitelnější.
     */
    static List<Integer> delkySlovForEach(List<String> vstup) {
        List<String> unikatni = new ArrayList<>();
        for (String slovo : vstup) {
            if (slovo.startsWith("A") && !unikatni.contains(slovo)) {
                unikatni.add(slovo);
            }
        }
        List<Integer> delky = new ArrayList<>();
        for (String slovo : unikatni) {
            delky.add(slovo.length());
        }
        return delky;
    }

    /**
     * Varianta 3 – stream. Popisuje záměr: vyber → odstraň duplicity → převeď → sesbírej.
     * Žádný pomocný měnitelný seznam ani počítadlo.
     */
    static List<Integer> delkySlovStream(List<String> vstup) {
        return vstup.stream()
                .filter(s -> s.startsWith("A"))   // Predicate<String>: ponechá slova začínající na A
                .distinct()                       // odstraní opakující se slova (podle equals)
                .map(s -> s.length())             // Function<String, Integer>: slovo → jeho délka
                .toList();                        // terminální: výsledný neměnný seznam
    }

    /**
     * Úloha 2.1 – Délky vybraných slov.
     *
     * <p>Výstup: [4, 6] pro připravený vstup a [] pro prázdný vstup.</p>
     */
    static void delkySlov() {
        List<String> input = List.of("Ahoj", "", "Afrika", "Java", "Ahoj");
        List<Integer> lengths = delkySlovStream(input);
        System.out.println(lengths);

        // Hraniční vstup: prázdný seznam. Stream nemá co zpracovat, výsledek je prázdný seznam.
        System.out.println(delkySlovStream(List.of()));
    }

    /**
     * Srovnání všech tří zápisů téže úlohy na stejných vstupech.
     * Správnost ověřujeme stejnými vstupy u všech variant.
     *
     * <p>Výstup: třikrát [4, 6] a třikrát [].</p>
     */
    static void ukazkaTriZpusoby() {
        List<String> input = List.of("Ahoj", "", "Afrika", "Java", "Ahoj");
        System.out.println(delkySlovFor(input));
        System.out.println(delkySlovForEach(input));
        System.out.println(delkySlovStream(input));

        List<String> prazdny = List.of();
        System.out.println(delkySlovFor(prazdny));
        System.out.println(delkySlovForEach(prazdny));
        System.out.println(delkySlovStream(prazdny));
    }
}
