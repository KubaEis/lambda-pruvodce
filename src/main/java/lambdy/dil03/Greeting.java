package lambdy.dil03;

/**
 * Funkcionální rozhraní (úloha 3.5): zopakuje text zadaný početkrát.
 * Má dva vstupy (text a počet) a nic nevrací – jde tedy o akci s vedlejším účinkem.
 */
@FunctionalInterface
public interface Greeting {

    /**
     * @param text  text k opakování
     * @param count kolikrát se má text zpracovat (0 znamená „nikdy“)
     */
    void repeat(String text, int count);
}
