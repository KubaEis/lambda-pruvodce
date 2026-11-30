package lambdy.dil04;

import lambdy.spolecne.Spoustec;
import lambdy.spolecne.Spoustec.Ukazka;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * DÍL 4 – Reference na metody a konstruktory.
 *
 * <p>Reference ({@code ::}) zkracuje lambdu, která <b>pouze zavolá už existující metodu
 * nebo konstruktor</b> a předá jí vstupy beze změny. Čtyři základní tvary:</p>
 * <pre>
 *   Statická metoda          Integer::parseInt      s -&gt; Integer.parseInt(s)
 *   Metoda daného objektu    System.out::println    s -&gt; System.out.println(s)
 *   Metoda objektu ze vstupu String::length         s -&gt; s.length()
 *   Konstruktor              ArrayList::new         () -&gt; new ArrayList&lt;&gt;()
 * </pre>
 *
 * <p><b>Spuštění:</b> bez argumentů se vypíše nabídka, například
 * {@code java -cp target/classes lambdy.dil04.Lekce04 4.1}.</p>
 */
public class Lekce04 {

    public static void main(String[] args) {
        Spoustec.spust("DÍL 4 – Reference na metody a konstruktory", katalog(), args);
    }

    /** Katalog ukázek a úloh dílu 4 v pořadí prezentace. */
    static Map<String, Ukazka> katalog() {
        Map<String, Ukazka> k = new LinkedHashMap<>();
        k.put("ukazkaTisk", new Ukazka("Lambda a reference pro stejný výpis", Lekce04::ukazkaTisk));
        k.put("ukazkaCtyriTvary", new Ukazka("Čtyři tvary referencí vedle lambd", Lekce04::ukazkaCtyriTvary));
        k.put("ukazkaStatickaMetoda", new Ukazka("Reference na statickou metodu: Integer::parseInt", Lekce04::ukazkaStatickaMetoda));
        k.put("ukazkaOdkudObjekt", new Ukazka("Odkud se vezme objekt: text::length × String::length", Lekce04::ukazkaOdkudObjekt));
        k.put("ukazkaKdyPouzitReferenci", new Ukazka("Kdy reference stačí a kdy je potřeba lambda", Lekce04::ukazkaKdyPouzitReferenci));
        k.put("4.1", new Ukazka("Úloha 4.1 – Přepis lambdy na referenci", Lekce04::reference));
        k.put("ukazkaKonstruktory", new Ukazka("Reference na konstruktor: ArrayList::new a Student::new", Lekce04::ukazkaKonstruktory));
        k.put("ukazkaKdySeVolaKonstruktor", new Ukazka("Kdy se konstruktor skutečně zavolá", Lekce04::ukazkaKdySeVolaKonstruktor));
        k.put("4.3", new Ukazka("Úloha 4.3 – Vytvoření objektů pomocí ::new", Lekce04::tovarny));
        k.put("4.2", new Ukazka("Úloha 4.2 – Třídění podle délky", Lekce04::trideni));
        k.put("ukazkaBiPredicate", new Ukazka("Reference se dvěma vstupy: String::equalsIgnoreCase", Lekce04::ukazkaBiPredicate));
        return k;
    }

    // ------------------------------------------------------------------------------------
    // Čtyři tvary referencí
    // ------------------------------------------------------------------------------------

    /**
     * Lambda a reference pro stejný výpis. Vlevo od {@code ::} je objekt
     * {@code System.out}, vpravo název metody {@code println}. Výpis se provede
     * až při {@code accept}.
     *
     * <p>Výstup: Java, Java, Java.</p>
     */
    static void ukazkaTisk() {
        // Lambda: vstup s se předá metodě println.
        Consumer<String> printLambda = s -> System.out.println(s);
        // Reference: totéž, ale bez opakování parametru. Nic se zatím nevypsalo.
        Consumer<String> printReference = System.out::println;
        printLambda.accept("Java");
        printReference.accept("Java");
        printReference.accept("Java");
    }

