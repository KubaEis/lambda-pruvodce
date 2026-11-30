package lambdy.dil05;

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
 * DÍL 5 – Zachycování proměnných v lambdách.
 *
 * <p><b>Základní pravidlo:</b> lambda smí použít lokální proměnnou z okolní metody, jen když
 * je ta proměnná {@code final} nebo <i>effectively final</i> (po inicializaci se do ní už
 * nikdy nepřiřadí – ani před lambdou, ani po ní). Lambda tak zachytí <b>hodnotu</b>.
 * Obsah objektu (například seznamu) měnit lze, novou referenci přiřadit nelze.</p>
 *
 * <p><b>Spuštění:</b> bez argumentů se vypíše nabídka, například
 * {@code java -cp target/classes lambdy.dil05.Lekce05 5.1}.</p>
 */
public class Lekce05 {

    public static void main(String[] args) {
        Spoustec.spust("DÍL 5 – Zachycování proměnných v lambdách", katalog(), args);
    }

    /** Katalog ukázek a úloh dílu 5 v pořadí prezentace. */
    static Map<String, Ukazka> katalog() {
        Map<String, Ukazka> k = new LinkedHashMap<>();
        k.put("ukazkaLimit", new Ukazka("Lambda používá hodnotu z okolí", Lekce05::ukazkaLimit));
        k.put("ukazkaPravidlo", new Ukazka("final a effectively final", Lekce05::ukazkaPravidlo));
        k.put("ukazkaSeznam", new Ukazka("Stejný seznam, nový obsah", Lekce05::ukazkaSeznam));
        k.put("ukazkaNovaKolekce", new Ukazka("Nová reference × změna obsahu", Lekce05::ukazkaNovaKolekce));
        k.put("5.1", new Ukazka("Úloha 5.1 – Zachycení hodnoty (A, B, C a oprava B)", Lekce05::zachyceni));
        k.put("5.2", new Ukazka("Úloha 5.2 – Součet cyklem (a mapToInt)", Lekce05::soucet));
        k.put("ukazkaPoleJakoDrzak", new Ukazka("Doplněk: pole jako měnitelný držák", Lekce05::ukazkaPoleJakoDrzak));
        k.put("5.3", new Ukazka("Úloha 5.3 – Studenti podle jména", Lekce05::propojeni));
        return k;
    }

    // ------------------------------------------------------------------------------------
    // Ukázky
    // ------------------------------------------------------------------------------------

    /**
     * Lambda používá hodnotu z okolní metody – říkáme, že ji <b>zachytí</b>.
     *
     * <p>Výstup: 10.</p>
     */
    static void ukazkaLimit() {
        int limit = 10;                                    // jediné přiřazení → effectively final
        // Runnable: bez vstupu, bez výsledku. Lambda zachytí hodnotu 10 proměnné limit.
        Runnable r = () -> System.out.println(limit);
        r.run();                                           // tělo se provede až zde
    }

    /**
     * Pravidlo {@code final} / effectively final. Počítá se každé další přiřazení:
     * {@code limit = 11;}, {@code limit += 1;}, {@code limit++}. Pravidlo platí před
     * zápisem lambdy i po něm.
     *
     * <p>Výstup: 5 a 5.</p>
     */
    static void ukazkaPravidlo() {
        final int explicitni = 5;     // výslovně final
        int implicitni = 5;           // jen jedno přiřazení → effectively final (bez klíčového slova)
        Runnable r1 = () -> System.out.println(explicitni);
        Runnable r2 = () -> System.out.println(implicitni);
        r1.run();
        r2.run();

        // Takto by to NEPROŠLO překladem:
        //   int limit = 10;
        //   Runnable r = () -> System.out.println(limit);
        //   limit++;     // chyba: "Variable used in lambda expression should be final or effectively final"
        // Stačí i přiřazení PŘED lambdou: "int x = 1; x++; Runnable r = () -> ... x ...;" také selže,
        // protože x pak už není přiřazeno jen jednou.
    }

