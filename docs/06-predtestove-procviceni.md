# Předtestové procvičení lambda výrazů

> Zdroj: `zadani.pdf` („Generálka před turnajem“, 45 minut) a `Reseni.java`
> Kód: [`ProcviceniLambdy`](../src/main/java/lambdy/procviceni/ProcviceniLambdy.java) · testy: [`ProcviceniLambdyTest`](../src/test/java/lambdy/procviceni/ProcviceniLambdyTest.java)
> Spuštění: `java -cp target/classes lambdy.procviceni.ProcviceniLambdy <klíč>` (klíče: `rozjezd`, `1`, `2`, `3`, `4`)

Samostatná kapitola, která shrnuje celou látku: `Predicate`, `Function`, `Consumer`, `Supplier`, reference na metody,
reference na konstruktor, zachytávání proměnných a skládání predikátů.

## Rozjezd (5 minut) – klíč `rozjezd`

| Úkol | Rozhraní | Volání | Vrací hodnotu / vedlejší účinek |
|---|---|---|---|
| vrátit délku jména | `Function<String, Integer>` | `apply` | **vrací hodnotu** |
| ověřit, zda jméno začíná na K | `Predicate<String>` | `test` | **vrací `boolean`** |
| dodat nový seznam bez vstupu | `Supplier<List<String>>` | `get` | **vrací hodnotu** (nový objekt) |
| vypsat délku | `Consumer<Integer>` | `accept` | **vedlejší účinek**, nic nevrací |

Rozdíl u délky a výpisu: `Function` délku **vrátí** (můžeš s ní dál počítat), `Consumer` ji jen **vypíše** (vedlejší účinek).

## Úloha 1 – Hlášení délek (klíč `1`)

Vyber jména začínající na prefix `"K"`, převeď na délku a vypiš.

```java
String prefix = "K";
Predicate<String> zacinaNa = jmeno -> jmeno.startsWith(prefix);   // lambda, zachytí prefix
Function<String, Integer> delka = String::length;                 // reference na metodu
Consumer<Integer> vypis = System.out::println;                    // reference na metodu
for (String jmeno : jmena) {                                      // for-each
    if (zacinaNa.test(jmeno)) {
        vypis.accept(delka.apply(jmeno));
    }
}
```
Vstup `["Kuba", "Dan", "Lukáš", "", "Kuba", "Míša"]`:

| Jméno | `test` | Výpis |
|---|---|---|
| Kuba | true | `4` |
| Dan, Lukáš, "", Míša | false | – |
| Kuba | true | `4` |

**Očekávaný výstup:** dva řádky `4`. Prázdný seznam → konzole zůstane prázdná (cyklus se neprovede).
**Procvičuje:** `Predicate` + zachycení `prefix`, `Function` jako `String::length`, `Consumer` jako `System.out::println`, `for-each`, prázdný vstup.

## Úloha 2 – Dvě soupisky (klíč `2`)

```java
Supplier<List<String>> soupisky = ArrayList::new;
List<String> prvni = soupisky.get();
List<String> druhy = soupisky.get();
prvni.add("Vašek");
druhy.add("Ondra");
System.out.println(prvni);   // [Vašek]
System.out.println(druhy);   // [Ondra]
```
**Očekávaný výstup:** `[Vašek]`, `[Ondra]`.
**Proč dva nezávislé objekty:** `ArrayList::new` je zkratka za `() -> new ArrayList<>()`; **každé** `get()` provede
`new` znovu, tedy vznikne nová instance. `prvni` a `druhy` ukazují na různé objekty, přidání do jednoho druhý neovlivní.
**Procvičuje:** `Supplier`, reference na konstruktor, nezávislost objektů.

## Úloha 3 – Ulož hodnotu (klíč `3`)

Původní problém:
```java
int limit = 2;
limit++;
Runnable vypis = () -> System.out.println(limit);
limit++;
vypis.run();
```
**Proč se nepřeloží:** `limit` se přiřazuje víckrát (`limit++` před lambdou i po ní), takže není effectively final
a lambda ho nesmí zachytit (javac: *local variables referenced from a lambda expression must be final or effectively final*).

Správné řešení:
```java
int limit = 2;
limit++;                         // 3
int ulozenyLimit = limit;        // přiřazeno jednou → effectively final
Runnable vypis = () -> System.out.println(ulozenyLimit);
limit++;                         // 4
vypis.run();                     // 3
```
**Očekávaný výstup:** `3`.
**Proč 3, přestože `limit` je 4:** lambda zachytila **hodnotu** proměnné `ulozenyLimit`, která dostala hodnotu 3
po prvním zvýšení a už se nezměnila. Pozdější `limit++` ovlivní jen proměnnou `limit`, kterou lambda nepoužívá.
**Procvičuje:** `effectively final`, `snapshot`, rozdíl vytvoření a spuštění lambdy.

## Úloha 4 – Spojení dvou podmínek (klíč `4`)

```java
int minimum = 3, maximum = 6;
Predicate<Integer> odMinima   = hodnota -> hodnota >= minimum;   // [3, ...
Predicate<Integer> podMaximem = hodnota -> hodnota < maximum;    // ..., 6)
Predicate<Integer> vRozsahu = odMinima.and(podMaximem);
int pocet = 0;
for (int hodnota : body) {
    if (vRozsahu.test(hodnota)) pocet++;
}
```
Vstup `[2, 3, 4, 6, 5, 7, 3]`, interval `[3, 6)`:

| Hodnota | `>= 3` | `< 6` | Započte se? |
|---|---|---|---|
| 2 | ne | ano | ne |
| 3 | ano | ano | **ano** |
| 4 | ano | ano | ano |
| 6 | ano | **ne** | **ne** |
| 5 | ano | ano | ano |
| 7 | ano | ne | ne |
| 3 | ano | ano | ano |

**Očekávaný výstup:** `4`.
**Proč se 3 započítá a 6 ne:** dolní mez má `>=` (**uzavřená**), horní `<` (**otevřená**) → interval `[3, 6)`.
Počítadlo `pocet` je obyčejná lokální proměnná měněná v cyklu (ne v lambdě).
**Procvičuje:** `Predicate<Integer>`, `and()`, hraniční hodnoty, cyklus s počítadlem.

## Společná kontrola

* V úloze 3 se tiskne `3`, protože lambda zachytila `ulozenyLimit` (hodnota po prvním zvýšení), ne měnící se `limit`.
* V úloze 4 se započítá `3` (dolní mez je včetně), `6` ne (horní mez je mimo).

## Poznámka k původnímu souboru `Reseni.java`

Soubor `Reseni.java` obsahoval `public class ProcviceniLambdy`. Java vyžaduje, aby se soubor s veřejnou třídou jmenoval
stejně jako třída, takže by se samostatně **nepřeložil**. V projektu je uložen jako `ProcviceniLambdy.java`; obsah a řešení
všech čtyř úloh zůstaly zachovány, přibyl jen katalog pro samostatné spouštění a metody s parametry kvůli testům.