    /**
     * Všechny čtyři tvary, vždy lambda a vedle ní odpovídající reference.
     *
     * <p>Výstup: 42, 42, Ahoj, Ahoj, 4, 4, [] a [].</p>
     */
    static void ukazkaCtyriTvary() {
        // 1) Statická metoda: Function<String, Integer>, vlevo od :: je třída.
        Function<String, Integer> parseLambda = s -> Integer.parseInt(s);
        Function<String, Integer> parseReference = Integer::parseInt;
        System.out.println(parseLambda.apply("42"));
        System.out.println(parseReference.apply("42"));

        // 2) Metoda konkrétního (již existujícího) objektu: Consumer<String>, vlevo od :: je objekt.
        Consumer<String> vypisLambda = s -> System.out.println(s);
        Consumer<String> vypisReference = System.out::println;
        vypisLambda.accept("Ahoj");
        vypisReference.accept("Ahoj");

        // 3) Metoda objektu, který přijde jako vstup: Function<String, Integer>,
        //    vlevo od :: je TYP vstupu, objektem je samotný vstup.
        Function<String, Integer> delkaLambda = s -> s.length();
        Function<String, Integer> delkaReference = String::length;
        System.out.println(delkaLambda.apply("Java"));
        System.out.println(delkaReference.apply("Java"));

        // 4) Konstruktor: Supplier<List<String>>, ::new místo názvu metody.
        Supplier<List<String>> novyLambda = () -> new ArrayList<>();
        Supplier<List<String>> novyReference = ArrayList::new;
        System.out.println(novyLambda.get());
        System.out.println(novyReference.get());
    }

    /**
     * Reference na statickou metodu: {@code Integer::parseInt}.
     *
     * <p>Výstup: 42.</p>
     */
    static void ukazkaStatickaMetoda() {
        // Function<String, Integer>: vstup String, výsledek Integer.
        Function<String, Integer> parse = Integer::parseInt;
        // Při apply("42") dostane Integer.parseInt text "42" a vrátí číslo 42.
        System.out.println(parse.apply("42"));
    }

    /**
     * Odkud se vezme objekt: {@code text::length} používá objekt daný předem,
     * {@code String::length} dostane objekt jako vstup.
     *
     * <p>Výstup: 4 a 0.</p>
     */
    static void ukazkaOdkudObjekt() {
        String text = "Java";
        // Supplier: žádný vstup. Řetězec "Java" je daný předem (text::length = () -> text.length()).
        Supplier<Integer> lengthOfText = text::length;
        // Function: řetězec přijde jako vstup (String::length = s -> s.length()).
        Function<String, Integer> lengthOfInput = String::length;
        System.out.println(lengthOfText.get());      // zavolá text.length()  → 4
        System.out.println(lengthOfInput.apply("")); // zavolá "".length()    → 0
    }

    /**
     * Reference stačí pro čisté zavolání metody. Podmínka nebo úprava hodnoty
     * se musí zapsat do těla lambdy.
     *
     * <p>Výstup: 4, false, true.</p>
     */
    static void ukazkaKdyPouzitReferenci() {
        // Pro samotné volání length() stačí reference.
        Function<String, Integer> length = String::length;
        // Podmínka > 5 není samotné volání metody, proto lambda.
        Predicate<String> longText = s -> s.length() > 5;
        System.out.println(length.apply("Java"));
        System.out.println(longText.test("Java"));
        System.out.println(longText.test("Lambdas"));
    }

    // ------------------------------------------------------------------------------------
    // Úloha 4.1
    // ------------------------------------------------------------------------------------

    /**
     * Úloha 4.1 – přepis lambdy na referenci (všechny tři podle prezentace).
     *
     * <p>Výstup: Java, 0, true.</p>
     */
    static void reference() {
        // Původně: s -> System.out.println(s). Objekt System.out je daný předem.
        Consumer<String> print = System.out::println;
        // Původně: s -> s.length(). Objekt je vstup, proto před :: stojí typ String.
        Function<String, Integer> length = String::length;
        // Původně: s -> "JAVA".equalsIgnoreCase(s). Řetězec "JAVA" je daný předem
        // (je před ::), vstup s je argument metody equalsIgnoreCase.
        Predicate<String> same = "JAVA"::equalsIgnoreCase;

        print.accept("Java");
        System.out.println(length.apply(""));
        System.out.println(same.test("java"));
    }

    // ------------------------------------------------------------------------------------
    // Konstruktory a úloha 4.3
    // ------------------------------------------------------------------------------------

