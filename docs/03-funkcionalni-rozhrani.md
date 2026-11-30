# Díl 3 – Funkcionální rozhraní

> Kód: [`Lekce03`](../src/main/java/lambdy/dil03/Lekce03.java), [`TextAction`](../src/main/java/lambdy/dil03/TextAction.java),
> [`Greeting`](../src/main/java/lambdy/dil03/Greeting.java), [`Calculator`](../src/main/java/lambdy/dil03/Calculator.java)
> Testy: [`Lekce03Test`](../src/test/java/lambdy/dil03/Lekce03Test.java)
> Spuštění: `java -cp target/classes lambdy.dil03.Lekce03 <klíč>`

Tento díl je základ všeho dalšího. K němu se budeš vracet nejčastěji.

## 1. Co je funkcionální rozhraní

**Funkcionální rozhraní = rozhraní s právě jednou abstraktní metodou.** Lambda (nebo reference na metodu)
dodá její tělo.

**Proč jen jedna?** Překladač musí vědět, kterou metodu lambda implementuje. Při dvou abstraktních metodách
by lambda nemohla říct, kterou z nich myslí. Proto je jedna abstraktní metoda podmínkou.

### Abstraktní × default × static × private

| Druh metody v rozhraní | Má tělo? | Počítá se do „jedné abstraktní“? | Volání |
|---|---|---|---|
| abstraktní | ne | **ano** (právě jedna) | na instanci (lambda ji implementuje) |
| `default` | ano | ne | na instanci: `akce.announce()` |
| `static` | ano | ne | přes rozhraní: `TextAction.vypisujici()` |
| `private` | ano | ne | jen uvnitř rozhraní (pomocná logika) |

```java
@FunctionalInterface
public interface TextAction {
    void accept(String text);                     // jediná abstraktní metoda
    default void announce() { System.out.println(oznameni()); }
    static TextAction vypisujici() { return text -> System.out.println(text); }
    private String oznameni() { return "Pripraveno"; }
}
```
Ukázka `ukazkaFunkcionalniRozhrani` → `Text: Java`, `Pripraveno`, `z továrny`.

### K čemu je `@FunctionalInterface`

Anotace není povinná. Překladač díky ní **zkontroluje**, že rozhraní je funkcionální. Přidáš-li druhou
abstraktní metodu, nepřeloží se:
```
error: Unexpected @FunctionalInterface annotation ... is not a functional interface
```
Metody třídy `Object` (např. `equals`) se do počtu nezapočítávají – proto má `Comparator` metodu `equals`
a přesto je funkcionální.

## 2. Přehled čtyř základních rozhraní

| Rozhraní | Vstup | Výsledek | Metoda | Typické použití |
|---|---|---|---|---|
| `Consumer<T>` | `T` | `void` | `accept` | výpis, uložení (vedlejší účinek) |
| `Predicate<T>` | `T` | `boolean` | `test` | podmínka, filtr |
| `Function<T, R>` | `T` | `R` | `apply` | převod hodnoty |
| `Supplier<T>` | žádný | `T` | `get` | dodání nové hodnoty |

Import: `java.util.function.*` (v tomto projektu raději explicitní importy).
**Jak vybrat rozhraní:** podívej se na vstup a výsledek chování – co dostane a co má vrátit.

## 3. Consumer<T>

* **Přijímá** jednu hodnotu typu `T`, **nevrací nic**.
* Metoda **`accept(T)`**.
* Použití pro **vedlejší účinky**: výpis, přidání do seznamu, odeslání zprávy.
* **`andThen(další)`** vytvoří Consumer, který provede nejdřív původní akci a **potom** další; obě dostanou **stejný vstup**.

```java
Consumer<String> print = s -> System.out.println(s);
Consumer<String> length = s -> System.out.println(s.length());
Consumer<String> both = print.andThen(length);
both.accept("Java");   // Java, 4
both.accept("");       // (prázdný řádek), 0
```
Ukázka `ukazkaConsumer` → `Java`, `Java`, `4`, `[Eva]` (poslední řádek: `Consumer<List<String>>` přidávající do seznamu).

