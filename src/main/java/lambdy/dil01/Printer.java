package lambdy.dil01;

/**
 * Funkcionální rozhraní: akce, která dostane text a nic nevrací.
 *
 * <p>Odpovídá tvaru {@code Consumer<String>} z balíčku {@code java.util.function},
 * ale zde je napsáno ručně, aby bylo vidět, že funkcionální rozhraní je prostě
 * rozhraní s jednou abstraktní metodou.</p>
 */
@FunctionalInterface
public interface Printer {

    /**
     * Jediná abstraktní metoda. Tělo dodá lambda výraz.
     *
     * @param text text, který se má zpracovat (vypsat)
     */
    void print(String text);
}
