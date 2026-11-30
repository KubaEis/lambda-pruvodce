package lambdy.dil01;

/**
 * Funkcionální rozhraní (úloha 1.5): z jména vytvoří zprávu.
 */
@FunctionalInterface
public interface MessageFormatter {

    /**
     * @param name jméno (může být prázdné, ale ne {@code null})
     * @return naformátovaná zpráva
     */
    String format(String name);
}