**Úloha 3.1** (`consumer()`, klíč `3.1`) → čtyři řádky: `Java`, `4`, prázdný řádek, `0`.

## 4. Predicate<T>

* **Přijímá** `T`, **vrací** `boolean`. Metoda **`test(T)`**.

| Metoda | Význam |
|---|---|
| `a.and(b)` | platí **obě** podmínky |
| `a.or(b)` | platí **aspoň jedna** |
| `a.negate()` | opačný výsledek |
| `Predicate.not(p)` | statická negace (hodí se u referencí na metody: `Predicate.not(String::isEmpty)`) |
| `Predicate.isEqual(x)` | predikát „je rovno `x`“ (přes `equals`) |

```java
Predicate<Integer> positive = n -> n > 0;
Predicate<Integer> even = n -> n % 2 == 0;
positive.and(even).test(4);    // true
positive.and(even).test(3);    // false
positive.or(even).test(-2);    // true
even.negate().test(3);         // true
Predicate.isEqual("Java").test("java");   // false (velikost písmen)
```
Ukázka `ukazkaPredikaty` → `false, true, true, false, true, true, false, false`.

### Intervaly a hraniční hodnoty

Pozor na `<` × `<=`. Zápis intervalu: `(` = mez **není** zahrnuta, `]` = mez **je** zahrnuta.

| Podmínka | Interval |
|---|---|
| `n > 10 && n <= 100` | `(10, 100]` |
| `n >= 3 && n < 6` | `[3, 6)` |
| `s.length() > 5 && s.length() < 10` | délky 6, 7, 8, 9 |

Vždy testuj: hodnotu **na hranici**, **těsně uvnitř** a **těsně vně** (`ukazkaHranice`: `Lambda` → true, `Functional` → false, 5 znaků → false).

**Úloha 3.2** – interval `(10, 100]` (`interval()`, klíč `3.2`):

| `n` | `inRange` | `outside` |
|---|---|---|
| 10 | false | true |
| 11 | true | false |
| 100 | true | false |
| 101 | false | true |

`outside = inRange.negate()` má vždy opačný výsledek.

## 5. Function<T, R>

* **Vstupní** typ `T`, **výstupní** typ `R` (mohou být stejné). Metoda **`apply(T)`** vrací `R`.
* Slouží k **převodu hodnot**.

```java
Function<String, Integer> length = s -> s.length();   // String → Integer
Function<String, String> prefix = s -> "User: " + s;  // String → String
```

### `andThen` × `compose` – záleží na pořadí

| Zápis | Pořadí | Příklad s `plusDva`, `krat3` pro vstup 4 |
|---|---|---|
| `f.andThen(g)` | nejdřív **f**, potom **g** | `(4 + 2) * 3 = 18` |
| `f.compose(g)` | nejdřív **g**, potom **f** | `4 * 3 + 2 = 14` |

`f.compose(g)` je totéž jako `g.andThen(f)`. Z prezentace: `upper.compose(trim).andThen(prefix)` =
nejdřív `trim`, pak `upper`, pak `prefix` → pro `" java "` dá `Vysledek: JAVA`.
Skládání může **měnit typ**: `Function<String,Integer>.andThen(n -> "délka=" + n)` je `Function<String,String>`.

### `Function.identity()`
Vrací svůj vstup beze změny; neutrální krok při skládání. Ukázky: `ukazkaFunction`, `ukazkaSkladaniFunkci` → `18`, `14`, `Vysledek: JAVA`, `délka=4`.

**Úloha 3.3** (`transformace()`, klíč `3.3`): `all = strip.andThen(upper).andThen(prefix)`:

| Volání | Výstup |
|---|---|
| `all.apply(" java ")` | `Vysledek: JAVA` |
| `all.apply("   ")` | `Vysledek: ` (prefix s koncovou mezerou; `strip` dal prázdný řetězec) |
| `Function.identity().apply("Java")` | `Java` |

