# Díl 5 – Zachycování proměnných v lambdách

> Kód: [`Lekce05`](../src/main/java/lambdy/dil05/Lekce05.java), [`Student`](../src/main/java/lambdy/dil05/Student.java)
> Testy: [`Lekce05Test`](../src/test/java/lambdy/dil05/Lekce05Test.java)
> Spuštění: `java -cp target/classes lambdy.dil05.Lekce05 <klíč>`

## 1. Co znamená zachycení

Lambda může použít **lokální proměnnou z okolní metody**. Říkáme, že ji **zachytí**: lambda si zapamatuje její **hodnotu**.

```java
int limit = 10;
Runnable r = () -> System.out.println(limit);   // zachytí hodnotu 10
r.run();                                        // 10
```
Klíč: `ukazkaLimit`. `Runnable` je úkol bez vstupu a bez výsledku; `run()` spustí tělo.

## 2. Pravidlo `final` / `effectively final`

Zachycená lokální proměnná musí být:
* **`final`** (výslovně), nebo
* **effectively final** – po inicializaci se do ní **nikdy znovu nepřiřadí** (klíčové slovo `final` není nutné).

Počítá se **každé** další přiřazení: `limit = 11;`, `limit += 1;`, `limit++`. Pravidlo platí **před** zápisem
lambdy **i po něm**:

```java
int limit = 10;
Runnable r = () -> System.out.println(limit);
limit++;    // chyba javac: local variables referenced from a lambda expression
            //              must be final or effectively final
```

**Proč** (zdůvodnění): lambda dostane **kopii hodnoty**, a lambda může běžet později, třeba v jiném vlákně,
kdy už metoda skončila. Kdyby šlo proměnnou měnit, lambda by viděla starou kopii a metoda novou – dvě
různé „pravdy“ téže proměnné. Jazyk to proto zakazuje a vynucuje jednoznačnost.
(Vysvětlení motivace je obecný výklad; samotné pravidlo vychází z prezentace a bylo ověřeno překladačem.)

Proto je problém i `sum++` / `sum += n` v lambdě – jsou to přiřazení do zachycené proměnné:
```java
int sum = 0;
numbers.forEach(n -> sum += n);   // chyba překladu
```

## 3. Změna reference × změna obsahu

Pravidlo se týká **proměnné** (reference), ne **obsahu objektu**, na který ukazuje.

```java
List<String> names = new ArrayList<>();
names.add("Eva");
Runnable read = () -> System.out.println(names);
names.add("Adam");   // mění OBSAH seznamu – reference names zůstává stejná → povoleno
read.run();          // [Eva, Adam]
```
Klíč: `ukazkaSeznam`. Lambda drží **stejný seznam**, proto uvidí i prvky přidané později.

```java
names = new ArrayList<>();   // chyba překladu: přiřazení NOVÉ REFERENCE do zachycené proměnné
```
Chceš-li seznam „vyměnit“, nahraď **obsah**: `names.clear(); names.addAll(...)` (`ukazkaNovaKolekce` → `[X, Y]`).

| Operace | Zachycená proměnná `names` | Projde? |
|---|---|---|
| `names.add("Adam")` | beze změny (mění se objekt) | ano |
| `names.clear()` | beze změny | ano |
| `names = new ArrayList<>()` | **přiřazení** | ne |
| `names = null` | **přiřazení** | ne |

## 4. Příklady A, B, C (úloha 5.1)

Prezentace:
```java
// A
int x = 1;
Runnable a = () -> System.out.println(x);
// B
int changing = 1;
changing++;
Runnable b = () -> System.out.println(changing);
changing++;
// C
List<String> list = new ArrayList<>();
Runnable c = () -> System.out.println(list);
list.add("A");
```

| Příklad | Přeloží se? | Důvod |
|---|---|---|
| **A** | ano | `x` dostane hodnotu **jednou** → effectively final |
| **B** | **ne** | `changing` se přiřazuje víckrát (`++` před lambdou i po ní) → není effectively final |
| **C** | ano | mění se **obsah** seznamu, proměnná `list` zůstává přiřazena jednou |

(Ověřeno překladačem; chybný příklad B je v projektu jen v komentáři, aby se kód překládal.)

### Oprava B pomocí `snapshot`
```java
int changing = 1;
changing++;                       // 2
int snapshot = changing;          // nová proměnná, přiřazená jednou → effectively final
Runnable r = () -> System.out.println(snapshot);
changing++;                       // 3 – lambda ji nepoužívá, nevadí
r.run();                          // 2
```
Lambda vypíše **2**, přestože `changing` má při výpisu hodnotu **3**: `snapshot` dostal hodnotu 2 jednou
a lambda zachytila právě ji. Klíč: `5.1`. Výstup: `1` (A), `[A]` (C), tři řádky verdiktu, `2` (opravené B).

