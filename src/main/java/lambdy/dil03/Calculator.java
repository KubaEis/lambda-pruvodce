package lambdy.dil03;

/**
 * Kalkulačka pro lekci 3 (stejná smlouva jako v lekci 1, ale v samostatném balíčku,
 * aby každý díl zůstal nezávislý). Používá se k ukázce dělení celých čísel
 * a chování při dělení nulou.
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