## 6. Supplier<T>

* **Nepřijímá žádný vstup** – hodnotu si vyrobí sám (náhoda, čas, nový objekt).
* Vrací `T`, metoda **`get()`**.
* Hodnota vzniká **až při zavolání `get()`** a při každém volání **znovu**.

```java
Supplier<StringBuilder> novy = () -> new StringBuilder();
StringBuilder a = novy.get();   // nový objekt
StringBuilder b = novy.get();   // jiný nový objekt
```

Použití: **náhodné hodnoty** (`() -> Math.random()`, kostka s `Random`), **aktuální čas**
(`() -> LocalTime.now()`), **nové objekty** (`() -> new ArrayList<>()`).
Ukázka `ukazkaSupplier`: hlášení „Supplier je vytvořen.“ předchází hlášení z těla (to se provede až při `get()`);
dva nezávislé `StringBuilder`y (`A` a prázdný); tři hody kostkou se **semínkem** `new Random(42)` (`3, 4, 1` – opakovatelné);
dvě náhodná čísla z `[0, 1)` (pokaždé jiná).

### Úloha 3.4 – Známka a čas (`dodavatele()`, klíč `3.4`)

**Mapování známek 1–5 na text** pomocí `switch` výrazu (`->` zápis, vrací hodnotu, bez `break`):
```java
IntFunction<String> describe = grade -> switch (grade) {
    case 1 -> "vyborne";
    case 2 -> "chvalitebne";
    case 3 -> "dobre";
    case 4 -> "dostatecne";
    case 5 -> "nedostatecne";
    default -> throw new IllegalArgumentException("znamka");   // mimo 1–5
};
```
`IntFunction<R>` je `Function` se vstupem primitivního `int` (bez balení do `Integer`).

**Náhodná známka:** `Supplier<String> grade = () -> describe.apply(1 + (int) (Math.random() * 5));`
Výraz `Math.random() * 5` je z `[0, 5)`, po přetypování na `int` 0 až 4, po přičtení jedničky 1 až 5.

**Čas:** `DateTimeFormatter.ofPattern("HH:mm")` (HH = hodiny 00–23, mm = minuty);
`Supplier<String> time = () -> LocalTime.now().format(hhmm);` Čas se přečte až při `get()`.

| Výstup | Stabilní? |
|---|---|
| `vyborne`, `nedostatecne` | ano |
| náhodná známka | mění se |
| aktuální čas (`HH:mm`) | mění se |
| `LocalTime.of(9, 5).format(hhmm)` → `09:05` | ano (pevný test formátu) |
| `describe.apply(6)` → `IllegalArgumentException: znamka` | ano |

Testy ověřují pouze stabilní vlastnosti (náhodná známka je jednou z pěti hodnot, čas odpovídá tvaru `\d\d:\d\d`).

## 7. Rozšířená funkcionální rozhraní

| Rozhraní | Tvar | Metoda | Příklad |
|---|---|---|---|
| `UnaryOperator<T>` | `T → T` (je to `Function<T,T>`) | `apply` | `s -> s.strip()` |
| `IntUnaryOperator` | `int → int` | `applyAsInt` | `n -> n * n`, `applyAsInt(4)` = `16` |
| `ToIntFunction<T>` | `T → int` | `applyAsInt` | `s -> s.length()`, `applyAsInt("")` = `0` |
| `IntFunction<R>` | `int → R` | `apply` | známka → text |
| `BiFunction<T,U,R>` | `(T, U) → R` | `apply` | `(a, b) -> a + b`, `apply("A","B")` = `AB` |
| `BiPredicate<T,U>` | `(T, U) → boolean` | `test` | `(a, b) -> a.length() == b.length()` |

**Proč primitivní varianty?** Vyhýbají se zbytečnému balení (`int` ↔ `Integer`), což je rychlejší a úspornější.
Ukázka `ukazkaRozsirena` → `Java, 4, 16, 0, AB, dobre, true, false`.

