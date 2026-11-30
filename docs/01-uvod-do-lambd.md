# Díl 1 – Úvod do lambda výrazů

> Kód: [`src/main/java/lambdy/dil01/`](../src/main/java/lambdy/dil01/) · testy: [`Lekce01Test`](../src/test/java/lambdy/dil01/Lekce01Test.java)
> Spuštění: `java -cp target/classes lambdy.dil01.Lekce01 <klíč>` (bez klíče se vypíše nabídka)

## 1. Co se v tomto dílu naučíš

Chování (akci nebo pravidlo) můžeš zapsat jako **hodnotu**, uložit do proměnné a předat do metody.
Lambda výraz je k tomu nejkratší zápis. Naučíš se číst lambdu (parametry, šipka, tělo), vědět, ke kterému
rozhraní patří, a rozlišit **vytvoření** lambdy od jejího **spuštění**.

## 2. Předání chování jako hodnoty

Někdy metodě potřebuješ říct *co má udělat*: co vypsat, jak porovnat dvě hodnoty, jak zpracovat prvek.
Rozhraní určí **podobu** chování (kolik má vstupů a co vrací). Implementace určí, **co se provede**.

```java
static void proved(Runnable akce, int kolikrat) {
    for (int i = 0; i < kolikrat; i++) akce.run();
}
proved(() -> System.out.println("Ahoj z lambdy"), 2);
```

Ukázka: `Lekce01.ukazkaChovaniJakoHodnota` (klíč `ukazkaChovaniJakoHodnota`).

Výstup:
```
Ahoj z lambdy
Ahoj z lambdy
Jiné chování, stejná metoda
[a, kocka, pes]
[a, pes, kocka]
```

**Kdy se hodí:** všude, kde se liší jen jedna část algoritmu (řazení, filtrování, reakce na událost).

## 3. Anonymní třída a lambda

Před lambdami se chování předávalo anonymní třídou:

```java
Runnable task = new Runnable() {
    @Override
    public void run() { System.out.println("Ahoj"); }
};
Runnable task2 = () -> System.out.println("Ahoj");   // totéž, kratší
```

Obě verze vypíšou `Ahoj`, když zavoláš `run()`. Klíč: `ukazkaRunnable`.

### Rozdíl anonymní třída × lambda

| Vlastnost | Anonymní třída | Lambda |
|---|---|---|
| Co implementuje | rozhraní **nebo** rozšiřuje třídu | jen **funkcionální rozhraní** |
| Vlastní pole a metody | ano (např. počítadlo) | ne |
| Význam `this` | instance **té anonymní třídy** | `this` z **okolního kódu** |
| Zápis | dlouhý | krátký |

Ukázka `ukazkaThis` ukazuje obojí:

```
this v anonymní třídě: instance anonymní třídy
Okoli.this z anonymní třídy: vnější objekt Okoli
this v lambdě: vnější objekt Okoli
Spuštění č. 1
Spuštění č. 2
```

Lambda tedy **nevytváří nový „svět“ s vlastním `this`**. Pokud potřebuješ vlastní stav nebo rozšíření
třídy, zůstaň u anonymní (nebo pojmenované) třídy.

## 4. Syntaxe lambdy

```
(parametry) -> tělo
```

| Tvar | Příklad | Poznámka |
|---|---|---|
| bez parametrů | `() -> System.out.println("Hotovo")` | prázdné závorky jsou povinné |
| jeden parametr | `text -> System.out.println(text)` | závorky lze vynechat |
| jeden s typem | `(String text) -> ...` | s typem jsou závorky povinné |
| dva parametry | `(a, b) -> a + b` | závorky povinné |
| blokové tělo | `(a, b) -> { return a + b; }` | složené závorky a `return` |

Ukázka: `ukazkaSyntaxe`. Výstup: `Hotovo`, `Java`, `Java`, `7`, `7`.

### Výrazové a blokové tělo

* **Výrazové tělo** – jediný výraz, bez `return` a bez středníku uvnitř; hodnota výrazu je výsledek.
* **Blokové tělo** – `{ ... }`. Má-li rozhraní výsledek, blok musí **na každé cestě** skončit `return`.

```java
Calculator add = (a, b) -> a + b;
Calculator max = (a, b) -> {
    if (a > b) { return a; }
    return b;
};
```

Ukázka: `ukazkaTeloLambdy` → `5, 7, 7, 4`.

## 5. Cílový typ a funkcionální rozhraní

Lambda sama o sobě **nemá typ**. Význam jí dává **cílový typ** – rozhraní, ke kterému ji přiřadíš.
Stejný text může znamenat dvě různé věci:

```java
Calculator   secti = (a, b) -> a + b;   // a, b jsou int  -> sčítání, compute(2, 3) = 5
Concatenator spoj  = (a, b) -> a + b;   // a, b jsou String -> spojení, concat("2", "3") = "23"
```

Ukázka: `ukazkaCilovyTyp` → `5`, `23`.

**Funkcionální rozhraní** = rozhraní s právě jednou abstraktní metodou. Anotace `@FunctionalInterface`
není povinná, ale překladač pak **hlídá**, že rozhraní funkcionální zůstane. Podrobně v [díle 3](03-funkcionalni-rozhrani.md).

```java
@FunctionalInterface
public interface Printer { void print(String text); }
```

V tomto dílu jsou ručně napsaná rozhraní (každé v samostatném souboru):

