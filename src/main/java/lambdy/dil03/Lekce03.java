package lambdy.dil03;

import lambdy.spolecne.Spoustec;
import lambdy.spolecne.Spoustec.Ukazka;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

/**
 * DÍL 3 – Funkcionální rozhraní: {@link Consumer}, {@link Predicate}, {@link Function},
 * {@link Supplier} a jejich rozšířené varianty.
 *
 * <p>Přehled čtyř základních tvarů:</p>
 * <pre>
 *   Consumer&lt;T&gt;      T → void      accept(T)
 *   Predicate&lt;T&gt;     T → boolean   test(T)
 *   Function&lt;T,R&gt;    T → R         apply(T)
 *   Supplier&lt;T&gt;      () → T        get()
 * </pre>
 *
 * <p><b>Spuštění:</b> bez argumentů se vypíše nabídka, například
 * {@code java -cp target/classes lambdy.dil03.Lekce03 3.2}.</p>
 */
public class Lekce03 {

    public static void main(String[] args) {
        Spoustec.spust("DÍL 3 – Funkcionální rozhraní", katalog(), args);
    }

    /** Katalog ukázek a úloh dílu 3 v pořadí prezentace. */
    static Map<String, Ukazka> katalog() {
        Map<String, Ukazka> k = new LinkedHashMap<>();
        k.put("ukazkaFunkcionalniRozhrani", new Ukazka("Jedna abstraktní metoda, default/static/private", Lekce03::ukazkaFunkcionalniRozhrani));
        k.put("ukazkaConsumer", new Ukazka("Consumer: accept a andThen", Lekce03::ukazkaConsumer));
        k.put("3.1", new Ukazka("Úloha 3.1 – Consumer", Lekce03::consumer));
        k.put("ukazkaPredikaty", new Ukazka("Predicate: test, and, or, negate, not, isEqual", Lekce03::ukazkaPredikaty));
        k.put("ukazkaHranice", new Ukazka("Predicate a hranice intervalu (délka řetězce)", Lekce03::ukazkaHranice));
        k.put("3.2", new Ukazka("Úloha 3.2 – Interval (10, 100]", Lekce03::interval));
        k.put("ukazkaFunction", new Ukazka("Function: apply a Function.identity", Lekce03::ukazkaFunction));
        k.put("ukazkaSkladaniFunkci", new Ukazka("andThen × compose: záleží na pořadí", Lekce03::ukazkaSkladaniFunkci));
        k.put("3.3", new Ukazka("Úloha 3.3 – Skládání Function", Lekce03::transformace));
        k.put("ukazkaSupplier", new Ukazka("Supplier: hodnota až při zavolání get()", Lekce03::ukazkaSupplier));
        k.put("3.4", new Ukazka("Úloha 3.4 – Známka a čas", Lekce03::dodavatele));
        k.put("ukazkaRozsirena", new Ukazka("UnaryOperator, IntUnaryOperator, ToIntFunction, IntFunction, BiFunction, BiPredicate", Lekce03::ukazkaRozsirena));
        k.put("3.5", new Ukazka("Úloha 3.5 – Vlastní Greeting", Lekce03::pozdrav));
        k.put("ukazkaDeleni", new Ukazka("Kalkulačka: dělení nulou neřeš", Lekce03::ukazkaDeleni));
        k.put("3.6", new Ukazka("Úloha 3.6 – Zpracování jmen", Lekce03::jmena));
        return k;
    }

    // ------------------------------------------------------------------------------------
    // Co je funkcionální rozhraní
    // ------------------------------------------------------------------------------------

    /**
     * Funkcionální rozhraní má právě jednu abstraktní metodu. {@code default}, {@code static}
     * a {@code private} metody mají tělo a do počtu se nezapočítávají.
     *
     * <p>Výstup: „Text: Java“, „Pripraveno“, „z továrny“.</p>
     */
    static void ukazkaFunkcionalniRozhrani() {
        // TextAction: vstup String, bez výsledku. Tělo se provede při accept().
        TextAction vypis = text -> System.out.println("Text: " + text);
        vypis.accept("Java");

        // announce() je default metoda: lambda ji „zdědila“ z rozhraní, sama ji nepsala.
        vypis.announce();

        // Statická metoda rozhraní se volá přes název rozhraní.
        TextAction.vypisujici().accept("z továrny");

        // Přidání druhé abstraktní metody do TextAction by způsobilo chybu překladu díky
        // anotaci @FunctionalInterface. Metody třídy Object (např. equals) se nepočítají.
    }

