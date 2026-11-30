# Audit zdrojových materiálů a kontrola úplnosti

Tento dokument zaznamenává nesrovnalosti nalezené v přiložených materiálech (prezentace, `zadani.pdf`, `Reseni.java`,
`Lambda-master.zip`), způsob jejich vyřešení a kontrolní seznam úplnosti.

## A. Nesrovnalosti v původním ZIP projektu

| # | Nález | Řešení v tomto projektu |
|---|---|---|
| 1 | `dil01/Comparator.java` – vlastní rozhraní s `String compare(...)`; úloha 1.4 v prezentaci používá `java.util.Comparator<String>` (`int compare`). Vlastní typ zastiňoval standardní, `Lekce01` používala raw type `Comparator` a výsledek balila do `String`. | Vlastní `Comparator` **odstraněn**. Úloha 1.4 používá `java.util.Comparator<String>` a `Integer.compare`. Importy jsou explicitní (žádné `java.util.*`), takže ke kolizi nemůže dojít. |
| 2 | V `main()` bylo aktivních více volání naráz (`Lekce01`: všech 6; `Lekce02`: 3; `Lekce03`: 7; `Lekce04`: 4; `Lekce05`: 1). | Žádný `main` nespouští nic automaticky. Společná třída `lambdy.spolecne.Spoustec` vypíše nabídku nebo spustí jen zadané klíče (`1.1`, `ukazkaThis`…, nebo `vse`). |
| 3 | Hotová řešení s následným komentářem `// TODO …` (všechny lekce); `ukazkaRunnable` obsahovala zakomentovanou anonymní třídu a lambdu zároveň. | Všechna `TODO` odstraněna; anonymní třída a lambda jsou obě živé v samostatné ukázce. |
| 4 | `Lekce01.formatovani()` používala `Dan`, `Stepik`, `Ondra` místo zadaných hodnot. | Sjednoceno: `Tom` a prázdný řetězec, tři formátovače (`Hello, `, `WELCOME, `, `User: `). |
| 5 | Soubory a rozhraní z README už v ZIPu existovaly (`Concatenator`, `MessageFormatter`, `Greeting`…). `Greeting` neměl `@FunctionalInterface` ani Javadoc. | Zkontrolovány všechny soubory; nic se nevytvářelo dvakrát. U `Greeting` přidána `@FunctionalInterface`. |
| 6 | Složka `out/` s `.class` soubory, `.idea/`, `lambdy_start.iml`. | **Nepřenesena.** Ignoruje je `.gitignore` (`target/`, `out/`, `.idea/`, `*.iml`). |
| 7 | `Reseni.java` stál mimo ZIP; obsahuje `public class ProcviceniLambdy`, ale soubor se jmenuje `Reseni.java`. | Uloženo jako `procviceni/ProcviceniLambdy.java` (jinak by se **nepřeložil**: veřejná třída musí mít stejný název jako soubor). Všechny čtyři úlohy zachovány. |

## B. Další nesrovnalosti nalezené při revizi

