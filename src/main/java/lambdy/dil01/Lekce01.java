package lambdy.dil01;

import lambdy.spolecne.Spoustec;
import lambdy.spolecne.Spoustec.Ukazka;

import java.util.ArrayList;
import java.util.Comparator;      // standardní java.util.Comparator<T>, jeho compare() vrací int
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * DÍL 1 – Úvod do lambda výrazů.
 *
 * <p>Obsah: chování jako hodnota, anonymní třída vs. lambda, syntaxe, výrazové a blokové
 * tělo, cílový typ, rozdíl mezi vytvořením a spuštěním lambdy, {@code Comparator},
 * {@code this}, zápis {@code var} a {@code _}, a úlohy 1.1 až 1.5.</p>
 *
 * <p><b>Spuštění:</b> bez argumentů se vypíše nabídka. Například
 * {@code java -cp target/classes lambdy.dil01.Lekce01 1.1} spustí jen úlohu 1.1.</p>
 */
public class Lekce01 {

    public static void main(String[] args) {
        Spoustec.spust("DÍL 1 – Úvod do lambda výrazů", katalog(), args);
    }

    /**
     * Katalog všech ukázek a úloh dílu 1 (pořadí odpovídá pořadí prezentace).
     * Každé {@code Lekce01::metoda} je reference na statickou metodu bez parametrů
     * a bez výsledku, tedy hodnota typu {@link Runnable}.
     */
    static Map<String, Ukazka> katalog() {
        Map<String, Ukazka> k = new LinkedHashMap<>();
        k.put("ukazkaChovaniJakoHodnota", new Ukazka("Předání chování jako argumentu metody", Lekce01::ukazkaChovaniJakoHodnota));
        k.put("ukazkaRunnable", new Ukazka("Anonymní třída vs. lambda (Runnable)", Lekce01::ukazkaRunnable));
        k.put("ukazkaSyntaxe", new Ukazka("Syntaxe lambdy: parametry, šipka, tělo", Lekce01::ukazkaSyntaxe));
        k.put("ukazkaTeloLambdy", new Ukazka("Výrazové a blokové tělo", Lekce01::ukazkaTeloLambdy));
        k.put("ukazkaVytvoreniASpusteni", new Ukazka("Vytvoření a spuštění lambdy jsou dva kroky", Lekce01::ukazkaVytvoreniASpusteni));
        k.put("ukazkaCilovyTyp", new Ukazka("Cílový typ dává lambdě význam", Lekce01::ukazkaCilovyTyp));
        k.put("1.1", new Ukazka("Úloha 1.1 – Runnable a Printer", Lekce01::runnablePrinter));
        k.put("1.2", new Ukazka("Úloha 1.2 – Vlastní Concatenator", Lekce01::spojeni));
        k.put("1.3", new Ukazka("Úloha 1.3 – Tři operace kalkulačky", Lekce01::kalkulacka));
        k.put("ukazkaComparator", new Ukazka("Comparator: Integer.compare místo odčítání", Lekce01::ukazkaComparator));
        k.put("1.4", new Ukazka("Úloha 1.4 – Porovnání délek řetězců", Lekce01::porovnaniDelek));
        k.put("ukazkaThis", new Ukazka("this v lambdě a v anonymní třídě", Lekce01::ukazkaThis));
        k.put("1.5", new Ukazka("Úloha 1.5 – MessageFormatter", Lekce01::formatovani));
        k.put("ukazkaVarAPodtrzitko", new Ukazka("Novější zápis: var a nepoužitý parametr _", Lekce01::ukazkaVarAPodtrzitko));
        return k;
    }

    // ------------------------------------------------------------------------------------
    // Společné ukázky
    // ------------------------------------------------------------------------------------

    /**
     * Pomocná metoda: dostane chování jako argument a provede ho několikrát.
     * Parametr typu {@link Runnable} říká „dej mi úkol bez vstupu a bez výsledku“.
     */
    static void proved(Runnable akce, int kolikrat) {
        for (int i = 0; i < kolikrat; i++) {
            akce.run();   // teprve zde se tělo předané lambdy skutečně vykoná
        }
    }