    /**
     * Reference na konstruktor bez vstupu ({@code ArrayList::new}) a s jedním vstupem
     * ({@code Student::new}).
     *
     * <p>Výstup: [], Eva.</p>
     */
    static void ukazkaKonstruktory() {
        // Supplier<List<String>>: bez vstupu. Při každém get() se provede new ArrayList<>().
        Supplier<List<String>> newList = ArrayList::new;
        List<String> names = newList.get();
        System.out.println(names);

        // Function<String, Student>: vstup je jméno. Překladač vybere konstruktor Student(String).
        Function<String, Student> newStudent = Student::new;
        Student eva = newStudent.apply("Eva");   // zde se provede new Student("Eva")
        System.out.println(eva.getName());
    }

    /**
     * Pomocná třída, jejíž konstruktor hlásí, že byl zavolán – aby bylo vidět, kdy přesně.
     */
    static class Hlasic {
        final String jmeno;

        Hlasic(String jmeno) {
            this.jmeno = jmeno;
            System.out.println("  konstruktor Hlasic(" + jmeno + ") byl zavolán");
        }
    }

    /**
     * Reference na konstruktor jen zapamatuje, JAK objekt vytvořit.
     * Konstruktor se zavolá až při {@code apply()}, a to pokaždé znovu.
     *
     * <p>Výstup: hlášení o vytvoření reference, potom dvě volání konstruktoru.</p>
     */
    static void ukazkaKdySeVolaKonstruktor() {
        Function<String, Hlasic> tovarna = Hlasic::new;
        System.out.println("Reference vytvořena, konstruktor se zatím nevolal.");
        Hlasic a = tovarna.apply("A");
        Hlasic b = tovarna.apply("B");
        System.out.println(a != b);   // dva různé objekty → true
    }

    /**
     * Úloha 4.3 – vytvoření objektů pomocí {@code ::new}.
     *
     * <p>Výstup: Jana, [A], [].</p>
     */
    static void tovarny() {
        // Function<String, Student>: při apply("Jana") se provede new Student("Jana").
        Function<String, Student> studentFactory = Student::new;
        System.out.println(studentFactory.apply("Jana").getName());

        // Supplier<List<String>>: každé get() vytvoří NOVÝ prázdný seznam.
        Supplier<List<String>> listFactory = ArrayList::new;
        List<String> first = listFactory.get();
        List<String> second = listFactory.get();
        first.add("A");                  // mění pouze první seznam
        System.out.println(first);       // [A]
        System.out.println(second);      // [] – druhé get() vytvořilo samostatný objekt
    }

    // ------------------------------------------------------------------------------------
    // Úloha 4.2 a BiPredicate
    // ------------------------------------------------------------------------------------

    /**
     * Seřadí měnitelný seznam podle délky slov (od nejkratšího).
     *
     * @param words měnitelný seznam; řadí se přímo v něm
     */
    static void seradPodleDelky(List<String> words) {
        // comparingInt dostane „klíč“ (délku slova), nikoliv hotový Comparator.
        // String::length je Function-like: ToIntFunction<String> (vstup String, výsledek int).
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        words.sort(byLength);   // List.sort(Comparator) změní pořadí prvků v seznamu
    }

    /**
     * Úloha 4.2 – třídění podle délky.
     *
     * <p>Výstup: [a, pes, kocka].</p>
     */
    static void trideni() {
        // List.of by byl neměnný a sort by selhal, proto new ArrayList<>(...).
        List<String> words = new ArrayList<>(List.of("kocka", "pes", "a"));
        seradPodleDelky(words);
        System.out.println(words);
    }

    /**
     * Reference se dvěma vstupy: {@code String::equalsIgnoreCase} jako {@code BiPredicate}.
     * První vstup je objekt, na kterém se metoda volá, druhý je její argument.
     *
     * <p>Výstup: true, false.</p>
     */
    static void ukazkaBiPredicate() {
        // Odpovídá lambdě (a, b) -> a.equalsIgnoreCase(b).
        BiPredicate<String, String> same = String::equalsIgnoreCase;
        System.out.println(same.test("java", "JAVA"));
        System.out.println(same.test("java", "Jav"));
    }
}