| # | Nález | Řešení |
|---|---|---|
| 8 | `Lekce03.consumer()` volala jen `both.accept("Java")`; zadání 3.1 vyžaduje i prázdný řetězec (čtyři řádky). | Doplněno `both.accept("")`. |
| 9 | `Lekce03.ukazkaPredikaty()` byla prázdná (jen `TODO`), přestože ji prezentace rozepisuje na 3 snímcích. | Implementována celá (positive/even, and/or, negate/not/isEqual). |
| 10 | `Lekce03.transformace()` volala `all.apply(" ")` (jedna mezera); prezentace říká „samé mezery“ (`"   "`). | Použito `"   "`; výsledek je v obou případech `Vysledek: ` (s koncovou mezerou). |
| 11 | `Lekce05.zachyceni()` používala proměnnou `finalChanging`; zadání říká `snapshot`. | Přejmenováno na `snapshot`. |
| 12 | `Lekce05.propojeni()` obsahovala zakomentovaný kód a překlep `listSellected`. | Vyčištěno, přejmenováno (`listFactory`), logika přesunuta do testovatelné metody `vyberStudenty`. |
| 13 | **Rozpor – úloha 4.1:** prezentace používá `Predicate<String> same = "JAVA"::equalsIgnoreCase`, kdežto README ZIPu říká „BiPredicate pro equalsIgnoreCase“ a ověření „dvojice java/JAVA“. | Hlavní řešení `reference()` následuje **prezentaci** (3 řádky `Java`, `0`, `true`; shoduje se i s kódem ve ZIPu). `BiPredicate<String,String> = String::equalsIgnoreCase` je v samostatné ukázce `ukazkaBiPredicate`. |
| 14 | **Rozpor – příklady A/B/C (5.1):** `ZACHYCENI_ABC.txt` se liší od prezentace (B: jen `y++` po lambdě; C: `list.add("A")` uvnitř lambdy). | Verdikty jsou stejné: A ano, B ne, C ano. Použita verze z prezentace; varianta z `.txt` vedla ke stejnému závěru (B – přiřazení po lambdě porušuje pravidlo; C – mění se jen obsah). Obě jsem ověřil překladačem. |
| 15 | **Rozpor – úloha 5.2:** prezentace žádá součet jen cyklem; README ZIPu žádá cyklus **i** `mapToInt().sum()` (dvě řádky, 6 a 6 / 0 a 0). | Implementováno obojí (`soucetCyklem`, `soucetStreamem`); výstup `6, 6, 0, 0`. |
| 16 | Prezentace 3 zmiňuje „připravené jsou ICalculator“; v ZIPu je `Calculator`. | Používá se `Calculator` (shoduje se se zbytkem materiálů). |
| 17 | Prezentace odkazují na cestu `projekt_start/src/lambdy/dilNN/…`; ZIP má `Lambda-master/src/lambdy/…`. | Struktura převedena na Maven (`src/main/java/lambdy/…`); názvy balíčků zůstaly. |
| 18 | Prezentace 1 předvádí `_` jako nepoužitý parametr (Java 22+). | Funguje na JDK 25; v pom.xml `release 25`. |

## C. Poznámky k ověření v tomto prostředí

* Prostředí, kde byl projekt vytvořen, mělo jen JRE 21 s modulem překladače, bez Mavenu a bez přístupu k síti.
  Zdrojové soubory byly přeloženy tímto překladačem (`--source 21 --enable-preview`, kvůli `_`) a **všechny ukázky byly spuštěny**;
  výstupy v dokumentaci pocházejí z tohoto spuštění.
* **81 JUnit testů** bylo spuštěno proti minimální lokální náhradě JUnit API (jen `@Test` a použité `Assertions`); všechny prošly.
  Samotné příkazy `mvn clean test` a `mvn package` zde **nemohly být spuštěny** – je třeba je jednou spustit u tebe
  (verze pluginů v `pom.xml` jsou ty, které znám; pokud IntelliJ/Maven nahlásí starší nebo chybějící verzi, zvyš ji).
* Tvrzení „kód se nepřeloží“ (příklad B, `limit++`, `names = new ArrayList<>()`, `forEach(n -> sum += n)`, `var f = (a, b) -> a + b`,
  `Object o = (a, b) -> a + b`, druhá abstraktní metoda v `@FunctionalInterface`) bylo ověřeno skutečným překladačem.
* Nedeterministické ukázky (`ukazkaParalelni` – sdílený čítač, `Math.random`, aktuální čas) se při opakovaném spuštění liší;
  testy u nich ověřují pouze stabilní vlastnosti.

## D. Kontrolní seznam úplnosti

### Díl 1 → [kapitola](01-uvod-do-lambd.md), `Lekce01`
| Téma | Kde |
|---|---|
| Předání chování jako hodnoty | `ukazkaChovaniJakoHodnota` |
| Anonymní třída, rozdíl vůči lambdě, `this` | `ukazkaRunnable`, `ukazkaThis` |
| Syntaxe, parametry, tělo, výrazové × blokové | `ukazkaSyntaxe`, `ukazkaTeloLambdy` |
| Cílový typ, funkcionální rozhraní, `@FunctionalInterface` | `ukazkaCilovyTyp`, kap. §5 |
| Vytvoření × spuštění | `ukazkaVytvoreniASpusteni` |
| `Runnable`, `Printer`, `Calculator`, `Concatenator`, `MessageFormatter` | úlohy 1.1, 1.2, 1.3, 1.5 |
| `Comparator`, `Integer.compare` místo odčítání | `ukazkaComparator`, úloha 1.4 |
| `var` a `_` | `ukazkaVarAPodtrzitko` |
| Úlohy 1.1–1.5 | klíče `1.1`–`1.5` |

