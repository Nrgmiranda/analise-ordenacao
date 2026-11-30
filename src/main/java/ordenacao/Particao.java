package ordenacao;

/**
 * Particao de Lomuto, usada pelas duas versoes do Quick Sort.
 * Pivo = ultimo elemento. No final o pivo fica na posicao certa, os menores
 * ou iguais a esquerda e os maiores a direita.
 */
public class Particao {

    public static int lomuto(int[] v, int inicio, int fim) {
        int pivo = v[fim];
        int i = inicio - 1;
        for (int j = inicio; j < fim; j++) {
            if (v[j] <= pivo) {
                i++;
                troca(v, i, j);
            }
        }
        troca(v, i + 1, fim);
        return i + 1;
    }

    static void troca(int[] v, int a, int b) {
        int aux = v[a];
        v[a] = v[b];
        v[b] = aux;
    }
}