    /**
     * Změna <b>obsahu</b> zachyceného objektu je povolená. Lambda drží stejnou referenci
     * na seznam, takže uvidí i prvky přidané později.
     *
     * <p>Výstup: [Eva, Adam].</p>
     */
    static void ukazkaSeznam() {
        List<String> names = new ArrayList<>();
        names.add("Eva");
        // Lambda zachytila referenci na seznam names (ne jeho kopii).
        Runnable read = () -> System.out.println(names);
        names.add("Adam");        // add() změní obsah stejného seznamu, reference zůstává
        read.run();               // vypíše [Eva, Adam]
    }

    /**
     * Nová reference do zachycené proměnné by se nepřeložila, změna obsahu ano.
     * Chceš-li seznam „vyměnit“, nahraď jeho obsah ({@code clear()} + {@code addAll()}).
     *
     * <p>Výstup: [X, Y].</p>
     */
    static void ukazkaNovaKolekce() {
        List<String> names = new ArrayList<>(List.of("Eva"));
        Runnable read = () -> System.out.println(names);

        // names = new ArrayList<>();   // CHYBA PŘEKLADU: přiřazení nové reference do zachycené proměnné

        names.clear();                  // povoleno: mění obsah stejného objektu
        names.addAll(List.of("X", "Y"));
        read.run();
    }

    // ------------------------------------------------------------------------------------
    // Úloha 5.1
    // ------------------------------------------------------------------------------------

    /**
     * Úloha 5.1 – posuď příklady A, B a C a oprav B pomocí proměnné {@code snapshot}.
     *
     * <p>Výstup: 1 (příklad A), [A] (příklad C), verdikt A/B/C a 2 (opravené B).</p>
     */
    static void zachyceni() {
        // ---- Příklad A: PŘELOŽÍ SE. x dostane hodnotu jednou. ----
        int x = 1;
        Runnable a = () -> System.out.println(x);
        a.run();

        // ---- Příklad B: NEPŘELOŽÍ SE (proto je zde jen v komentáři). ----
        //   int changing = 1;
        //   changing++;
        //   Runnable b = () -> System.out.println(changing);
        //   changing++;      // další přiřazení do zachycené proměnné → chyba překladu
        // Důvod: changing je přiřazena víckrát, tedy není effectively final.

        // ---- Příklad C: PŘELOŽÍ SE. Mění se obsah seznamu, ne proměnná list. ----
        List<String> list = new ArrayList<>();
        Runnable c = () -> System.out.println(list);
        list.add("A");
        c.run();

        System.out.println("A: přeloží se (jedno přiřazení)");
        System.out.println("B: nepřeloží se (změny proměnné před i po lambdě)");
        System.out.println("C: přeloží se (mění se obsah seznamu, ne reference)");

        // ---- Oprava B: uchovej hodnotu do nové proměnné snapshot. ----
        int changing = 1;
        changing++;                     // changing je teď 2
        int snapshot = changing;        // nová proměnná, přiřazena PRÁVĚ JEDNOU → effectively final
        Runnable r = () -> System.out.println(snapshot);   // zachytí hodnotu 2
        changing++;                     // changing je 3, ale lambda ji nepoužívá, takže to nevadí
        r.run();                        // vypíše 2 – hodnotu uloženou po prvním zvýšení
    }

    // ------------------------------------------------------------------------------------
    // Úloha 5.2
    // ------------------------------------------------------------------------------------

    /**
     * Součet cyklem for-each: proměnná {@code sum} se mění přímo v metodě, nikoliv v lambdě.
     */
    static int soucetCyklem(List<Integer> numbers) {
        int sum = 0;                      // součet začíná na nule
        for (int number : numbers) {
            sum += number;                // měníme lokální proměnnou – v cyklu to smíme
        }
        return sum;                       // pro prázdný seznam se tělo cyklu neprovede a sum zůstane 0
    }

