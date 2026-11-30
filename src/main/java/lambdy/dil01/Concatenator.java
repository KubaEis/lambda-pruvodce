package lambdy.dil01;

/**
 * Funkcionální rozhraní (úloha 1.2): spojí dva řetězce do jednoho.
 */
@FunctionalInterface
public interface Concatenator {

    /**
     * @param a první řetězec (může být prázdný, ale ne {@code null})
     * @param b druhý řetězec (může být prázdný, ale ne {@code null})
     * @return spojený výsledek
     */
    String concat(String a, String b);
}
