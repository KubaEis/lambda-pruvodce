# Díl 2 – Funkcionální styl v Javě

> Kód: [`Lekce02`](../src/main/java/lambdy/dil02/Lekce02.java) · testy: [`Lekce02Test`](../src/test/java/lambdy/dil02/Lekce02Test.java)
> Spuštění: `java -cp target/classes lambdy.dil02.Lekce02 <klíč>`

## 1. Co se v tomto dílu naučíš

Stejný úkol zapíšeš cyklem i streamem, rozlišíš **čistý výpočet** od **vedlejšího účinku**, vysvětlíš
`filter`, `map` a ukončení výpočtu a ověříš prázdný vstup a hranice podmínek.

## 2. Imperativní, deklarativní a funkcionální styl

| Styl | Důraz | Příklad |
|---|---|---|
| **Imperativní** | **jak** – krok za krokem, měnící se stav | cyklus s počítadlem |
| **Deklarativní** | **co** – požadovaný výsledek | `IntStream.rangeClosed(1, 5).sum()` |
| **Funkcionální** | skládání transformací, čisté funkce, minimum měnitelného sdíleného stavu | `filter` → `map` → `sum` |

Java je kombinuje: můžeš míchat OOP, cykly i streamy. Pravidlo výběru: **použij zápis, u kterého je záměr
výpočtu snadno čitelný**. Cyklus se hodí pro složité řízení průchodu nebo práci se stavem, stream pro skládání
výběru a transformací.

```java
int sum = 0;
for (int i = 1; i <= 5; i++) { sum += i; }   // řídíme průchod, průběžnou hodnotu i okamžik výpisu
System.out.println(sum);                     // 15
```
Klíč: `ukazkaImperativni` → `15`, `15`.

## 3. Čisté funkce a vedlejší účinky

Výpočet je **čistý**, když platí **obě**:
1. pro stejný vstup vždy stejný výsledek,
2. nemění žádný pozorovatelný stav mimo sebe.

```java
static int ctverec(int x) { return x * x; }       // čistá
static int dalsiCislo() { pocitadlo++; return pocitadlo; }   // NEčistá: skrytý stav
```
Čistotu narušuje **výpis**, **změna cizí kolekce** i **čtení aktuálního času**.
Klíč: `ukazkaCistyVypocet` → `25, 25, 1, 2`.

**Lambda může mít vedlejší účinky** (`ukazkaVedlejsiUcinek`):
```java
List<String> names = new ArrayList<>();
Consumer<String> save = name -> names.add(name);   // mění kolekci vytvořenou v okolí
save.accept("Eva");
System.out.println(names);                         // [Eva]
```
Taková lambda už není čistá funkce.

### Modifikace kolekcí

`ukazkaModifikaceKolekci`:
* `removeIf` **změní původní** seznam (původní obsah je ztracen) → `[2, 4, 6]`,
* `stream().filter(...).toList()` vytvoří **nový** seznam a zdroj ponechá → `[1, 2, 3, 4, 5, 6]` a `[2, 4, 6]`.

## 4. Stream API

Stream je **posloupnost prvků** zpracovávaná pipeline. Má tři části:

```
ZDROJ  →  mezilehlé operace (vrací Stream)  →  TERMINÁLNÍ operace (spustí výpočet)
```

```java
int result = IntStream.rangeClosed(1, 5)   // zdroj: 1..5
        .filter(n -> n % 2 == 0)           // ponechá 2, 4
        .map(n -> n * n)                   // 4, 16
        .sum();                            // terminální: 20
```
Klíč: `ukazkaZdrojTransformaceVysledek` → `20`.

| Operace | Druh | Význam |
|---|---|---|
| `filter(Predicate)` | mezilehlá | ponechá prvky splňující podmínku |
| `map(Function)` | mezilehlá | převede každý prvek |
| `distinct()` | mezilehlá | odstraní duplicity (podle `equals`) |
| `forEach(Consumer)` | terminální | provede akci pro každý prvek (vedlejší účinek) |
| `sum()` | terminální | součet (u `IntStream`) |
| `toList()` | terminální | neměnný seznam výsledků |
| `count()` | terminální | počet prvků |
| `IntStream.rangeClosed(a, b)` | zdroj | čísla `a` až `b` **včetně** obou mezí (`range` horní mez vynechává) |

Součet 1–100 cyklem i streamem (`ukazkaSoucet`): `5050` a `5050`.

### Výpis vybraných slov (`ukazkaSlova`)
```java
List<String> words = List.of("Ahoj", "svete", "", "Afrika", "Java");
```
`List.of` vytvoří **neměnný** seznam, který **nepovoluje `null`**. Slova na velké A: `Ahoj`, `Afrika`
(výstup cyklu a pak streamu: `Ahoj, Afrika, Ahoj, Afrika`).

## 5. Líné vyhodnocení a jednorázové použití streamu

* **Líné:** mezilehlé operace (`filter`, `map`…) se neprovedou, dokud nepřijde terminální operace.
* **Jednorázový:** po terminální operaci je stream spotřebovaný. Druhé použití vyvolá
  `IllegalStateException`. Pro nový průchod vytvoř **nový stream** ze stejného zdroje.