    /**
     * Problém: někdy potřebujeme metodě předat <b>akci</b> nebo <b>pravidlo</b>.
     * Rozhraní určuje podobu chování, lambda určuje, co se provede.
     *
     * <p>Výstup: dvakrát „Ahoj z lambdy“, pak „Jiné chování, stejná metoda“,
     * potom seznam seřazený podle abecedy a podle délky.</p>
     */
    static void ukazkaChovaniJakoHodnota() {
        // Runnable: bez vstupu, bez výsledku. Lambda se zde jen VYTVOŘÍ, nic se nevypíše.
        Runnable pozdrav = () -> System.out.println("Ahoj z lambdy");
        proved(pozdrav, 2);   // lambda se spustí dvakrát uvnitř metody proved

        // Stejná metoda, jiné chování: lambdu lze napsat rovnou do argumentu.
        proved(() -> System.out.println("Jiné chování, stejná metoda"), 1);

        // Druhý příklad: „jak se mají porovnat dvě hodnoty“ je také chování.
        // List.sort přijímá Comparator<String>: dva vstupy (String, String), výsledek int.
        List<String> slova = new ArrayList<>(List.of("kocka", "pes", "a"));
        slova.sort((x, y) -> x.compareTo(y));                          // pořadí podle abecedy
        System.out.println(slova);
        slova.sort((x, y) -> Integer.compare(x.length(), y.length())); // pořadí podle délky
        System.out.println(slova);
    }

    /**
     * Anonymní třída a lambda pro stejné jednoduché chování.
     *
     * <p>Výstup: „Ahoj“ (anonymní třída) a „Ahoj“ (lambda).</p>
     */
    static void ukazkaRunnable() {
        // Starý způsob: anonymní třída. Vytvoří se objekt bez jména, který implementuje Runnable.
        Runnable ukol = new Runnable() {
            @Override
            public void run() {
                System.out.println("Ahoj");
            }
        };
        ukol.run();

        // Nový způsob: lambda. Překladač ví z deklarace proměnné, že jde o Runnable,
        // takže stačí zapsat jen parametry (zde žádné), šipku a tělo.
        Runnable ukolLambda = () -> System.out.println("Ahoj");
        ukolLambda.run();   // tělo se provede až při run()
    }

    /**
     * Tvary zápisu lambdy. Každý tvar je zde přiřazen k typu, protože lambda
     * bez cílového typu nemá smysl.
     *
     * <p>Výstup: Hotovo / Java / Java / 7 / 7.</p>
     */
    static void ukazkaSyntaxe() {
        // Bez parametrů: prázdné závorky. Runnable nemá vstup ani výsledek.
        Runnable bezParametru = () -> System.out.println("Hotovo");
        // Jeden parametr: závorky lze vynechat; typ (String) zjistí překladač z Printer.print(String).
        Printer jedenParametr = text -> System.out.println(text);
        // Totéž s explicitním typem: pak jsou závorky povinné.
        Printer jedenSTypem = (String text) -> System.out.println(text);
        // Dva parametry: závorky povinné; výrazové tělo, jeho hodnota je výsledek.
        Calculator dvaParametry = (a, b) -> a + b;
        // Blokové tělo: složené závorky a return (u rozhraní s výsledkem).
        Calculator zBloku = (a, b) -> {
            return a + b;
        };

        bezParametru.run();
        jedenParametr.print("Java");
        jedenSTypem.print("Java");
        System.out.println(dvaParametry.compute(3, 4));
        System.out.println(zBloku.compute(3, 4));
    }

    /**
     * Výrazové tělo (jeden výraz, žádné {@code return}) a blokové tělo ({@code { ... }}).
     * Blok, který vrací hodnotu, musí vrátit hodnotu na každé cestě.
     *
     * <p>Výstup: 5, 7, 7, 4.</p>
     */
    static void ukazkaTeloLambdy() {
        // Výrazové tělo: hodnota výrazu a + b je výsledkem lambdy.
        Calculator add = (a, b) -> a + b;
        // Blokové tělo: můžeme použít if; všechny cesty musí skončit příkazem return.
        Calculator max = (a, b) -> {
            if (a > b) {
                return a;
            }
            return b;
        };
        System.out.println(add.compute(2, 3));
        System.out.println(max.compute(7, 3));
        System.out.println(max.compute(3, 7));
        System.out.println(max.compute(4, 4));   // hraniční případ: rovnost
    }

    /**
     * Vytvoření lambdy neznamená její spuštění. Tělo se provede při každém volání {@code run()}.
     *
     * <p>Výstup: A, B, B.</p>
     */
    static void ukazkaVytvoreniASpusteni() {
        Runnable r = () -> System.out.println("B");   // jen vytvoření, nic se nevypíše
        System.out.println("A");
        r.run();   // první spuštění
        r.run();   // druhé spuštění – tělo se provede znovu
    }