    // ------------------------------------------------------------------------------------
    // Consumer
    // ------------------------------------------------------------------------------------

    /**
     * {@code Consumer<T>} přijímá hodnotu a nic nevrací – hodí se pro vedlejší účinky
     * (výpis, uložení). {@code andThen} spojí dvě akce za sebou.
     *
     * <p>Výstup: Java, potom Java a 4, potom [Eva].</p>
     */
    static void ukazkaConsumer() {
        // Consumer<String>: vstup String, bez výsledku. Tělo se provede až při accept().
        Consumer<String> print = text -> {
            System.out.println(text);
        };
        print.accept("Java");

        Consumer<String> length = s -> System.out.println(s.length());
        // andThen: nejprve print, POTOM length – obě dostanou tentýž vstup.
        Consumer<String> both = print.andThen(length);
        both.accept("Java");

        // Typický vedlejší účinek: změna objektu, který Consumer dostane.
        Consumer<List<String>> pridejEvu = seznam -> seznam.add("Eva");
        List<String> jmena = new ArrayList<>();
        pridejEvu.accept(jmena);
        System.out.println(jmena);
    }

    /**
     * Úloha 3.1 – Consumer.
     *
     * <p>Výstup: čtyři řádky – Java, 4, prázdný řádek, 0.</p>
     */
    static void consumer() {
        Consumer<String> print = s -> System.out.println(s);
        Consumer<String> length = s -> System.out.println(s.length());
        // Spojená akce: nejdřív vypíše text, pak jeho délku.
        Consumer<String> both = print.andThen(length);
        both.accept("Java");
        both.accept("");     // hranice: prázdný řetězec → prázdný řádek a 0
    }

    // ------------------------------------------------------------------------------------
    // Predicate
    // ------------------------------------------------------------------------------------

    /**
     * {@code Predicate<T>} přijímá hodnotu a vrací {@code boolean}. Skládá se pomocí
     * {@code and}, {@code or}, {@code negate}; existují i {@code Predicate.not} a
     * {@code Predicate.isEqual}.
     *
     * <p>Výstup: false, true; potom true, false, true; potom true, false, false.</p>
     */
    static void ukazkaPredikaty() {
        Predicate<Integer> positive = n -> n > 0;
        Predicate<Integer> even = n -> n % 2 == 0;
        System.out.println(positive.test(-5));   // false
        System.out.println(even.test(0));        // true (0 je sudé)

        // and: platí obě podmínky. or: platí aspoň jedna.
        Predicate<Integer> positiveEven = positive.and(even);
        Predicate<Integer> positiveOrEven = positive.or(even);
        System.out.println(positiveEven.test(4));      // true
        System.out.println(positiveEven.test(3));      // false
        System.out.println(positiveOrEven.test(-2));   // true (je sudé)

        // negate: opačný výsledek. Predicate.not(...) dělá totéž a hodí se u referencí na metody.
        Predicate<Integer> odd = even.negate();
        Predicate<Integer> odd2 = Predicate.not(even);
        // isEqual vytvoří predikát „je rovno této hodnotě“ (porovnává přes equals).
        Predicate<String> isJava = Predicate.isEqual("Java");
        System.out.println(odd.test(3));          // true
        System.out.println(odd2.test(4));         // false
        System.out.println(isJava.test("java"));  // false – velikost písmen se liší
    }

    /**
     * Hranice podmínky: délka větší než 5 a menší než 10 povoluje délky 6, 7, 8 a 9.
     *
     * <p>Výstup: true (Lambda má 6 znaků) a false (Functional má 10 znaků).</p>
     */
    static void ukazkaHranice() {
        Predicate<String> longerThan5 = s -> s.length() > 5;
        Predicate<String> shorterThan10 = s -> s.length() < 10;
        Predicate<String> suitable = longerThan5.and(shorterThan10);

        System.out.println(suitable.test("Lambda"));       // true
        System.out.println(suitable.test("Functional"));   // false
        System.out.println(suitable.test("Lamba"));        // false: délka 5 – hranice neplatí (je > 5, nikoliv >= 5)
    }

