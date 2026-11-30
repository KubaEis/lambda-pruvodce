# Lambda průvodce

Studijní Java projekt – **praktický návod na lambda výrazy a funkcionální programování v Javě** (JDK 25).
Je zpracovaný podle pěti prezentací, samostatného předtestového procvičení a výchozího projektu. Celý je v češtině:
komentáře v kódu, dokumentace i očekávané výstupy.

> **Cíl:** když projekt za několik měsíců otevřeš, najdeš libovolné téma, pochopíš jeho princip, spustíš ukázku
> a uvidíš očekávaný výstup.

## Co se v projektu naučíš

| Díl | Téma | Kapitola | Kód |
|---|---|---|---|
| 1 | Úvod do lambda výrazů – syntaxe, cílový typ, anonymní třída, `Comparator`, `this`, `var`/`_` | [docs/01](docs/01-uvod-do-lambd.md) | `lambdy.dil01.Lekce01` |
| 2 | Funkcionální styl – čisté funkce, vedlejší účinky, Stream API, líné vyhodnocení, paralelní streamy | [docs/02](docs/02-funkcionalni-styl.md) | `lambdy.dil02.Lekce02` |
| 3 | Funkcionální rozhraní – `Consumer`, `Predicate`, `Function`, `Supplier` a rozšířené varianty | [docs/03](docs/03-funkcionalni-rozhrani.md) | `lambdy.dil03.Lekce03` |
| 4 | Reference na metody a konstruktory | [docs/04](docs/04-reference-na-metody.md) | `lambdy.dil04.Lekce04` |
| 5 | Zachycování proměnných (`final`, effectively final) | [docs/05](docs/05-zachycovani-promennych.md) | `lambdy.dil05.Lekce05` |
| – | Předtestové procvičení (4 úlohy + rozjezd) | [docs/06](docs/06-predtestove-procviceni.md) | `lambdy.procviceni.ProcviceniLambdy` |

Dále: [Studijní plán](docs/studijni-plan.md) · [Slovníček pojmů](docs/slovnicek-pojmu.md) · [Audit zdrojů a kontrola úplnosti](docs/audit-zdroju.md).

## Struktura projektu

```text
lambda-pruvodce/
├── pom.xml                      Maven, JDK 25, JUnit 5
├── README.md
├── .gitignore
├── docs/                        podrobná dokumentace jednotlivých dílů, slovníček, plán, audit
└── src/
    ├── main/java/lambdy/
    │   ├── spolecne/Spoustec.java        spouštění jednotlivých ukázek (společná pomůcka)
    │   ├── dil01/  Lekce01, Printer, Calculator, Concatenator, MessageFormatter
    │   ├── dil02/  Lekce02
    │   ├── dil03/  Lekce03, Calculator, Greeting, TextAction
    │   ├── dil04/  Lekce04, Student
    │   ├── dil05/  Lekce05, Student
    │   └── procviceni/ProcviceniLambdy.java
    └── test/java/lambdy/        JUnit 5 testy (zrcadlí strukturu main) + TestPomucky
```

Každý díl má vlastní balíček a vlastní spustitelnou třídu. Každé vlastní funkcionální rozhraní je v samostatném souboru.
`Student` a `Calculator` jsou záměrně v příslušných dílech zvlášť (jako ve výchozím projektu), aby díly zůstaly nezávislé.

## Jak projekt otevřít v IntelliJ IDEA

1. **File → Open…** a vyber složku `lambda-pruvodce` (nebo přímo `pom.xml` → *Open as Project*).
2. IntelliJ rozpozná Maven projekt a stáhne závislosti (JUnit). Počkej na dokončení indexace.

### Nastavení JDK 25
1. **File → Project Structure → Project → SDK**: vyber JDK 25; pokud není v seznamu, **Add SDK → Download JDK…** a zvol verzi 25
   (libovolného dodavatele, např. Temurin nebo Oracle OpenJDK).
2. **Language level** nastav na *25*.
3. V **Settings → Build, Execution, Deployment → Build Tools → Maven → Runner** nastav *JRE* na *Project JDK*
   (a v *Importing* případně *JDK for importer* také na JDK 25).
4. V terminálu ověř: `java -version` ukáže verzi 25 a `mvn -v` ukáže `Java version: 25…`.

JDK 25 je potřeba proto, že `Lekce01` používá nepoužitý parametr `_` v lambdě (Java 22+) a `pom.xml` cílí na `release 25`.

## Jak spustit jednotlivé lekce a konkrétní ukázky

Každá lekce se spouští třídou s `main`. **Bez argumentů se nic nespustí – vypíše se jen nabídka** ukázek a úloh.
Chceš-li spustit konkrétní ukázku nebo úlohu, předej její **klíč** jako argument programu.

### V IntelliJ
1. Otevři např. `Lekce03.java`, klikni na zelenou šipku u `main` → *Run*. V konzoli se objeví nabídka.
2. **Run → Edit Configurations…** → u konfigurace `Lekce03` vyplň **Program arguments**, např. `3.2` (nebo `3.1 3.2 3.3`, nebo `vse`).
3. Spusť znovu.

