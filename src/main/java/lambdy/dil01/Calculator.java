package lambdy.dil01;

/**
 * Funkcionální rozhraní: operace se dvěma celými čísly, která vrací celé číslo.
 * Konkrétní operaci (součet, součin, rozdíl…) určí lambda výraz.
 */
@FunctionalInterface
public interface Calculator {

    /**
     * @param a první operand
     * @param b druhý operand
     * @return výsledek operace
     */
    int compute(int a, int b);
}