    /**
     * Úloha 3.2 – interval (10, 100]: 10 je mimo (otevřená mez), 100 uvnitř (uzavřená mez).
     *
     * <p>Výstup: 10: false, true / 11: true, false / 100: true, false / 101: false, true.</p>
     */
    static void interval() {
        int[] values = {10, 11, 100, 101};
        Predicate<Integer> above10 = n -> n > 10;        // otevřená dolní mez
        Predicate<Integer> atMost100 = n -> n <= 100;    // uzavřená horní mez
        Predicate<Integer> inRange = above10.and(atMost100);
        Predicate<Integer> outside = inRange.negate();   // celý interval opačně

        for (int n : values) {
            // test() vyhodnotí podmínku až teď; outside má vždy opačný výsledek než inRange.
            System.out.println(n + ": " + inRange.test(n) + ", " + outside.test(n));
        }
    }

    // ------------------------------------------------------------------------------------
    // Function
    // ------------------------------------------------------------------------------------

    /**
     * {@code Function<T, R>} převede vstup typu T na výsledek typu R: {@code R apply(T)}.
     * Typy T a R mohou být stejné i různé.
     *
     * <p>Výstup: 4, User: Eva, Java.</p>
     */
    static void ukazkaFunction() {
        Function<String, Integer> length = s -> s.length();   // String → Integer
        Function<String, String> prefix = s -> "User: " + s;  // String → String
        System.out.println(length.apply("Java"));
        System.out.println(prefix.apply("Eva"));

        // Function.identity() vrací svůj vstup beze změny (neutrální krok při skládání).
        Function<String, String> same = Function.identity();
        System.out.println(same.apply("Java"));
    }

    /**
     * {@code a.andThen(b)} = nejdřív a, pak b. {@code a.compose(b)} = nejdřív b, pak a.
     *
     * <p>Výstup: 18, 14, potom Vysledek: JAVA a nakonec délka=4.</p>
     */
    static void ukazkaSkladaniFunkci() {
        Function<Integer, Integer> plusDva = n -> n + 2;
        Function<Integer, Integer> krat3 = n -> n * 3;

        // andThen: nejprve plusDva (4 → 6), potom krat3 (6 → 18).
        System.out.println(plusDva.andThen(krat3).apply(4));
        // compose: nejprve krat3 (4 → 12), potom plusDva (12 → 14). Pořadí je opačné!
        System.out.println(plusDva.compose(krat3).apply(4));

        // Slide z prezentace: upper.compose(trim) = nejprve trim, potom upper; andThen(prefix) přidá prefix.
        Function<String, String> trim = s -> s.strip();
        Function<String, String> upper = s -> s.toUpperCase(Locale.ROOT);
        Function<String, String> prefix = s -> "Vysledek: " + s;
        Function<String, String> pipeline = upper.compose(trim).andThen(prefix);
        System.out.println(pipeline.apply(" java "));

        // Skládání mění typ: String → Integer → String.
        Function<String, Integer> delka = s -> s.length();
        Function<String, String> popis = delka.andThen(n -> "délka=" + n);
        System.out.println(popis.apply("Java"));
    }

    /**
     * Úloha 3.3 – skládání Function: nejprve strip, potom upper, nakonec prefix.
     *
     * <p>Výstup: „Vysledek: JAVA“, „Vysledek: “ (s koncovou mezerou), „Java“.</p>
     */
    static void transformace() {
        Function<String, String> strip = s -> s.strip();
        Function<String, String> upper = s -> s.toUpperCase(Locale.ROOT);
        Function<String, String> prefix = s -> "Vysledek: " + s;
        // andThen se čte zleva doprava: strip → upper → prefix.
        Function<String, String> all = strip.andThen(upper).andThen(prefix);
        Function<String, String> same = Function.identity();

        System.out.println(all.apply(" java "));
        System.out.println(all.apply("   "));     // samé mezery → strip dá "" → zůstane jen prefix
        System.out.println(same.apply("Java"));
    }

    // ------------------------------------------------------------------------------------
    // Supplier
    // ------------------------------------------------------------------------------------

