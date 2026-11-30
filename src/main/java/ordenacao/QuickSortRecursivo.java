package ordenacao;

/**
 * Quick Sort na versao recursiva classica.
 * Usa a particao de Lomuto com o ultimo elemento como pivo.
 */
public class QuickSortRecursivo {

    public static void ordenar(int[] v) {
        quickSort(v, 0, v.length - 1);
    }

    private static void quickSort(int[] v, int inicio, int fim) {
        if (inicio < fim) {
            int p = Particao.lomuto(v, inicio, fim);
            quickSort(v, inicio, p - 1);
            quickSort(v, p + 1, fim);
        }
    }
}
