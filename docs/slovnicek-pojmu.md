# Slovníček pojmů

Abecedně. Odkazy ukazují, kde se pojem probírá.

| Pojem | Vysvětlení | Kde |
|---|---|---|
| **Abstraktní metoda** | metoda rozhraní bez těla; funkcionální rozhraní má právě jednu | [díl 3](03-funkcionalni-rozhrani.md) |
| **Anonymní třída** | třída bez jména vytvořená rovnou při použití; může mít pole, rozšiřovat třídu, vlastní `this` | [díl 1](01-uvod-do-lambd.md) |
| **`andThen`** | skládání: nejdřív původní, potom další (`Function`, `Consumer`) | [díl 3](03-funkcionalni-rozhrani.md) |
| **`and` / `or` / `negate`** | skládání predikátů (a zároveň / nebo / opak) | [díl 3](03-funkcionalni-rozhrani.md) |
| **`BiFunction`, `BiPredicate`** | varianty se dvěma vstupy | [díl 3](03-funkcionalni-rozhrani.md), [díl 4](04-reference-na-metody.md) |
| **Blokové tělo** | tělo lambdy ve `{ }`; u rozhraní s výsledkem potřebuje `return` na každé cestě | [díl 1](01-uvod-do-lambd.md) |
| **`Comparator<T>`** | funkcionální rozhraní `int compare(T, T)`; rozhoduje znaménko výsledku | [díl 1](01-uvod-do-lambd.md) |
| **`compose`** | skládání: nejdřív zadaná funkce, potom původní (opak `andThen`) | [díl 3](03-funkcionalni-rozhrani.md) |
| **Consumer<T>** | `T → void`, metoda `accept`; vedlejší účinek | [díl 3](03-funkcionalni-rozhrani.md) |
| **Cílový typ** | funkcionální rozhraní, ke kterému se lambda přiřazuje; dává jí typy a význam | [díl 1](01-uvod-do-lambd.md) |
| **`default` metoda** | metoda rozhraní s tělem; dědí ji i lambda | [díl 3](03-funkcionalni-rozhrani.md) |
| **Deklarativní styl** | popisuje **co** chceme, ne jak | [díl 2](02-funkcionalni-styl.md) |
| **Effectively final** | lokální proměnná, do které se po inicializaci nepřiřadí (ani před lambdou, ani po ní) | [díl 5](05-zachycovani-promennych.md) |
| **Funkcionální rozhraní** | rozhraní s právě jednou abstraktní metodou | [díl 3](03-funkcionalni-rozhrani.md) |
| **Funkcionální styl** | skládání transformací, čisté funkce, omezení sdíleného měnitelného stavu | [díl 2](02-funkcionalni-styl.md) |
| **Function<T,R>** | `T → R`, metoda `apply`; převod hodnot | [díl 3](03-funkcionalni-rozhrani.md) |
| **`Function.identity()`** | funkce vracející svůj vstup | [díl 3](03-funkcionalni-rozhrani.md) |
| **Imperativní styl** | popisuje **jak** krok za krokem, s měnícím se stavem | [díl 2](02-funkcionalni-styl.md) |
| **`IntFunction`, `IntUnaryOperator`, `ToIntFunction`** | primitivní varianty (bez balení do `Integer`) | [díl 3](03-funkcionalni-rozhrani.md) |
| **Lambda výraz** | zkrácený zápis implementace funkcionálního rozhraní: `(parametry) -> tělo` | [díl 1](01-uvod-do-lambd.md) |
| **Líné vyhodnocení** | mezilehlé operace streamu se provedou až po terminální | [díl 2](02-funkcionalni-styl.md) |
| **Mezilehlá operace** | operace streamu vracející stream (`filter`, `map`, `distinct`) | [díl 2](02-funkcionalni-styl.md) |
| **Neměnný seznam** | `List.of`, `Stream.toList()`; změna vyvolá `UnsupportedOperationException` | [díl 2](02-funkcionalni-styl.md) |
| **Paralelní stream** | stream zpracovaný více vlákny; není vždy rychlejší | [díl 2](02-funkcionalni-styl.md) |
| **Predicate<T>** | `T → boolean`, metoda `test`; podmínka | [díl 3](03-funkcionalni-rozhrani.md) |
| **`private` metoda rozhraní** | pomocná metoda s tělem viditelná jen uvnitř rozhraní | [díl 3](03-funkcionalni-rozhrani.md) |
| **Reference na konstruktor** | `Třída::new`; objekt vznikne při volání metody rozhraní | [díl 4](04-reference-na-metody.md) |
| **Reference na metodu** | `::` – zkrácená lambda, která jen zavolá existující metodu | [díl 4](04-reference-na-metody.md) |
| **Runnable** | `() → void`, metoda `run` | [díl 1](01-uvod-do-lambd.md) |
| **Snapshot** | nová proměnná s uloženou průběžnou hodnotou, kterou lambda zachytí | [díl 5](05-zachycovani-promennych.md) |
| **`static` metoda rozhraní** | metoda patřící rozhraní, volá se přes jeho název | [díl 3](03-funkcionalni-rozhrani.md) |
| **Stream** | posloupnost prvků zpracovávaná řetězem operací; jednorázový a líný | [díl 2](02-funkcionalni-styl.md) |
| **Supplier<T>** | `() → T`, metoda `get`; hodnota vzniká při volání | [díl 3](03-funkcionalni-rozhrani.md) |
| **`switch` výraz** | `switch` s `->`, který vrací hodnotu | [díl 3](03-funkcionalni-rozhrani.md) |
| **Terminální operace** | ukončí stream a spustí výpočet (`sum`, `toList`, `forEach`, `count`) | [díl 2](02-funkcionalni-styl.md) |
| **UnaryOperator<T>** | `Function<T,T>` – stejný typ vstupu a výsledku | [díl 3](03-funkcionalni-rozhrani.md) |
| **Vedlejší účinek** | změna stavu mimo funkci nebo výpis (kolekce, konzole, čas) | [díl 2](02-funkcionalni-styl.md) |
| **Výrazové tělo** | tělo lambdy tvořené jedním výrazem, bez `return` | [díl 1](01-uvod-do-lambd.md) |
| **Zachycení proměnné** | použití lokální proměnné okolní metody uvnitř lambdy | [díl 5](05-zachycovani-promennych.md) |
| **`var` v parametrech lambdy** | `(var a, var b) -> ...` od Javy 11 | [díl 1](01-uvod-do-lambd.md) |
| **`_` (nepoužitý parametr)** | `_ -> ...` od Javy 22 | [díl 1](01-uvod-do-lambd.md) |
| **Čistá funkce** | stejný vstup → stejný výsledek a žádný vedlejší účinek | [díl 2](02-funkcionalni-styl.md) |
