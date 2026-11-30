# Tahák: Metody a funkcionální rozhraní v Javě

> Rychlá pomůcka k pěti lekcím o lambda výrazech a funkcionálním stylu. Obsahuje přehled důležitých metod, jejich účel a krátké příklady.
>
> **Verze materiálů:** JDK 25. Příklady používají standardní knihovnu Javy.

## Obsah

1. [Čtyři základní funkcionální rozhraní](#1-čtyři-základní-funkcionální-rozhraní)
2. [Skládání akcí, podmínek a funkcí](#2-skládání-akcí-podmínek-a-funkcí)
3. [Stream API](#3-stream-api)
4. [Reference na metody a konstruktory](#4-reference-na-metody-a-konstruktory)
5. [Porovnávání a třídění](#5-porovnávání-a-třídění)
6. [Metody pro řetězce a kolekce](#6-metody-pro-řetězce-a-kolekce)
7. [Další pomocné metody z lekcí](#7-další-pomocné-metody-z-lekcí)
8. [Vlastní rozhraní a metody z projektu](#8-vlastní-rozhraní-a-metody-z-projektu)
9. [Zachycování proměnných v lambdách](#9-zachycování-proměnných-v-lambdách)
10. [Rychlá volba správného rozhraní](#10-rychlá-volba-správného-rozhraní)
11. [Kontrolní seznam před testem](#11-kontrolní-seznam-před-testem)

---

## 1. Čtyři základní funkcionální rozhraní

Tohle je nejdůležitější část. Zapamatuj si, jaký typ vstupu a výsledku každé rozhraní má a jakou metodou se jeho chování spouští.

| Rozhraní | Vstup | Výsledek | Metoda |
|---|---|---|---|
| `Consumer<T>` | jedna hodnota typu `T` | nic (`void`) | `accept()` |
| `Predicate<T>` | jedna hodnota typu `T` | `boolean` | `test()` |
| `Function<T, R>` | jedna hodnota typu `T` | hodnota typu `R` | `apply()` |
| `Supplier<T>` | žádný | hodnota typu `T` | `get()` |

### `Consumer<T>` – provede akci

Použij ho, když chceš s hodnotou něco provést, ale nepotřebuješ vracet výsledek. Typickým příkladem je výpis.

```java
Consumer<String> vypis = text -> System.out.println(text);

vypis.accept("Ahoj");
```

- `accept(text)` předá hodnotu do lambdy a provede její tělo.
- Návratový typ je `void`.
- Často se používá pro výpis nebo jiný vedlejší účinek.

### `Predicate<T>` – ověří podmínku

Použij ho, když potřebuješ zjistit, zda hodnota splňuje určitou podmínku.

```java
Predicate<String> zacinaNaA = text -> text.startsWith("A");

System.out.println(zacinaNaA.test("Adam")); // true
System.out.println(zacinaNaA.test("Eva"));  // false
```

- `test(hodnota)` vyhodnotí podmínku.
- Vrací `true` nebo `false`.
- Často se používá pro filtrování.

### `Function<T, R>` – převede hodnotu

Použij ji, když z jedné hodnoty vytváříš jinou hodnotu.

```java
Function<String, Integer> delka = text -> text.length();

System.out.println(delka.apply("Java")); // 4
```

- `apply(hodnota)` provede transformaci.
- V tomto příkladu je vstup `String` a výsledek `Integer`.

### `Supplier<T>` – dodá hodnotu

Použij ho, když potřebuješ získat hodnotu bez předání vstupního parametru.

```java
Supplier<Double> nahodneCislo = () -> Math.random();

System.out.println(nahodneCislo.get());
```

- `get()` vyžádá hodnotu.
- Nemá žádný vstupní parametr.
- Hodnota se získá až při zavolání `get()`.

---

## 2. Skládání akcí, podmínek a funkcí

### Metody rozhraní `Consumer`

| Metoda | Co dělá |
|---|---|
| `andThen()` | Spojí dvě akce; nejprve se provede první, potom druhá. |

```java
Consumer<String> vypisText = text -> System.out.println(text);
Consumer<String> vypisDelku = text -> System.out.println(text.length());

Consumer<String> oboji = vypisText.andThen(vypisDelku);
oboji.accept("Java");
```

Výstup:

```text
Java
4
```

### Metody rozhraní `Predicate`

| Metoda | Co dělá |
|---|---|
| `and()` | Výsledkem je `true`, pouze když platí obě podmínky. |
| `or()` | Výsledkem je `true`, když platí alespoň jedna podmínka. |
| `negate()` | Obrátí výsledek podmínky. |
| `Predicate.not()` | Statická metoda, která vytvoří negaci předaného predikátu. |
| `Predicate.isEqual()` | Vytvoří predikát pro kontrolu rovnosti s danou hodnotou. |

```java
Predicate<Integer> kladne = n -> n > 0;
Predicate<Integer> sude = n -> n % 2 == 0;

Predicate<Integer> kladneASude = kladne.and(sude);
Predicate<Integer> kladneNEBOSude = kladne.or(sude);
Predicate<Integer> liche = sude.negate();
Predicate<String> jeJava = Predicate.isEqual("Java");

System.out.println(kladneASude.test(4)); // true
System.out.println(liche.test(3));       // true
System.out.println(jeJava.test("Java")); // true
```

Příklad skládání podmínek pro interval `(10, 100]`:

```java
Predicate<Integer> nad10 = n -> n > 10;
Predicate<Integer> nejvyse100 = n -> n <= 100;

Predicate<Integer> vIntervalu = nad10.and(nejvyse100);
Predicate<Integer> mimoInterval = vIntervalu.negate();

System.out.println(vIntervalu.test(10));  // false
System.out.println(vIntervalu.test(11));  // true
System.out.println(vIntervalu.test(100)); // true
System.out.println(vIntervalu.test(101)); // false
```

### Metody rozhraní `Function`

| Metoda | Co dělá |
|---|---|
| `andThen()` | Nejdříve provede aktuální funkci, potom předanou funkci. |
| `compose()` | Nejdříve provede předanou funkci, potom aktuální funkci. |
| `Function.identity()` | Vrací vstup beze změny. |

```java
Function<String, String> orez = text -> text.strip();
Function<String, String> velkaPismena = text -> text.toUpperCase();
Function<String, String> prefix = text -> "Výsledek: " + text;

Function<String, String> celek = orez
        .andThen(velkaPismena)
        .andThen(prefix);

System.out.println(celek.apply(" java ")); // Výsledek: JAVA
```

Rozdíl mezi `andThen()` a `compose()`:

```java
Function<String, String> orez = text -> text.strip();
Function<String, String> velkaPismena = text -> text.toUpperCase();

// Nejdříve orez, potom velkaPismena.
Function<String, String> prvni = velkaPismena.compose(orez);

// Stejné pořadí: orez, potom velkaPismena.
Function<String, String> druha = orez.andThen(velkaPismena);
```

`Function.identity()`:

```java
Function<String, String> bezZmeny = Function.identity();
System.out.println(bezZmeny.apply("Java")); // Java
```

### Další funkcionální rozhraní z prezentace

| Rozhraní | Vstup | Výsledek | Metoda |
|---|---|---|---|
| `UnaryOperator<T>` | `T` | `T` | `apply()` |
| `IntUnaryOperator` | `int` | `int` | `applyAsInt()` |
| `ToIntFunction<T>` | `T` | `int` | `applyAsInt()` |
| `IntFunction<R>` | `int` | `R` | `apply()` |
| `BiFunction<T, U, R>` | `T` a `U` | `R` | `apply()` |
| `BiPredicate<T, U>` | `T` a `U` | `boolean` | `test()` |

Příklady:

```java
// UnaryOperator přijme String a vrátí opět String.
UnaryOperator<String> ocisti = text -> text.strip();
System.out.println(ocisti.apply(" Java ")); // Java

// IntUnaryOperator pracuje přímo s int.
IntUnaryOperator umocni = n -> n * n;
System.out.println(umocni.applyAsInt(4)); // 16

// ToIntFunction přijme objekt a vrátí int.
ToIntFunction<String> delkaTextu = text -> text.length();
System.out.println(delkaTextu.applyAsInt("Java")); // 4

// IntFunction přijme int a vrátí objekt typu R.
IntFunction<String> popisZnámky = znamka -> "Známka: " + znamka;
System.out.println(popisZnámky.apply(1)); // Známka: 1

// BiFunction přijme dvě hodnoty a vrátí výsledek.
BiFunction<String, String, String> spoj = (a, b) -> a + b;
System.out.println(spoj.apply("A", "B")); // AB

// BiPredicate přijme dvě hodnoty a vrátí boolean.
BiPredicate<String, String> stejneBezVelikosti = String::equalsIgnoreCase;
System.out.println(stejneBezVelikosti.test("java", "JAVA")); // true
```

Rozhraní s primitivním `int` (například `IntUnaryOperator` a `ToIntFunction`) používají metodu `applyAsInt()`. `IntFunction<R>` naopak vrací objekt typu `R`, proto používá `apply()`.

---

---

## 3. Stream API

Stream slouží ke zpracování prvků kolekce. Typický postup je: vytvořit stream, vybrat prvky, transformovat je a zpracování ukončit.

### Přehled operací

| Metoda | Co dělá | Druh operace |
|---|---|---|
| `stream()` | Vytvoří stream z kolekce. | Zdroj |
| `filter()` | Ponechá prvky splňující podmínku. | Mezilehlá |
| `map()` | Převede každý prvek na jinou hodnotu. | Mezilehlá |
| `distinct()` | Odstraní duplicity. | Mezilehlá |
| `forEach()` | Provede akci pro každý prvek. | Terminální |
| `toList()` | Vytvoří výsledný seznam. | Terminální |
| `count()` | Vrátí počet prvků. | Terminální |
| `sum()` | Sečte číselné prvky číselného streamu. | Terminální |
| `IntStream.rangeClosed()` | Vytvoří číselný rozsah včetně koncové hodnoty. | Zdroj |

### Příklad: výběr, odstranění duplicit a převod

```java
List<String> jmena = List.of("Adam", "Eva", "Alena", "Dan", "Adam");

List<Integer> delky = jmena.stream()
        .filter(jmeno -> jmeno.startsWith("A")) // pouze jména na A
        .distinct()                              // bez duplicit
        .map(jmeno -> jmeno.length())            // jména převedeme na délky
        .toList();                               // vytvoříme výsledný seznam

System.out.println(delky); // [4, 5]
```

### Příklad: výpis každého vybraného prvku

```java
jmena.stream()
        .filter(jmeno -> jmeno.startsWith("A"))
        .forEach(jmeno -> System.out.println(jmeno));
```

### Příklad: součet čísel od 1 do 100

```java
int soucet = IntStream.rangeClosed(1, 100).sum();
System.out.println(soucet); // 5050
```

### Důležitá pravidla pro streamy

- Mezilehlé operace (`filter`, `map`, `distinct`) jsou líné. Samotné vytvoření řetězce operací ještě prvky nezpracuje.
- Zpracování spustí až terminální operace, například `toList()`, `count()`, `sum()` nebo `forEach()`.
- Stream je možné použít pouze jednou. Pro nový průchod vytvoř nový stream ze zdrojové kolekce.
- Výsledek `Stream.toList()` je neměnný seznam. Nelze do něj přidávat ani z něj odebírat prvky.
- Při zpracování streamu neměň kolekci, kterou právě procházíš.
- Paralelní stream není automaticky rychlejší. Sdílený měnitelný stav může způsobit chyby; výkon je potřeba měřit.

---

## 4. Reference na metody a konstruktory

Operátor `::` odkazuje na již existující metodu nebo konstruktor. Lambda a reference musí odpovídat stejnému funkcionálnímu rozhraní.

| Typ reference | Příklad | Odpovídající lambda |
|---|---|---|
| Statická metoda | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| Metoda konkrétního objektu | `System.out::println` | `s -> System.out.println(s)` |
| Metoda objektu dodaného jako vstup | `String::length` | `s -> s.length()` |
| Konstruktor bez vstupu | `ArrayList::new` | `() -> new ArrayList<>()` |
| Konstruktor s jedním vstupem | `Student::new` | `name -> new Student(name)` |

### Příklady

```java
// Statická metoda: text převede na celé číslo.
Function<String, Integer> prevod = Integer::parseInt;
System.out.println(prevod.apply("42")); // 42

// Metoda konkrétního objektu: vypíše předaný text.
Consumer<String> vypis = System.out::println;
vypis.accept("Java");

// Metoda objektu ze vstupu: vrátí délku předaného textu.
Function<String, Integer> delka = String::length;
System.out.println(delka.apply("Java")); // 4

// Konstruktor: při každém get() vytvoří nový seznam.
Supplier<List<String>> novySeznam = ArrayList::new;
List<String> prvni = novySeznam.get();
List<String> druhy = novySeznam.get();
```

Konstruktor studenta:

```java
Function<String, Student> novyStudent = Student::new;
Student student = novyStudent.apply("Jana");
System.out.println(student.getName()); // Jana
```

Rozdíl mezi `text::length` a `String::length`:

```java
String text = "Java";

// Objekt je určený už při vytvoření reference.
Supplier<Integer> delkaTextu = text::length;
System.out.println(delkaTextu.get()); // 4

// Objekt přijde až jako vstup při zavolání apply().
Function<String, Integer> delkaVstupu = String::length;
System.out.println(delkaVstupu.apply("")); // 0
```

---

## 5. Porovnávání a třídění

| Metoda | Co dělá |
|---|---|
| `compare()` | Porovná dvě hodnoty podle pravidel komparátoru. |
| `Integer.compare()` | Bezpečně porovná dvě celočíselné hodnoty. |
| `Comparator.comparingInt()` | Vytvoří komparátor podle celočíselného klíče. |
| `sort()` | Seřadí seznam podle předaného komparátoru. |

```java
Comparator<Integer> porovnani = (a, b) -> Integer.compare(a, b);

System.out.println(porovnani.compare(5, 10)); // záporná hodnota
System.out.println(porovnani.compare(5, 5));  // 0
System.out.println(porovnani.compare(10, 5)); // kladná hodnota
```

Význam znaménka výsledku:

- Záporná hodnota: první prvek má být před druhým.
- Nula: prvky jsou z pohledu porovnání stejně velké.
- Kladná hodnota: první prvek má být za druhým.

Třídění řetězců podle délky:

```java
List<String> slova = new ArrayList<>(List.of("kocka", "pes", "a"));

Comparator<String> podleDelky = Comparator.comparingInt(String::length);
slova.sort(podleDelky);

System.out.println(slova); // [a, pes, kocka]
```

> Nepoužívej obecně `(a, b) -> a - b` jako náhradu komparátoru. U celočíselných hodnot může dojít k přetečení.

---

## 6. Metody pro řetězce a kolekce

Tyto metody se často volají uvnitř lambd nebo referencí na metody.

### Řetězce (`String`)

| Metoda | Co dělá | Příklad |
|---|---|---|
| `length()` | Vrátí počet znaků v řetězci. | `"Java".length()` → `4` |
| `startsWith()` | Ověří, zda text začíná zadaným prefixem. | `"Adam".startsWith("A")` → `true` |
| `strip()` | Odstraní bílé znaky na začátku a konci. | `" Java ".strip()` → `"Java"` |
| `toUpperCase()` | Převede text na velká písmena. | `"java".toUpperCase()` → `"JAVA"` |
| `equalsIgnoreCase()` | Porovná dva řetězce bez rozlišení velikosti písmen. | `"Java".equalsIgnoreCase("JAVA")` → `true` |

Pro převod textu na velká písmena nezávisle na jazykovém nastavení prostředí používají materiály také `toUpperCase(Locale.ROOT)`.

### Kolekce (`List`, `ArrayList`)

| Metoda | Co dělá |
|---|---|
| `List.of()` | Vytvoří seznam z předaných hodnot. Výsledný seznam nelze měnit. |
| `add()` | Přidá prvek do měnitelného seznamu. |
| `contains()` | Ověří, zda seznam obsahuje daný prvek. |
| `stream()` | Vytvoří stream nad prvky kolekce. |
| `sort()` | Seřadí prvky seznamu. |

Příklad:

```java
List<String> jmena = new ArrayList<>();
jmena.add("Eva");
System.out.println(jmena.contains("Eva")); // true
```

---

## 7. Další pomocné metody z lekcí

| Metoda | Co dělá | Příklad použití |
|---|---|---|
| `Math.random()` | Vrátí náhodné `double` od 0 včetně do 1 bez horní meze. | `Math.random()` |
| `LocalTime.now()` | Vrátí aktuální místní čas. | `LocalTime.now()` |
| `LocalTime.of()` | Vytvoří čas z hodiny a minuty. | `LocalTime.of(9, 5)` |
| `DateTimeFormatter.ofPattern()` | Vytvoří formátovač podle vzoru. | `DateTimeFormatter.ofPattern("HH:mm")` |
| `format()` | Naformátuje datum nebo čas. | `cas.format(formatovac)` |
| `switch` výraz | Vybere výsledek podle hodnoty. | Mapování známky na text. |

Příklad dodavatele aktuálního času:

```java
DateTimeFormatter formatovac = DateTimeFormatter.ofPattern("HH:mm");
Supplier<String> aktualniCas = () -> LocalTime.now().format(formatovac);

System.out.println(aktualniCas.get());
System.out.println(LocalTime.of(9, 5).format(formatovac)); // 09:05
```

Příklad mapování známky:

```java
IntFunction<String> popisZnámky = znamka -> switch (znamka) {
    case 1 -> "vyborne";
    case 2 -> "chvalitebne";
    case 3 -> "dobre";
    case 4 -> "dostatecne";
    case 5 -> "nedostatecne";
    default -> throw new IllegalArgumentException("Neplatná známka: " + znamka);
};

System.out.println(popisZnámky.apply(1)); // vyborne
System.out.println(popisZnámky.apply(5)); // nedostatecne
```

Poznámka: `IntFunction<R>` přijímá primitivní `int` a vrací hodnotu typu `R`; proto se používá `apply()`, nikoli `applyAsInt()`.

---

## 8. Vlastní rozhraní a metody z projektu

Následující rozhraní jsou vlastní součástí výukového projektu. Nejde o vestavěná funkcionální rozhraní z `java.util.function`.

| Rozhraní | Metoda | Význam |
|---|---|---|
| `Runnable` (součást Javy) | `run()` | Spustí úkol bez vstupu a bez návratové hodnoty. |
| `Printer` | `print(String text)` | Předá text k vypsání. |
| `Calculator` | `compute(int a, int b)` | Provede výpočet nad dvěma čísly. |
| `Concatenator` | `concat(String a, String b)` | Spojí dva řetězce. |
| `MessageFormatter` | `format(String name)` | Vytvoří formátovaný text ze jména. |
| `Greeting` | `repeat(String text, int count)` | Opakuje akci podle počtu opakování. |

Příklad použití vlastního rozhraní:

```java
Calculator soucet = (a, b) -> a + b;
System.out.println(soucet.compute(10, 4)); // 14
```

---

## 9. Zachycování proměnných v lambdách

Lambda může používat lokální proměnnou z okolní metody, pokud je tato proměnná `final` nebo *effectively final*.

```java
int limit = 10;
Runnable vypis = () -> System.out.println(limit);
vypis.run(); // 10
```

*Effectively final* znamená, že proměnná není označená slovem `final`, ale po počátečním přiřazení už se její hodnota znovu nemění.

Toto se nepřeloží:

```java
int limit = 10;
Runnable vypis = () -> System.out.println(limit);
limit++; // chyba: zachycená lokální proměnná už není effectively final
```

### Hodnota čísla a obsah objektu nejsou totéž

U objektu můžeš měnit jeho obsah, aniž bys změnil referenci uloženou v zachycené proměnné:

```java
List<String> jmena = new ArrayList<>();
jmena.add("Eva");

Runnable precti = () -> System.out.println(jmena);
jmena.add("Adam");
precti.run(); // [Eva, Adam]
```

Zachycená reference `jmena` zůstala stejná. Změnil se obsah seznamu.

### Uložení hodnoty do nové proměnné (`snapshot`)

Když potřebuješ zachytit konkrétní číselnou hodnotu, ulož ji do nové proměnné:

```java
int limit = 2;
limit++;
int snapshot = limit; // snapshot má hodnotu 3

Runnable vypis = () -> System.out.println(snapshot);
limit++;
vypis.run(); // 3
```

Lambda vypíše `3`, protože používá `snapshot`. Původní `limit` má po druhém zvýšení hodnotu `4`.

---

## 10. Rychlá volba správného rozhraní

| Zadání říká… | Pravděpodobně použij |
|---|---|
| „Proveď akci s hodnotou, nic nevracej.“ | `Consumer<T>` a `accept()` |
| „Ověř, jestli hodnota splňuje podmínku.“ | `Predicate<T>` a `test()` |
| „Převeď vstup na výsledek.“ | `Function<T, R>` a `apply()` |
| „Dodej hodnotu bez vstupu.“ | `Supplier<T>` a `get()` |
| „Vyber prvky kolekce.“ | `stream()` a `filter()` |
| „Převeď každý prvek.“ | `map()` |
| „Odstraň duplicity.“ | `distinct()` |
| „Proveď akci pro každý prvek.“ | `forEach()` nebo `Consumer` |
| „Vytvoř nový seznam.“ | `Supplier<List<T>>` a `ArrayList::new` |
| „Použij existující metodu.“ | Reference `::` |
| „Vytvoř objekt konstruktorem.“ | Reference `::new` |
| „Spoj dvě podmínky.“ | `Predicate.and()` nebo `Predicate.or()` |
| „Spoj transformace.“ | `Function.andThen()` nebo `Function.compose()` |
| „Seřaď podle délky.“ | `Comparator.comparingInt(String::length)` a `List.sort()` |

---

## 11. Kontrolní seznam před testem

- [ ] Umím vysvětlit rozdíl mezi `Consumer`, `Predicate`, `Function` a `Supplier`.
- [ ] Vím, kdy volat `accept()`, `test()`, `apply()` a `get()`.
- [ ] Umím spojit predikáty pomocí `and()`, `or()` a `negate()`.
- [ ] Rozumím rozdílu mezi `Function.andThen()` a `Function.compose()`.
- [ ] Umím zpracovat kolekci pomocí `stream()`, `filter()`, `map()`, `distinct()` a `toList()`.
- [ ] Rozlišuji mezilehlé a terminální operace streamu.
- [ ] Vím, že stream lze použít pouze jednou a `Stream.toList()` vrací neměnný seznam.
- [ ] Umím přepsat jednoduchou lambdu na referenci `::`.
- [ ] Poznám referenci na statickou metodu, metodu konkrétního objektu, metodu objektu ze vstupu a konstruktor.
- [ ] Umím vytvořit komparátor pomocí `Integer.compare()` nebo `Comparator.comparingInt()`.
- [ ] Rozumím pravidlu `final` a *effectively final*.
- [ ] Rozlišuji změnu obsahu objektu od přiřazení nové reference.
- [ ] Umím použít `snapshot`, když potřebuji zachovat konkrétní hodnotu.

---

## Zdroje

Tento tahák vychází z výukových materiálů:

- `01_uvod_do_lambd.pdf`
- `02_funkcionalni_styl.pdf`
- `3. Funkcionální rozhraní.pdf`
- `4. Reference na metody a konstruktory.pdf`
- `5. Zachycování proměnných v lambdách.pdf`
- `zadani.pdf` a `Reseni.java`
- `Lambda-master.zip`

Doporučené pořadí studia: nejprve čtyři základní funkcionální rozhraní, potom skládání funkcí a podmínek, Stream API, reference na metody a nakonec zachycování proměnných.
