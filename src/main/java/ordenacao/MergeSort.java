package ordenacao;

/**
 * Merge Sort recursivo (top-down). O vetor auxiliar e criado uma vez so
 * e reaproveitado em todas as intercalacoes, para nao alocar memoria a
 * cada chamada.
 */
public class MergeSort {

    public static void ordenar(int[] v) {
        int[] aux = new int[v.length];
        mergeSort(v, aux, 0, v.length - 1);
    }

    private static void mergeSort(int[] v, int[] aux, int inicio, int fim) {
        if (inicio >= fim) {
            return;
        }
        int meio = (inicio + fim) / 2;
        mergeSort(v, aux, inicio, meio);
        mergeSort(v, aux, meio + 1, fim);
        intercalar(v, aux, inicio, meio, fim);
    }

    private static void intercalar(int[] v, int[] aux, int inicio, int meio, int fim) {
        for (int k = inicio; k <= fim; k++) {
            aux[k] = v[k];
        }
        int i = inicio;
        int j = meio + 1;
        for (int k = inicio; k <= fim; k++) {
            if (i > meio) {
                v[k] = aux[j++];
            } else if (j > fim) {
                v[k] = aux[i++];
            } else if (aux[i] <= aux[j]) { // <= deixa o merge estavel
                v[k] = aux[i++];
            } else {
                v[k] = aux[j++];
            }
        }
    }
}
