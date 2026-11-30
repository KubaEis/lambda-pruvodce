package lambdy.dil03;

/**
 * Ukázka funkcionálního rozhraní, které kromě jedné abstraktní metody obsahuje
 * i metody s tělem: {@code default}, {@code static} a {@code private}.
 *
 * <p>Pravidlo: <b>abstraktní metoda smí být právě jedna</b>. Metody s tělem se
 * do počtu nezapočítávají. Anotace {@link FunctionalInterface} nechá překladač
 * hlídat, že to tak zůstane – přidáš-li druhou abstraktní metodu, kód se nepřeloží.</p>
 */
@FunctionalInterface
public interface TextAction {

    /** Jediná abstraktní metoda – její tělo dodá lambda. */
    void accept(String text);

    /**
     * Výchozí metoda: má tělo a dědí ji každá implementace (i lambda).
     * Volá se na instanci: {@code akce.announce()}.
     */
    default void announce() {
        System.out.println(oznameni());
    }

    /**
     * Statická metoda: patří rozhraní, ne instanci. Volá se {@code TextAction.vypisujici()}.
     * Zde slouží jako malá „továrna“ na běžnou implementaci.
     */
    static TextAction vypisujici() {
        return text -> System.out.println(text);
    }

    /**
     * Soukromá metoda (od Javy 9): pomocná logika sdílená metodami rozhraní.
     * Mimo rozhraní není vidět.
     */
    private String oznameni() {
        return "Pripraveno";
    }
}