| Rozhraní | Metoda | Vstup → výsledek |
|---|---|---|
| `Printer` | `void print(String text)` | `String` → nic |
| `Calculator` | `int compute(int a, int b)` | `int, int` → `int` |
| `Concatenator` | `String concat(String a, String b)` | `String, String` → `String` |
| `MessageFormatter` | `String format(String name)` | `String` → `String` |

Lambdu, která se nedá přiřadit funkcionálnímu rozhraní, překladač odmítne:

```java
Object o = (a, b) -> a + b;      // chyba: Object is not a functional interface
var f   = (a, b) -> a + b;       // chyba: cannot infer type for local variable f
```

## 6. Vytvoření a spuštění jsou dva kroky

```java
Runnable r = () -> System.out.println("B");   // jen VYTVOŘENÍ – nic se nevypíše
System.out.println("A");
r.run();                                      // spuštění
r.run();                                      // spuštění znovu
```
Výstup: `A`, `B`, `B`. Tělo lambdy se provede **při každém zavolání** metody rozhraní (`run`, `compute`, `print`…).
Klíč: `ukazkaVytvoreniASpusteni`.

## 7. Úlohy

### 1.1 Runnable a Printer – `runnablePrinter()` (klíč `1.1`)
```java
Runnable r = () -> System.out.println("Welcome");
Printer p = text -> System.out.println(text);
r.run(); p.print("Java"); p.print("");
```
Výstup: `Welcome`, `Java`, prázdný řádek. Hranice: prázdný text.

### 1.2 Vlastní Concatenator – `spojeni()` (klíč `1.2`)
```java
Concatenator c = (a, b) -> a + b;
c.concat("A", "B");   // AB
c.concat("", "B");    // B
```
Rozhraní je v samostatném souboru `Concatenator.java`.

### 1.3 Tři operace kalkulačky – `kalkulacka()` (klíč `1.3`)

| Volání | součet | součin | rozdíl |
|---|---|---|---|
| `(10, 4)` | 14 | 40 | 6 |
| `(-2, 0)` | -2 | 0 | -2 |

### 1.4 Porovnání délek – `porovnaniDelek()` (klíč `1.4`)
```java
Comparator<String> podleDelky = (a, b) -> Integer.compare(a.length(), b.length());
podleDelky.compare("pes", "kocka");   // záporné (-1)
podleDelky.compare("", "a");          // záporné (-1)
podleDelky.compare("pes", "les");     // 0
```
Používá se **standardní** `java.util.Comparator<String>` (jeho `compare` vrací `int`). Vlastní `Comparator`
s návratovým typem `String` z výchozího ZIPu byl odstraněn – viz [audit](audit-zdroju.md).

### 1.5 MessageFormatter – `formatovani()` (klíč `1.5`)

| Vstup | `Hello, …` | `WELCOME, …` | `User: …` |
|---|---|---|---|
| `Tom` | `Hello, Tom` | `WELCOME, TOM` | `User: Tom` |
| `""` | `Hello, ` | `WELCOME, ` | `User: ` |

`toUpperCase(Locale.ROOT)` zajistí stejný výsledek na každém počítači (bez vlivu jazykového nastavení).

## 8. Comparator: `Integer.compare` místo odčítání

`Comparator<T>.compare(a, b)` vrací `int`. Rozhoduje **znaménko**: záporné = `a` před `b`, nula = shodné,
kladné = `a` za `b`. Neodčítej `a - b`: u velkých čísel `int` **přeteče** a znaménko je špatně.

```java
int velke = Integer.MAX_VALUE, male = -1;
velke - male                    // -2147483648  (přetečení! výsledek je záporný)
Integer.compare(velke, male)    // 1            (správně)
```
Klíč: `ukazkaComparator`. `Integer.compare` v praxi vrací `-1`, `0`, `1`, ale spoléhej jen na **znaménko**.

## 9. Doplňkově: `var` a `_` v parametrech

```java
Calculator add = (var a, var b) -> a + b;            // Java 11+: var u VŠECH parametrů
Printer signal = _ -> System.out.println("Hotovo");  // Java 22+: nepoužitý parametr
```
Pro začátek používej běžný zápis. `var f = (a, b) -> a + b;` **nelze** (chybí cílový typ).
Poznámka: `_` vyžaduje JDK 22 a novější; projekt cílí na JDK 25.

## 10. Nejčastější chyby

* Zapomenutý `return` v blokovém těle, nebo `return` jen na některé cestě.
* Očekávání, že se tělo lambdy provede už při jejím vytvoření.
* Odčítání v `Comparator` místo `Integer.compare`.
* Zaměňování `this` v lambdě a v anonymní třídě.
* Smíchání `var` a explicitního typu u parametrů jedné lambdy (`(var a, int b)` nejde).
* Vlastní rozhraní pojmenované jako standardní (`Comparator`) – zastíní import a způsobí chaos.

## 11. Co si zapamatovat

* Lambda = **parametry → tělo**, její typ určuje **cílový typ** (funkcionální rozhraní).
* Tělo se provede až **při zavolání** metody rozhraní.
* Výrazové tělo nemá `return`, blokové ho potřebuje na každé cestě.
* Lambda nemá vlastní `this`; anonymní třída ano a může mít vlastní stav.
* U `Comparator` používej `Integer.compare`, ne odčítání.