    /**
     * {@code Supplier<T>} nepřijímá žádný vstup a vrací hodnotu: {@code T get()}.
     * Hodnota se vytvoří <b>až při zavolání get()</b> a při každém volání znovu.
     *
     * <p>Výstup: hlášení o vytvoření supplieru, hlášení o spuštění a hodnota,
     * potom A a prázdný řádek (dva nezávislé objekty), pak tři hody kostkou
     * s pevným semínkem (3 řádky) a dvě náhodná čísla z 0 do 1 (různá při každém spuštění).</p>
     */
    static void ukazkaSupplier() {
        // Vytvoření supplieru jen zapamatuje, JAK hodnotu získat. Nic se nespustilo.
        Supplier<String> hlaseni = () -> {
            System.out.println("  (tělo supplieru se právě provádí)");
            return "hodnota";
        };
        System.out.println("Supplier je vytvořen.");
        System.out.println(hlaseni.get());   // až zde se tělo provede

        // Vytváření nových objektů: každé get() vrátí nový, nezávislý objekt.
        Supplier<StringBuilder> novyBuilder = () -> new StringBuilder();
        StringBuilder prvni = novyBuilder.get();
        StringBuilder druhy = novyBuilder.get();
        prvni.append("A");
        System.out.println(prvni);
        System.out.println(druhy);   // prázdný – jde o jiný objekt

        // Generování náhodných hodnot. Semínko 42 zajistí opakovatelný výstup ukázky;
        // generator je zachycená proměnná (effectively final), jeho vnitřní stav se mění.
        Random generator = new Random(42);
        Supplier<Integer> kostka = () -> 1 + generator.nextInt(6);
        System.out.println(kostka.get());
        System.out.println(kostka.get());
        System.out.println(kostka.get());

        // Náhodné číslo z intervalu [0, 1): při každém get() jiné.
        Supplier<Double> random = () -> Math.random();
        double a = random.get();
        double b = random.get();
        System.out.println(a);
        System.out.println(b);
    }

    /**
     * Převod známky 1 až 5 na text pomocí {@code switch} výrazu. Neplatná známka vyvolá výjimku.
     * Pole je veřejné v rámci balíčku, aby šlo funkci otestovat.
     * {@code IntFunction<R>} je {@code Function} se vstupem primitivního typu {@code int}.
     */
    static final IntFunction<String> ZNAMKA_NA_TEXT = grade -> switch (grade) {
        case 1 -> "vyborne";
        case 2 -> "chvalitebne";
        case 3 -> "dobre";
        case 4 -> "dostatecne";
        case 5 -> "nedostatecne";
        default -> throw new IllegalArgumentException("znamka");
    };