### Díl 2 → [kapitola](02-funkcionalni-styl.md), `Lekce02`
| Téma | Kde |
|---|---|
| Imperativní / deklarativní / funkcionální styl | `ukazkaImperativni`, kap. §2 |
| Čisté funkce, vedlejší účinky, modifikace kolekcí | `ukazkaCistyVypocet`, `ukazkaVedlejsiUcinek`, `ukazkaModifikaceKolekci` |
| Stream API: zdroj / mezilehlé / terminální | `ukazkaZdrojTransformaceVysledek` |
| `filter`, `map`, `forEach`, `sum`, `distinct`, `toList`, `IntStream.rangeClosed` | `ukazkaSoucet`, `ukazkaSlova`, `ukazkaDuplicity`, úloha 2.1 |
| Líné vyhodnocení, jednorázovost | `ukazkaLinost` |
| Sekvenční × paralelní, sdílený stav | `ukazkaParalelni` |
| `for` × `for-each` × stream | `ukazkaTriZpusoby` |
| Úloha 2.1 včetně prázdného vstupu | klíč `2.1` |

### Díl 3 → [kapitola](03-funkcionalni-rozhrani.md), `Lekce03`
| Téma | Kde |
|---|---|
| Funkcionální rozhraní, abstraktní/default/static/private | `ukazkaFunkcionalniRozhrani`, `TextAction` |
| `Consumer` (`accept`, `andThen`) | `ukazkaConsumer`, 3.1 |
| `Predicate` (`test`, `and`, `or`, `negate`, `not`, `isEqual`, intervaly) | `ukazkaPredikaty`, `ukazkaHranice`, 3.2 |
| `Function` (`apply`, `andThen`, `compose`, `identity`) | `ukazkaFunction`, `ukazkaSkladaniFunkci`, 3.3 |
| `Supplier` (náhoda, čas, nové objekty, líné vytváření) | `ukazkaSupplier`, 3.4 |
| `UnaryOperator`, `IntUnaryOperator`, `ToIntFunction`, `IntFunction`, `BiFunction`, `BiPredicate` | `ukazkaRozsirena` |
| Známky, `switch` výraz, `DateTimeFormatter`, `LocalTime` | úloha 3.4 |
| Dělení nulou | `ukazkaDeleni` |
| Úlohy 3.1–3.6 | klíče `3.1`–`3.6` |

### Díl 4 → [kapitola](04-reference-na-metody.md), `Lekce04`
| Téma | Kde |
|---|---|
| Čtyři typy referencí (`Integer::parseInt`, `System.out::println`, `String::length`, `ArrayList::new`) | `ukazkaCtyriTvary`, `ukazkaStatickaMetoda`, `ukazkaOdkudObjekt` |
| Původní lambda × reference, co je před/za `::`, kdy se zavolá | kap. §2, `ukazkaTisk` |
| `Student::new`, `Function<String, Student>` | `ukazkaKonstruktory`, 4.3 |
| `Supplier<List<String>>`, nezávislé seznamy | 4.3, `ukazkaKdySeVolaKonstruktor` |
| `Comparator.comparingInt`, `String::length`, `words.sort()` | 4.2 |
| `BiPredicate`, `String::equalsIgnoreCase` | `ukazkaBiPredicate` |
| Úlohy 4.1–4.3 | klíče `4.1`, `4.2`, `4.3` |

### Díl 5 → [kapitola](05-zachycovani-promennych.md), `Lekce05`
| Téma | Kde |
|---|---|
| Zachycení, `final`, effectively final, `++`/`+=`, před i po lambdě | `ukazkaLimit`, `ukazkaPravidlo`, kap. §2 |
| Změna reference × obsahu, nová kolekce | `ukazkaSeznam`, `ukazkaNovaKolekce`, kap. §3 |
| `snapshot` | úloha 5.1 |
| Příklady A, B, C | úloha 5.1, kap. §4 |
| Úlohy 5.1, 5.2, 5.3 (tok `Predicate`/`Function`/`Supplier`/`Consumer`/`Student::new`/`ArrayList::new`/for-each) | klíče `5.1`, `5.2`, `5.3`, kap. §6 |

### Předtestové procvičení → [kapitola](06-predtestove-procviceni.md), `ProcviceniLambdy`
Rozjezd, úlohy 1–4 včetně očekávaných výstupů (`4 4`; `[Vašek] [Ondra]`; `3`; `4`) a společné kontroly.

### Doplňková dokumentace
[Slovníček](slovnicek-pojmu.md) · [Studijní plán](studijni-plan.md) · tento audit.
