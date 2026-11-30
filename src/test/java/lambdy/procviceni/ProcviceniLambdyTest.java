package lambdy.procviceni;

import static lambdy.TestPomucky.radky;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ProcviceniLambdyTest {

    @Test
    void ulohaJedna_dvaRadkyCtyriProPripravenySeznam() {
        assertEquals(List.of("4", "4"), radky(ProcviceniLambdy::hlaseniDelek));
    }

    @Test
    void ulohaJedna_prazdnySeznamNicNevypise() {
        assertEquals(List.of(), radky(() -> ProcviceniLambdy.delkyJmen(List.of())));
    }

    @Test
    void ulohaJedna_jinaJmenaNezacinajiciNaK() {
        assertEquals(List.of(), radky(() -> ProcviceniLambdy.delkyJmen(List.of("Dan", "", "Míša"))));
        assertEquals(List.of("1"), radky(() -> ProcviceniLambdy.delkyJmen(List.of("K"))));
    }

    @Test
    void ulohaDva_dveNezavisleSoupisky() {
        assertEquals(List.of("[Vašek]", "[Ondra]"), radky(ProcviceniLambdy::dvaSeznamy));
    }

    @Test
    void ulohaTri_vypiseTriNeCtyri() {
        assertEquals(List.of("3"), radky(ProcviceniLambdy::ulozHodnotu));
    }

    @Test
    void ulohaCtyri_pocetJeCtyriAHranice() {
        assertEquals(4, ProcviceniLambdy.pocetVRozsahu(List.of(2, 3, 4, 6, 5, 7, 3)));
        assertEquals(1, ProcviceniLambdy.pocetVRozsahu(List.of(3)));    // 3 se započítá (uzavřená mez)
        assertEquals(0, ProcviceniLambdy.pocetVRozsahu(List.of(6)));    // 6 se nezapočítá (otevřená mez)
        assertEquals(0, ProcviceniLambdy.pocetVRozsahu(List.of()));
        assertEquals(List.of("4"), radky(ProcviceniLambdy::pocetVRozsahuDemo));
    }

    @Test
    void rozjezdPrirazujeRozhrani() {
        assertEquals(List.of("4", "true", "[]", "4"), radky(ProcviceniLambdy::rozjezd));
    }
}