`ukazkaLinost` (s pomocnou operací `peek`, která prvky při zpracování vypíše):
```
Stream je vytvořen, zatím se žádný prvek nezpracoval.
  zpracovávám: 'Ahoj'
  ... (dalších 4 prvky)
Počet: 2
Chyba: stream has already been operated upon or closed
```
Poznámka: `peek` je ladicí nástroj; pro běžnou logiku ho nepoužívej. U některých streamů s předem
známou velikostí může `count()` pipeline vynechat – proto je v ukázce `filter`.

## 6. Odstranění duplicit

```java
List<Integer> unique = new ArrayList<>();
for (int n : numbers) if (!unique.contains(n)) unique.add(n);       // cyklus
List<Integer> uniqueStream = numbers.stream().distinct().toList();  // stream
```
Vstup `[1, 2, 2, 3, 1]` → obojí `[1, 2, 3]` (`ukazkaDuplicity`).

`Stream.toList()` vrací **neměnný** seznam: `uniqueStream.add(4)` selže za běhu
(`UnsupportedOperationException`). Chceš-li měnitelný seznam: `new ArrayList<>(uniqueStream)`.

## 7. Sekvenční a paralelní stream

* Výchozí stream je **sekvenční** (jedno vlákno, předvídatelné pořadí).
* `.parallel()` rozdělí práci mezi vlákna.
* **Paralelní nemusí být rychlejší:** u malých dat převáží režie rozdělení, spojení a koordinace vláken;
  zrychlení záleží na datech, operacích i počtu jader. **Výkon měř.**
* Pro součty používej `sum()` nebo `reduce` – ty umějí dílčí výsledky bezpečně spojit.

**Proč je nebezpečné měnit sdílený stav:** více vláken zapisuje do téže proměnné/kolekce současně,
čímž se ztrácejí přičtení nebo vznikají výjimky. Navíc se **nemá měnit zdroj**, který se právě prochází.
`ukazkaParalelni`:
* `sum()` / `parallel().sum()` / `parallel().reduce(...)` → `500500` třikrát (deterministické),
* sdílené pole `pocitadlo[0]++` v paralelním `forEach` → výsledek **nedeterministický** (očekává se 100000,
  na vícejádrovém stroji bývá menší; na jednom jádře může vyjít i přesně 100000),
* přidávání do zdroje během `stream().forEach` → `ConcurrentModificationException`.

Tyto dvě poslední ukázky jsou záměrně *chybné vzory*, testy je proto neověřují.

## 8. Úloha 2.1 – Délky vybraných slov (`delkySlov()`, klíč `2.1`)

Zadání: vyber slova na A, odstraň duplicity, převeď na délky, ošetři prázdný seznam.

```java
List<Integer> lengths = input.stream()
        .filter(s -> s.startsWith("A"))   // Predicate<String>
        .distinct()                       // odstraní duplicitní slova
        .map(s -> s.length())             // Function<String, Integer>
        .toList();                        // terminální operace
```

| Vstup | Výstup |
|---|---|
| `["Ahoj", "", "Afrika", "Java", "Ahoj"]` | `[4, 6]` |
| `[]` | `[]` |

Postup pro vstup: `Ahoj, Afrika, Ahoj` (po `filter`) → `Ahoj, Afrika` (po `distinct`) → `4, 6` (po `map`).
Prázdný seznam není potřeba zvlášť ošetřovat – stream nemá co zpracovat a výsledek je prázdný seznam.

### Tři zápisy téže úlohy (`ukazkaTriZpusoby`)

| Zápis | Metoda | Poznámka |
|---|---|---|
| klasický `for` s indexem | `delkySlovFor` | index, `get(i)`, pomocný seznam na unikáty |
| `for-each` | `delkySlovForEach` | bez indexu, čitelnější |
| stream | `delkySlovStream` | popisuje záměr, žádný pomocný měnitelný stav |

Všechny tři dají `[4, 6]` a pro prázdný vstup `[]` (ověřují to testy).

## 9. Nejčastější chyby

* Použití streamu podruhé (`IllegalStateException`).
* Očekávání, že `filter`/`map` „něco udělají“ bez terminální operace.
* Přidávání do výsledku `toList()` (neměnný seznam).
* Měnění sdíleného stavu z paralelního streamu.
* `range(1, 100)` místo `rangeClosed(1, 100)` (chybí horní mez).
* `startsWith("a")` vs. `"A"` – velikost písmen se rozlišuje.

## 10. Co si zapamatovat

* Čistá funkce: stejný vstup → stejný výsledek, žádný vedlejší účinek.
* Stream = zdroj → mezilehlé operace → **jedna** terminální operace; je líný a jednorázový.
* `toList()` je neměnný; `distinct()` odstraňuje duplicity přes `equals`.
* Paralelní ≠ automaticky rychlejší; sdílený měnitelný stav je zdroj chyb.