## 5. Úloha 5.2 – Součet cyklem (`soucet()`, klíč `5.2`)

```java
int sum = 0;
for (int number : numbers) {
    sum += number;       // měníme sum v metodě, ne v lambdě → smíme
}
System.out.println(sum);
```
* `[1, 2, 3]` → `6`; `[]` → `0` (tělo cyklu se ani jednou neprovede, `sum` zůstane nula).
* Zápis `Runnable r = () -> sum++;` by měnil zachycenou proměnnou → chyba překladu.
* README výchozího ZIPu požaduje i druhou verzi `numbers.stream().mapToInt(n -> n).sum()` – obě jsou v kódu
  (`soucetCyklem`, `soucetStreamem`) a dají totéž. Výstup: `6, 6, 0, 0`.

**Doplněk (ne z prezentací, ale běžný idiom):** potřebuješ-li z lambdy opravdu „měnit číslo“, lze změnit **obsah pole**
(`int[] drzak = {0}; ... drzak[0] += n`). Reference `drzak` se nemění, mění se jen prvek (`ukazkaPoleJakoDrzak` → `6`).
Pro součet je ale lepší `sum()` nebo cyklus; u paralelního streamu je to navíc **nebezpečné** (viz [díl 2](02-funkcionalni-styl.md)).

## 6. Úloha 5.3 – Studenti podle jména (`propojeni()`, klíč `5.3`)

Všechna čtyři základní rozhraní a dvě reference na konstruktor v jednom toku:

```java
Predicate<String> startsWithPrefix = s -> s.startsWith(prefix);   // výběr; zachytí prefix
Function<String, Student> studentFactory = Student::new;          // jméno → Student
Supplier<List<Student>> listFactory = ArrayList::new;             // nový prázdný seznam
Consumer<Student> print = s -> System.out.println(s.getName());   // výpis jména

List<Student> selected = listFactory.get();
for (String name : names) {
    if (startsWithPrefix.test(name)) {
        Student student = studentFactory.apply(name);
        selected.add(student);
        print.accept(student);
    }
}
```

### Tok zpracování pro `["Eva", "", "Adam", "Alena"]`, prefix `"A"`

| Krok | Prvek | `Predicate.test` | Akce |
|---|---|---|---|
| 0 | – | – | `Supplier.get()` vytvoří prázdný seznam `selected` |
| 1 | `Eva` | false | přeskočeno |
| 2 | `""` | false | přeskočeno (prázdný řetězec nezačíná na `A`) |
| 3 | `Adam` | true | `Function.apply` → `Student("Adam")`; `add`; `Consumer.accept` vypíše `Adam` |
| 4 | `Alena` | true | `Student("Alena")`; `add`; vypíše `Alena` |

Výstup: `Adam`, `Alena`. Prázdný vstup → prázdný seznam, **žádný výpis**.

**Spolupráce a zachycení:** lambda `startsWithPrefix` zachytí `prefix` (parametr metody `vyberStudenty`, který se nemění).
Seznam `selected` se mění přidáváním (**obsah**), proměnná `selected` se nepřepisuje – proto může cyklus
(který není lambda) pracovat bez omezení. Celé zpracování probíhá v **sekvenčním** cyklu `for-each`.

## 7. Poznámka mimo prezentace

Lambda může **volně číst i měnit pole objektu a statická pole** (nejde o lokální proměnné). Omezení
`effectively final` se týká jen **lokálních proměnných a parametrů metody**. (Obecný fakt jazyka Java,
v prezentacích výslovně neuveden, proto je zde označen jako doplněk.)

## 8. Nejčastější chyby

* `count++` / `sum += x` uvnitř lambdy nad lokální proměnnou.
* Domněnka, že lambda „vidí“ pozdější změnu **primitivní** proměnné (vidí jen zachycenou hodnotu; proto tu změnu ani nelze provést).
* Přiřazení nové kolekce do zachycené proměnné (`list = new ArrayList<>()`).
* Zapomenutí, že i **přiřazení před lambdou** (`x++` před zápisem lambdy) porušuje pravidlo.
* Očekávání, že `snapshot` se změní spolu s původní proměnnou (je to samostatná kopie hodnoty).
* Nerozlišení „proměnná je `final`“ × „objekt je neměnný“ – seznam v `final` proměnné jde měnit dál.

## 9. Co si zapamatovat

* Lambda zachytí **hodnotu** lokální proměnné; ta musí být **final nebo effectively final**.
* Každé další přiřazení (včetně `++`, `+=`) pravidlo porušuje – před lambdou i po ní.
* Měnit **obsah** objektu lze, přiřadit **novou referenci** nelze.
* Potřebuješ-li uchovat průběžnou hodnotu, ulož ji do nové proměnné (`snapshot`).
