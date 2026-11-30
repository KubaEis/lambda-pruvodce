# Díl 4 – Reference na metody a konstruktory

> Kód: [`Lekce04`](../src/main/java/lambdy/dil04/Lekce04.java), [`Student`](../src/main/java/lambdy/dil04/Student.java)
> Testy: [`Lekce04Test`](../src/test/java/lambdy/dil04/Lekce04Test.java)
> Spuštění: `java -cp target/classes lambdy.dil04.Lekce04 <klíč>`

## 1. Proč reference existují

Když lambda **jen zavolá už existující metodu** a předá jí vstupy beze změny, je zbytečné psát parametry:

```java
Consumer<String> a = s -> System.out.println(s);   // lambda
Consumer<String> b = System.out::println;          // reference – totéž
```
Reference je **kratší a vyjadřuje záměr** („použij tuhle metodu“). Operátor `::` odděluje to, **na čem**
se metoda volá (vlevo), od **názvu metody** (vpravo). Metoda se **nezavolá při zápisu reference**, ale
až když zavoláš metodu funkcionálního rozhraní (`accept`, `apply`, `get`…).

**Funkcionální typ určuje, jak se vstupy předají.** Stejně jako u lambdy ho určuje deklarace proměnné.

## 2. Čtyři tvary

| Tvar | Reference | Odpovídající lambda | Co je vlevo od `::` |
|---|---|---|---|
| Statická metoda | `Integer::parseInt` | `s -> Integer.parseInt(s)` | **třída** |
| Metoda daného objektu | `System.out::println` | `s -> System.out.println(s)` | **objekt** (už existuje) |
| Metoda objektu ze vstupu | `String::length` | `s -> s.length()` | **typ vstupu**; objektem je samotný vstup |
| Konstruktor | `ArrayList::new` | `() -> new ArrayList<>()` | **třída**, za `::` je `new` |

Ukázka `ukazkaCtyriTvary` vypíše lambdu i referenci vedle sebe (`42 42 Ahoj Ahoj 4 4 [] []`).

### 2.1 Reference na statickou metodu
```java
Function<String, Integer> parse = Integer::parseInt;
parse.apply("42");   // 42
```
Typ: `Function<String, Integer>`. Při `apply("42")` dostane `Integer.parseInt` text `"42"` a vrátí `42`.

### 2.2 Reference na metodu konkrétního objektu
```java
Consumer<String> print = System.out::println;
print.accept("Java");   // Java
```
Typ: `Consumer<String>`. Objekt `System.out` je **daný předem**; vstup se stane **argumentem** metody `println`.
Další příklad s vlastním řetězcem: `Predicate<String> same = "JAVA"::equalsIgnoreCase;` = `s -> "JAVA".equalsIgnoreCase(s)`.

### 2.3 Reference na metodu objektu dodaného jako vstup
```java
String text = "Java";
Supplier<Integer> lengthOfText = text::length;            // objekt text je daný předem; žádný vstup
Function<String, Integer> lengthOfInput = String::length; // objekt přijde jako vstup
lengthOfText.get();        // zavolá text.length()   → 4
lengthOfInput.apply("");   // zavolá "".length()      → 0
```
Klíč: `ukazkaOdkudObjekt`. Rozdíl: `text::length` (před `::` **proměnná**) × `String::length` (před `::` **typ**).

### 2.4 Reference na konstruktor
```java
Supplier<List<String>> newList = ArrayList::new;       // () -> new ArrayList<>()
Function<String, Student> newStudent = Student::new;   // name -> new Student(name)
```
Konstruktor se zavolá **až při `get()` / `apply()`** a **pokaždé znovu**. Ukázka `ukazkaKdySeVolaKonstruktor`
(pomocná třída `Hlasic` vypisuje při konstrukci):
```
Reference vytvořena, konstruktor se zatím nevolal.
  konstruktor Hlasic(A) byl zavolán
  konstruktor Hlasic(B) byl zavolán
true
```
Překladač vybere **konstruktor podle funkcionálního typu**: `Supplier` → konstruktor bez parametrů,
`Function<String,…>` → konstruktor s jedním `String`.