## 8. Vlastní funkcionální rozhraní – úloha 3.5 (`pozdrav()`, klíč `3.5`)

```java
@FunctionalInterface
public interface Greeting { void repeat(String text, int count); }

Greeting greeting = (text, count) -> {
    for (int i = 0; i < count; i++) System.out.println(text);
};
greeting.repeat("Ahoj", 3);   // 3 × Ahoj
greeting.repeat("Ahoj", 0);   // nic (cyklus se neprovede)
```

## 9. Kalkulačka a dělení nulou (`ukazkaDeleni`)

```java
Calculator divide = (a, b) -> a / b;
divide.compute(7, 2);    // 3   (celočíselné dělení zahodí zbytek)
divide.compute(-7, 2);   // -3  (zkracuje se k nule)
divide.compute(7, 0);    // ArithmeticException: / by zero
```
**Důsledek:** celočíselné dělení nulou vyvolá výjimku. Prezentace radí **neřešit**: vrácení `0` při chybě by
**zamaskovalo neplatný vstup** (volající by nepoznal chybu od skutečné nuly). U `double` by dělení nulou výjimku nevyvolalo
(výsledek `Infinity`), ale `Calculator` pracuje s `int`.

## 10. Úloha 3.6 – Zpracování jmen (`jmena()`, klíč `3.6`)

V **jednom cyklu** spolupracují všechna tři rozhraní:
```java
Predicate<String> startsA = s -> s.startsWith("A");              // výběr
Function<String, String> upper = s -> s.toUpperCase(Locale.ROOT); // převod
Consumer<String> print = s -> System.out.println(s);              // výpis
for (String name : names) {
    if (startsA.test(name)) {
        print.accept(upper.apply(name));
    }
}
```
Vstup `["Eva", "", "Adam", "Alena"]` → `ADAM`, `ALENA`; prázdný seznam → žádný výpis.

## 11. Jak zavolat odpovídající metodu (tahák)

| Rozhraní | Volání |
|---|---|
| `Consumer<T>` | `c.accept(x)` |
| `Predicate<T>` | `p.test(x)` |
| `Function<T,R>` | `f.apply(x)` |
| `Supplier<T>` | `s.get()` |
| `BiFunction<T,U,R>` | `f.apply(x, y)` |
| `BiPredicate<T,U>` | `p.test(x, y)` |
| `UnaryOperator<T>` | `u.apply(x)` |
| `IntUnaryOperator`, `ToIntFunction<T>` | `.applyAsInt(x)` |
| `IntFunction<R>` | `f.apply(n)` |
| `Runnable` | `r.run()` |
| `Comparator<T>` | `c.compare(a, b)` |

## 12. Nejčastější chyby

* Zaměňování `andThen` a `compose` (výsledek se liší).
* Chybné hranice (`>` × `>=`) u intervalů; netestování hodnoty přímo na hranici.
* Volání špatné metody (`f.test(x)` na `Function`).
* Očekávání, že `Supplier` vrací stále tutéž hodnotu (při každém `get()` se tělo provede znovu).
* `Math.random() * 5` bez přičtení jedničky → známka 0.
* Test konkrétní náhodné hodnoty nebo času – testuj jen vlastnosti.
* Použití `Predicate.isEqual("Java")` s očekáváním, že ignoruje velikost písmen.

## 13. Co si zapamatovat

* Funkcionální rozhraní = **jedna abstraktní metoda**; `default`/`static`/`private` se nepočítají.
* Čtyři základní tvary: **Consumer** (T→void), **Predicate** (T→boolean), **Function** (T→R), **Supplier** (()→T).
* `andThen` = zleva doprava, `compose` = zprava doleva.
* `Predicate` skládej přes `and`/`or`/`negate`/`not`; hlídej hranice intervalů.
* `Supplier` vyrábí hodnotu **až při `get()`**.