    /**
     * Cílový typ: stejný text lambdy znamená něco jiného podle toho, k jakému
     * funkcionálnímu rozhraní se přiřadí.
     *
     * <p>Výstup: 5 (sčítání čísel) a 23 (spojení řetězců).</p>
     */
    static void ukazkaCilovyTyp() {
        // Cílový typ Calculator: a, b jsou int, + je sčítání.
        Calculator secti = (a, b) -> a + b;
        // Cílový typ Concatenator: a, b jsou String, + je spojení řetězců.
        Concatenator spoj = (a, b) -> a + b;
        System.out.println(secti.compute(2, 3));
        System.out.println(spoj.concat("2", "3"));

        // Nepřeložilo by se (lambda nemá cílový typ, Object není funkcionální rozhraní):
        //   Object o = (a, b) -> a + b;
        //   var f = (a, b) -> a + b;
    }

    // ------------------------------------------------------------------------------------
    // Úlohy 1.1 – 1.3
    // ------------------------------------------------------------------------------------

    /**
     * Úloha 1.1 – Runnable a Printer.
     *
     * <p>Výstup: tři řádky – „Welcome“, „Java“ a prázdný řádek.</p>
     */
    static void runnablePrinter() {
        // Runnable: bez vstupu, bez výsledku. Lambda vypíše Welcome až při r.run().
        Runnable r = () -> System.out.println("Welcome");
        // Printer: jeden vstup String, bez výsledku. Lambda vypíše předaný text až při p.print(...).
        Printer p = text -> System.out.println(text);

        r.run();
        p.print("Java");
        p.print("");   // hraniční vstup: prázdný text, vypíše se prázdný řádek
    }

    /**
     * Úloha 1.2 – vlastní {@link Concatenator} (rozhraní je v samostatném souboru).
     *
     * <p>Výstup: AB a B (prázdný první vstup nevadí).</p>
     */
    static void spojeni() {
        // Concatenator: dva vstupy String, výsledek String. Tělo se provede při concat().
        Concatenator c = (a, b) -> a + b;
        System.out.println(c.concat("A", "B"));
        System.out.println(c.concat("", "B"));   // prázdný řetězec nezpůsobí chybu
    }

    /**
     * Úloha 1.3 – tři operace kalkulačky.
     *
     * <p>Výstup pro (10, 4): 14, 40, 6. Výstup pro (-2, 0): -2, 0, -2.</p>
     */
    static void kalkulacka() {
        // Calculator: dva vstupy int, výsledek int. Každá lambda je jiná operace.
        Calculator add = (a, b) -> a + b;
        Calculator multiply = (a, b) -> a * b;
        Calculator subtract = (a, b) -> a - b;

        System.out.println(add.compute(10, 4));
        System.out.println(multiply.compute(10, 4));
        System.out.println(subtract.compute(10, 4));
        System.out.println(add.compute(-2, 0));        // hraniční vstup: záporné číslo a nula
        System.out.println(multiply.compute(-2, 0));
        System.out.println(subtract.compute(-2, 0));
    }

    // ------------------------------------------------------------------------------------
    // Comparator a úloha 1.4
    // ------------------------------------------------------------------------------------

    /**
     * {@code Comparator<T>} má metodu {@code int compare(T a, T b)}. Záleží na
     * <b>znaménku</b> výsledku: záporné = a je před b, nula = shodné, kladné = a je za b.
     *
     * <p>Odčítání {@code a - b} není obecně vhodné, protože u velkých čísel
     * přeteče a znaménko je pak špatně. {@link Integer#compare(int, int)} je bezpečné.</p>
     *
     * <p>Výstup: -1, 0, 1, potom ukázka přetečení.</p>
     */
    static void ukazkaComparator() {
        Comparator<Integer> cmp = (a, b) -> Integer.compare(a, b);
        System.out.println(cmp.compare(5, 10));   // -1
        System.out.println(cmp.compare(5, 5));    // 0
        System.out.println(cmp.compare(10, 5));   // 1

        // Proč ne odčítání: MAX_VALUE je největší int, -1 je menší; správně má vyjít „větší“.
        int velke = Integer.MAX_VALUE;
        int male = -1;
        System.out.println("Odčítání:       " + (velke - male) + "  (přetekl int, výsledek je záporný = špatně)");
        System.out.println("Integer.compare: " + Integer.compare(velke, male) + "  (správně kladné)");
    }