    /**
     * Úloha 3.4 – známka a čas.
     *
     * <p>Výstup: vyborne, nedostatecne, potom náhodná známka (text), aktuální čas ve tvaru HH:mm,
     * 09:05 a hlášení o neplatné známce. Náhodná známka i aktuální čas se při každém spuštění mění.</p>
     */
    static void dodavatele() {
        IntFunction<String> describe = ZNAMKA_NA_TEXT;
        System.out.println(describe.apply(1));
        System.out.println(describe.apply(5));

        // Supplier náhodné známky: (int) (Math.random() * 5) je 0 až 4, po přičtení jedničky 1 až 5.
        Supplier<String> grade = () -> describe.apply(1 + (int) (Math.random() * 5));
        System.out.println(grade.get());   // při každém volání může vyjít jiný text

        // Čas: formátovač HH:mm = hodiny (00–23) a minuty. Supplier čte hodiny až při get().
        DateTimeFormatter hhmm = DateTimeFormatter.ofPattern("HH:mm");
        Supplier<String> time = () -> LocalTime.now().format(hhmm);
        System.out.println(time.get());
        System.out.println(LocalTime.of(9, 5).format(hhmm));   // pevný test formátu: 09:05

        try {
            describe.apply(6);   // mimo rozsah 1–5
        } catch (IllegalArgumentException e) {
            System.out.println("Neplatná známka: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------------------------
    // Rozšířená rozhraní
    // ------------------------------------------------------------------------------------

    /**
     * Rozšířená a primitivní varianty. Primitivní varianty ({@code IntUnaryOperator},
     * {@code ToIntFunction}, {@code IntFunction}) se vyhýbají zbytečnému balení do {@code Integer}.
     *
     * <p>Výstup: „Java“ (strip), 16, 0, AB, 9, true, false.</p>
     */
    static void ukazkaRozsirena() {
        // UnaryOperator<T> je Function<T, T>: vstup a výsledek mají stejný typ.
        UnaryOperator<String> clean = s -> s.strip();
        System.out.println(clean.apply("  Java "));
        // Protože UnaryOperator je Function, lze ho použít všude, kde se čeká Function<String, String>.
        Function<String, String> jakoFunction = clean;
        System.out.println(jakoFunction.apply("  Java ").length());   // 4

        // IntUnaryOperator: int → int, metoda applyAsInt.
        IntUnaryOperator square = n -> n * n;
        System.out.println(square.applyAsInt(4));
        // ToIntFunction<T>: T → int, metoda applyAsInt.
        ToIntFunction<String> length = s -> s.length();
        System.out.println(length.applyAsInt(""));
        // BiFunction<T, U, R>: dva vstupy různých typů, jeden výsledek; metoda apply.
        BiFunction<String, String, String> join = (a, b) -> a + b;
        System.out.println(join.apply("A", "B"));
        // IntFunction<R>: int → R, metoda apply (zde mapování známky na text).
        IntFunction<String> znamka = ZNAMKA_NA_TEXT;
        System.out.println(znamka.apply(3));   // dobre
        // BiPredicate<T, U>: dva vstupy, výsledek boolean; metoda test.
        BiPredicate<String, String> stejnaDelka = (a, b) -> a.length() == b.length();
        System.out.println(stejnaDelka.test("pes", "les"));    // true
        System.out.println(stejnaDelka.test("pes", "kocka"));  // false
    }

    // ------------------------------------------------------------------------------------
    // Úloha 3.5, dělení nulou, úloha 3.6
    // ------------------------------------------------------------------------------------

    /**
     * Úloha 3.5 – vlastní {@link Greeting}.
     *
     * <p>Výstup: třikrát „Ahoj“; volání s nulou nic nepřidá.</p>
     */
    static void pozdrav() {
        // Greeting: dva vstupy (String, int), bez výsledku. Tělo se provede při repeat().
        Greeting greeting = (text, count) -> {
            for (int i = 0; i < count; i++) {
                System.out.println(text);
            }
        };
        greeting.repeat("Ahoj", 3);
        greeting.repeat("Ahoj", 0);   // hranice: cyklus se neprovede ani jednou
    }

    /**
     * Celočíselné dělení: výsledek se zkracuje k nule a dělení nulou vyvolá výjimku
     * {@link ArithmeticException}. Vrácení nuly při chybě by zamaskovalo neplatný vstup,
     * proto chybu „neřešíme“ a necháme ji projevit.
     *
     * <p>Výstup: 3, -3, hlášení o dělení nulou.</p>
     */
    static void ukazkaDeleni() {
        Calculator divide = (a, b) -> a / b;
        System.out.println(divide.compute(7, 2));    // 3 (desetinná část se zahodí)
        System.out.println(divide.compute(-7, 2));   // -3 (zkracuje se k nule)
        try {
            divide.compute(7, 0);                    // celočíselné dělení nulou
        } catch (ArithmeticException e) {
            System.out.println("ArithmeticException: " + e.getMessage());
        }
        // U typu double by 7.0 / 0 nevyvolalo výjimku, ale dalo by Infinity – tady máme int.
    }

    /**
     * Zpracuje jména: vybere ta začínající velkým A, převede je na velká písmena a vypíše.
     * V jednom cyklu spolupracují {@code Predicate}, {@code Function} a {@code Consumer}.
     */
    static void jmena(List<String> names) {
        // Predicate<String>: vstup String, výsledek boolean. Kontrola začátku se provede při test().
        Predicate<String> startsA = s -> s.startsWith("A");
        // Function<String, String>: vstup String, výsledek String. Převod se provede při apply().
        Function<String, String> upper = s -> s.toUpperCase(Locale.ROOT);
        // Consumer<String>: vstup String, bez výsledku. Výpis se provede při accept().
        Consumer<String> print = s -> System.out.println(s);

        for (String name : names) {
            if (startsA.test(name)) {              // 1. vybrat
                print.accept(upper.apply(name));   // 2. převést (apply), 3. vypsat (accept)
            }
        }
    }

    /**
     * Úloha 3.6 – zpracování jmen.
     *
     * <p>Výstup: ADAM a ALENA; pro prázdný seznam žádný výpis.</p>
     */
    static void jmena() {
        List<String> names = List.of("Eva", "", "Adam", "Alena");
        jmena(names);
        jmena(List.of());   // hranice: prázdný seznam, nic se nevypíše
    }
}
