package ordenacao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.util.Arrays;
import java.util.Random;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

class OrdenacaoTest {

    private void conferir(Consumer<int[]> alg) {
        int[][] casos = {
            {}, {7}, {2, 1}, {1, 2, 3, 4, 5}, {5, 4, 3, 2, 1}, {3, 3, 3, 3},
            {9, -2, 0, 7, -2, 15, 3, 0}
        };
        for (int[] c : casos) {
            int[] esperado = c.clone();
            Arrays.sort(esperado);
            int[] v = c.clone();
            alg.accept(v);
            assertArrayEquals(esperado, v);
        }
        int[] grande = new Random(1).ints(5000).toArray();
        int[] esperado = grande.clone();
        Arrays.sort(esperado);
        alg.accept(grande);
        assertArrayEquals(esperado, grande);
    }

    @Test void quickRecursivo() { conferir(QuickSortRecursivo::ordenar); }
    @Test void quickIterativo() { conferir(QuickSortIterativo::ordenar); }
    @Test void merge() { conferir(MergeSort::ordenar); }
}