## 3. Kdy reference stačí a kdy ne

```java
Function<String, Integer> length = String::length;       // jen zavolání length() → reference
Predicate<String> longText = s -> s.length() > 5;        // podmínka > 5 → musí být lambda
```
Pokud lambda něco **navíc** (porovnání, výpočet, úprava vstupu), reference nestačí. Ukázka: `ukazkaKdyPouzitReferenci`.

## 4. Úlohy

### 4.1 Přepis lambdy na referenci (`reference()`, klíč `4.1`)

| Původní lambda | Reference | Typ |
|---|---|---|
| `s -> System.out.println(s)` | `System.out::println` | `Consumer<String>` |
| `s -> s.length()` | `String::length` | `Function<String, Integer>` |
| `s -> "JAVA".equalsIgnoreCase(s)` | `"JAVA"::equalsIgnoreCase` | `Predicate<String>` |

Volání `print.accept("Java")`, `length.apply("")`, `same.test("java")` → `Java`, `0`, `true`.
(O rozporu mezi prezentací a README výchozího ZIPu u třetí lambdy viz [audit](audit-zdroju.md); `BiPredicate` je
v samostatné ukázce níže.)

### 4.3 Vytvoření objektů pomocí `::new` (`tovarny()`, klíč `4.3`)
```java
Function<String, Student> studentFactory = Student::new;
studentFactory.apply("Jana").getName();       // Jana

Supplier<List<String>> listFactory = ArrayList::new;
List<String> first = listFactory.get();
List<String> second = listFactory.get();
first.add("A");
// first = [A], second = []
```
Výstup: `Jana`, `[A]`, `[]`. **Druhý seznam je prázdný**, protože druhé `get()` vytvořilo **samostatný objekt**.

### 4.2 Třídění podle délky (`trideni()`, klíč `4.2`)
```java
Comparator<String> byLength = Comparator.comparingInt(String::length);
words.sort(byLength);   // [kocka, pes, a] → [a, pes, kocka]
```
`Comparator.comparingInt` dostane **klíč** (funkci slovo → `int`), **nikoli hotový Comparator**; `String::length` je ten klíč.
`words.sort(...)` řadí **přímo v seznamu**, proto musí být **měnitelný** (`new ArrayList<>(List.of(...))`;
`List.of` je neměnný a `sort` by selhal).

## 5. Reference se dvěma vstupy (`ukazkaBiPredicate`)

```java
BiPredicate<String, String> same = String::equalsIgnoreCase;   // (a, b) -> a.equalsIgnoreCase(b)
same.test("java", "JAVA");   // true
```
`BiPredicate` přijímá **dvě** hodnoty a vrací `boolean`. **První** řetězec je objekt, na kterém se volá
`equalsIgnoreCase`, **druhý** je argument metody. Porovnej s `"JAVA"::equalsIgnoreCase` (`Predicate`, jeden vstup,
první řetězec pevný).

## 6. Nejčastější chyby

* Psaní závorek: `System.out::println()` – správně je `System.out::println` (bez závorek).
* Použití reference, když lambda dělá něco navíc.
* Záměna `text::length` a `String::length`.
* Očekávání, že se konstruktor zavolá při zápisu `Student::new` (volá se až při `apply`).
* Třídění neměnného seznamu (`List.of`) – `UnsupportedOperationException`.
* Předání hotového `Comparator` do `comparingInt` (čeká klíč, ne komparátor).
* Nejednoznačnost u přetížených metod – pak je lepší lambda s explicitními typy.

## 7. Co si zapamatovat

* Reference `::` = zkrácená lambda, která jen **zavolá existující metodu/konstruktor**.
* Čtyři tvary: statická (`Třída::metoda`), daný objekt (`objekt::metoda`), objekt ze vstupu (`Typ::metoda`), konstruktor (`Třída::new`).
* Tělo se provede až při volání metody rozhraní.
* `Typ::metoda` s `BiPredicate`/`BiFunction`: první vstup je objekt, další jsou argumenty.