### Z příkazové řádky
```bash
mvn clean package                                           # přeloží a spustí testy
java -cp target/classes lambdy.dil03.Lekce03                # nabídka ukázek
java -cp target/classes lambdy.dil03.Lekce03 3.2            # jen úloha 3.2
java -cp target/classes lambdy.dil01.Lekce01 1.1 1.2 1.3    # více úloh za sebou
java -cp target/classes lambdy.dil04.Lekce04 vse            # všechno z dílu (výslovně vyžádáno)
```
Volitelně přes Maven (plugin se stáhne při prvním použití):
`mvn exec:java -Dexec.mainClass=lambdy.dil03.Lekce03 -Dexec.args="3.2"`

### Klíče ukázek
* **Číslo úlohy** z prezentace: `1.1`…`1.5`, `2.1`, `3.1`…`3.6`, `4.1`…`4.3`, `5.1`…`5.3`; v předtestu `1`…`4` a `rozjezd`.
* **Společné ukázky** nesou jména začínající `ukazka…` (např. `ukazkaThis`, `ukazkaSkladaniFunkci`).
* Úplný seznam klíčů vypíše nabídka dané lekce.

| Třída | Spuštění |
|---|---|
| `lambdy.dil01.Lekce01` | `1.1`, `1.2`, `1.3`, `1.4`, `1.5`, `ukazkaRunnable`, `ukazkaComparator`, `ukazkaThis`, … |
| `lambdy.dil02.Lekce02` | `2.1`, `ukazkaLinost`, `ukazkaDuplicity`, `ukazkaParalelni`, `ukazkaTriZpusoby`, … |
| `lambdy.dil03.Lekce03` | `3.1`…`3.6`, `ukazkaPredikaty`, `ukazkaSkladaniFunkci`, `ukazkaSupplier`, … |
| `lambdy.dil04.Lekce04` | `4.1`, `4.2`, `4.3`, `ukazkaCtyriTvary`, `ukazkaBiPredicate`, … |
| `lambdy.dil05.Lekce05` | `5.1`, `5.2`, `5.3`, `ukazkaLimit`, `ukazkaSeznam`, … |
| `lambdy.procviceni.ProcviceniLambdy` | `rozjezd`, `1`, `2`, `3`, `4` |

## Jak spustit testy

```bash
mvn test            # všechny testy
mvn clean package   # sestavení + testy + jar
mvn -Dtest=Lekce03Test test    # jen jedna testovací třída
```
V IntelliJ: pravé tlačítko na `src/test/java` → *Run 'All Tests'*, nebo zelená šipka u konkrétní třídy či metody.

Testy ověřují kalkulačku, porovnávání, predikáty a hranice intervalů, skládání funkcí, zpracování seznamů,
prázdné vstupy, nezávislost objektů z `::new`, zachycení hodnot i všechny předtestové úlohy. U **náhodných hodnot a času**
se ověřují jen spolehlivé vlastnosti (rozsah, tvar `HH:mm`), nikdy konkrétní proměnlivý výsledek.

## Jak poznám očekávané výstupy

* U **každé ukázky a úlohy v kódu** je v Javadocu věta *„Výstup: …“* s očekávaným výpisem.
* V **kapitolách `docs/`** jsou očekávané výstupy v tabulkách a blocích kódu.
* **Testy** (`src/test/java`) jsou spustitelná specifikace – kontrolují přesně ty řádky, které jsou uvedeny v zadání.
* Výjimky: nedeterministické ukázky (`Math.random`, aktuální čas, sdílený čítač v paralelním streamu) – výstup se mění a je tak označen.

## Co studovat, když si potřebuji zopakovat konkrétní koncept

| Potřebuji zopakovat… | Otevři |
|---|---|
| zápis lambdy, cílový typ, `this`, `Comparator` | [docs/01](docs/01-uvod-do-lambd.md) |
| rozdíl cyklus × stream, čistá funkce, líný stream | [docs/02](docs/02-funkcionalni-styl.md) |
| které rozhraní zvolit, `andThen`/`compose`, intervaly | [docs/03](docs/03-funkcionalni-rozhrani.md) |
| `::`, `Typ::new`, rozdíl `text::length` × `String::length` | [docs/04](docs/04-reference-na-metody.md) |
| proč se kód s `x++` nepřeloží, `snapshot` | [docs/05](docs/05-zachycovani-promennych.md) |
| rychlá kontrola před testem | [docs/06](docs/06-predtestove-procviceni.md) |
| význam pojmu | [Slovníček](docs/slovnicek-pojmu.md) |
| podrobná tabulka „koncept → místo“ | [Studijní plán](docs/studijni-plan.md) |

## Důležité poznámky

* Původní výchozí projekt (ZIP) obsahoval několik chyb a nesrovnalostí (vlastní `Comparator` s typem `String`, více aktivních volání v `main`,
  duplicitní `TODO`, `Reseni.java` s nesouhlasícím názvem třídy…). Všechny a způsob jejich řešení jsou v [auditu](docs/audit-zdroju.md).
* Ve složce `docs/audit-zdroju.md` je také kontrolní seznam: každé téma z prezentací a každá úloha → kde ho najdeš.
* Do repozitáře se neukládají build výstupy ani nastavení IDE (`target/`, `out/`, `.idea/`, `*.iml` jsou v `.gitignore`).

## Uložení do Gitu

```bash
cd lambda-pruvodce
git init
git add .
git commit -m "Lambda průvodce: lambda výrazy a funkcionální programování v Javě"
```
