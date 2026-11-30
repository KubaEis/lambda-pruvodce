package lambdy.dil05;

/**
 * Jednoduchá třída studenta používaná k ukázkám reference na konstruktor
 * ({@code Student::new}). Má jediný konstruktor s jedním parametrem, proto
 * ho lze použít jako {@code Function<String, Student>}.
 *
 * <p>Každý díl má svou kopii (stejně jako ve výchozím projektu), aby byly díly nezávislé.</p>
 */
public class Student {

    private final String name;

    /**
     * @param name jméno studenta
     */
    public Student(String name) {
        this.name = name;
    }

    /**
     * @return jméno studenta
     */
    public String getName() {
        return name;
    }
}