    /**
     * Součet streamem: {@code mapToInt} převede {@code Integer} na {@code int},
     * {@code sum} ukončí výpočet. Žádná měnitelná lokální proměnná není potřeba.
     */
    static int soucetStreamem(List<Integer> numbers) {
        return numbers.stream()
                .mapToInt(n -> n)         // ToIntFunction<Integer>: rozbalí Integer na int
                .sum();
    }

    /**
     * Úloha 5.2 – součet cyklem (a navíc streamem, jak požaduje README výchozího projektu).
     *
     * <p>Výstup: 6, 6 pro [1, 2, 3]; 0, 0 pro [].</p>
     */
    static void soucet() {
        List<Integer> numbers = List.of(1, 2, 3);
        System.out.println(soucetCyklem(numbers));
        System.out.println(soucetStreamem(numbers));

        List<Integer> prazdny = List.of();
        System.out.println(soucetCyklem(prazdny));
        System.out.println(soucetStreamem(prazdny));

        // CHYBA PŘEKLADU (jen v komentáři): lambda by měnila zachycenou lokální proměnnou.
        //   int sum = 0;
        //   numbers.forEach(n -> sum += n);       // sum není effectively final
        //   Runnable r = () -> sum++;             // totéž
    }

    /**
     * Doplněk: pokud musíš z lambdy „měnit číslo“, lze změnit obsah pole. Reference na pole
     * se nemění, mění se jen jeho prvek. Je to jen ukázka principu – pro součet je lepší
     * {@code sum()} nebo cyklus.
     *
     * <p>Výstup: 6.</p>
     */
    static void ukazkaPoleJakoDrzak() {
        int[] drzak = {0};                                  // reference na pole se už nezmění
        List.of(1, 2, 3).forEach(n -> drzak[0] += n);       // mění se obsah pole, ne proměnná drzak
        System.out.println(drzak[0]);
    }

    // ------------------------------------------------------------------------------------
    // Úloha 5.3
    // ------------------------------------------------------------------------------------

    /**
     * Vybere jména začínající na prefix, vytvoří z nich studenty a vypíše je.
     * Spolupracují zde všechny čtyři základní rozhraní i reference na konstruktor.
     *
     * @param names  vstupní seznam jmen
     * @param prefix začátek hledaných jmen
     * @return seznam vytvořených studentů (u prázdného vstupu prázdný)
     */
    static List<Student> vyberStudenty(List<String> names, String prefix) {
        // Predicate: vstup String, výsledek boolean. Zachycuje prefix (effectively final parametr).
        Predicate<String> startsWithPrefix = s -> s.startsWith(prefix);
        // Function: vstup jméno, výsledek Student. Student::new = konstruktor Student(String).
        Function<String, Student> studentFactory = Student::new;
        // Supplier: bez vstupu, výsledek nový prázdný seznam. ArrayList::new = konstruktor bez parametrů.
        Supplier<List<Student>> listFactory = ArrayList::new;
        // Consumer: vstup Student, bez výsledku. Vypíše jméno.
        Consumer<Student> print = s -> System.out.println(s.getName());

        List<Student> selected = listFactory.get();         // 1. Supplier vytvoří seznam
        for (String name : names) {                         // 2. cyklus for-each prochází vstup
            if (startsWithPrefix.test(name)) {              // 3. Predicate vybírá
                Student student = studentFactory.apply(name);   // 4. Function vytvoří studenta
                selected.add(student);                      // 5. změna OBSAHU seznamu (reference je stále stejná)
                print.accept(student);                      // 6. Consumer vypíše jméno
            }
        }
        return selected;
    }

    /**
     * Úloha 5.3 – studenti podle jména (rozšiřující).
     *
     * <p>Výstup: Adam a Alena na dvou řádcích; pro prázdný vstup nic.</p>
     */
    static void propojeni() {
        List<String> names = List.of("Eva", "", "Adam", "Alena");
        String prefix = "A";
        vyberStudenty(names, prefix);
        vyberStudenty(List.of(), prefix);   // hranice: prázdný vstup → prázdný seznam, žádný výpis
    }
}
