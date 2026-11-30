# Studijní plán

Doporučené pořadí odpovídá výukovým materiálům. U každého kroku: nejdřív si přečti kapitolu, potom **spusť ukázku**,
sleduj výstup a nakonec úlohu **zkus napsat sama/sám** (bez nahlížení do řešení) a porovnej.

| # | Díl | Kapitola | Kód | Doporučené ukázky/úlohy | Čas |
|---|---|---|---|---|---|
| 1 | Úvod do lambd | [01](01-uvod-do-lambd.md) | `dil01/Lekce01` | `ukazkaRunnable`, `ukazkaSyntaxe`, `ukazkaCilovyTyp`, `1.1`–`1.5`, `ukazkaComparator`, `ukazkaThis` | 60–90 min |
| 2 | Funkcionální styl | [02](02-funkcionalni-styl.md) | `dil02/Lekce02` | `ukazkaCistyVypocet`, `ukazkaZdrojTransformaceVysledek`, `ukazkaLinost`, `ukazkaDuplicity`, `2.1`, `ukazkaTriZpusoby` | 60–90 min |
| 3 | Funkcionální rozhraní | [03](03-funkcionalni-rozhrani.md) | `dil03/Lekce03` | `3.1`–`3.6`, `ukazkaPredikaty`, `ukazkaSkladaniFunkci`, `ukazkaSupplier`, `ukazkaRozsirena` | 2–3 h |
| 4 | Reference na metody | [04](04-reference-na-metody.md) | `dil04/Lekce04` | `ukazkaCtyriTvary`, `4.1`, `4.3`, `4.2`, `ukazkaBiPredicate` | 60 min |
| 5 | Zachycování proměnných | [05](05-zachycovani-promennych.md) | `dil05/Lekce05` | `ukazkaLimit`, `ukazkaSeznam`, `5.1`, `5.2`, `5.3` | 60–90 min |
| 6 | Předtestové procvičení | [06](06-predtestove-procviceni.md) | `procviceni/ProcviceniLambdy` | `rozjezd`, `1`–`4` | 45 min |

## Doporučený postup

1. Přečti kapitolu (sekce „Co si zapamatovat“ na konci slouží jako kontrola).
2. Spusť příslušné ukázky, např. `java -cp target/classes lambdy.dil03.Lekce03 3.2`.
3. Otevři odpovídající metodu v kódu a čti komentáře u každé lambdy (rozhraní, vstupy, výsledek, kdy se tělo provede).
4. Smaž si řešení úlohy v kopii a napiš ji znovu; pak spusť test (`mvn test`) nebo porovnej s očekávaným výstupem.
5. Na konci prvního okruhu udělej **předtestové procvičení** (díl 6) na čas.

## Co když potřebuji zopakovat konkrétní koncept

| Koncept | Kde |
|---|---|
| Jak lambda vypadá, výrazové × blokové tělo | [01](01-uvod-do-lambd.md) §4 |
| Proč lambda nepotřebuje typ, cílový typ | [01](01-uvod-do-lambd.md) §5 |
| `this` v lambdě | [01](01-uvod-do-lambd.md) §3 |
| Proč ne `a - b` v Comparatoru | [01](01-uvod-do-lambd.md) §8 |
| Čistá funkce, vedlejší účinek | [02](02-funkcionalni-styl.md) §3 |
| Líný a jednorázový stream | [02](02-funkcionalni-styl.md) §5 |
| Paralelní stream a sdílený stav | [02](02-funkcionalni-styl.md) §7 |
| Jedna abstraktní metoda, `@FunctionalInterface` | [03](03-funkcionalni-rozhrani.md) §1 |
| Který `Function`/`Predicate`/… zvolit | [03](03-funkcionalni-rozhrani.md) §2 |
| `andThen` × `compose` | [03](03-funkcionalni-rozhrani.md) §5 |
| Intervaly a hranice | [03](03-funkcionalni-rozhrani.md) §4 |
| Dělení nulou | [03](03-funkcionalni-rozhrani.md) §9 |
| Čtyři tvary referencí | [04](04-reference-na-metody.md) §2 |
| Kdy se zavolá konstruktor | [04](04-reference-na-metody.md) §2.4 |
| `final` / effectively final | [05](05-zachycovani-promennych.md) §2 |
| Změna obsahu × nová reference | [05](05-zachycovani-promennych.md) §3 |
| Propojení všeho (Predicate+Function+Supplier+Consumer) | [05](05-zachycovani-promennych.md) §6 |