    /**
     * Úloha 1.4 – porovnání délek řetězců pomocí {@code java.util.Comparator<String>}.
     *
     * <p>Výstup: -1, -1, 0 (významné je znaménko: záporné, záporné, nula).</p>
     */
    static void porovnaniDelek() {
        // Comparator<String>: dva vstupy String, výsledek int. Porovnáváme DÉLKY, ne obsah.
        Comparator<String> podleDelky = (a, b) -> Integer.compare(a.length(), b.length());

        System.out.println(podleDelky.compare("pes", "kocka"));   // 3 < 5  -> záporné
        System.out.println(podleDelky.compare("", "a"));          // 0 < 1  -> záporné (hranice: prázdný text)
        System.out.println(podleDelky.compare("pes", "les"));     // 3 = 3  -> nula
    }

    // ------------------------------------------------------------------------------------
    // this, MessageFormatter, var a _
    // ------------------------------------------------------------------------------------

    /**
     * Pomocná třída pro ukázku významu {@code this}.
     */
    static class Okoli {

        @Override
        public String toString() {
            return "vnější objekt Okoli";
        }

        /**
         * Porovná {@code this} v anonymní třídě a v lambdě.
         * V lambdě znamená {@code this} totéž co mimo ni (objekt {@code Okoli});
         * v anonymní třídě označuje instanci té anonymní třídy.
         */
        void porovnej() {
            Runnable anonymni = new Runnable() {
                @Override
                public String toString() {
                    return "instance anonymní třídy";
                }

                @Override
                public void run() {
                    System.out.println("this v anonymní třídě: " + this);
                    System.out.println("Okoli.this z anonymní třídy: " + Okoli.this);
                }
            };
            // Lambda nemá vlastní „this“; používá this okolní metody.
            Runnable lambda = () -> System.out.println("this v lambdě: " + this);

            anonymni.run();
            lambda.run();
        }
    }

    /**
     * Rozdíl mezi lambdou a anonymní třídou: význam {@code this} a vlastní stav.
     *
     * <p>Výstup: čtyři řádky s {@code this}, potom „Spuštění č. 1“ a „Spuštění č. 2“.</p>
     */
    static void ukazkaThis() {
        new Okoli().porovnej();

        // Anonymní třída může mít vlastní pole (stav). Lambda ne – nemá vlastní členy.
        Runnable pocitadlo = new Runnable() {
            private int pocet = 0;

            @Override
            public void run() {
                pocet++;
                System.out.println("Spuštění č. " + pocet);
            }
        };
        pocitadlo.run();
        pocitadlo.run();
        // Anonymní třída také může rozšiřovat třídu (nejen implementovat rozhraní);
        // lambda vyžaduje funkcionální rozhraní.
    }

    /**
     * Úloha 1.5 – {@link MessageFormatter} (rozhraní je v samostatném souboru).
     *
     * <p>Výstup pro Tom: „Hello, Tom“, „WELCOME, TOM“, „User: Tom“.
     * Pro prázdné jméno zůstane jen prefix: „Hello, “, „WELCOME, “, „User: “.</p>
     */
    static void formatovani() {
        // MessageFormatter: vstup String (jméno), výsledek String (zpráva).
        MessageFormatter f1 = n -> "Hello, " + n;
        // toUpperCase(Locale.ROOT) zajistí stejný výsledek na každém počítači (bez vlivu jazykového nastavení).
        MessageFormatter f2 = n -> "WELCOME, " + n.toUpperCase(Locale.ROOT);
        MessageFormatter f3 = n -> "User: " + n;

        System.out.println(f1.format("Tom"));
        System.out.println(f2.format("Tom"));
        System.out.println(f3.format("Tom"));
        System.out.println(f1.format(""));    // hranice: prázdné jméno, zůstane jen prefix
        System.out.println(f2.format(""));
        System.out.println(f3.format(""));
    }

    /**
     * Rozšíření: {@code var} u parametrů (Java 11+) a nepoužitý parametr {@code _} (Java 22+).
     * Pro začátek používej běžný zápis; tohle je jen doplňující informace.
     *
     * <p>Výstup: 7 a „Hotovo“.</p>
     */
    static void ukazkaVarAPodtrzitko() {
        // var u všech parametrů: typ se odvodí z cílového typu Calculator. Všechny parametry musí používat var.
        Calculator add = (var a, var b) -> a + b;
        System.out.println(add.compute(3, 4));

        // Nepoužitý parametr: podtržítko říká „hodnotu dostanu, ale nepotřebuji ji“.
        Printer signal = _ -> System.out.println("Hotovo");
        signal.print("tento text se nepoužije");

        // Nefunguje: var f = (a, b) -> a + b;   // chybí cílový typ, překladač nemá z čeho odvodit typy
    }
}
