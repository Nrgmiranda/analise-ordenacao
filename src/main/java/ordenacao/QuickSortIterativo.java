package ordenacao;

/**
 * Quick Sort sem recursao. No lugar da pilha de chamadas eu uso uma pilha
 * propria (um vetor de int) guardando os pares (inicio, fim) que ainda
 * faltam ordenar. A particao e a mesma do recursivo, assim a comparacao
 * mede so a diferenca entre recursao e pilha explicita.
 */
public class QuickSortIterativo {

    public static void ordenar(int[] v) {
        if (v.length < 2) {
            return;
        }
        // no pior caso cabem n pares na pilha
        int[] pilha = new int[2 * v.length];
        int topo = -1;

        pilha[++topo] = 0;
        pilha[++topo] = v.length - 1;

        while (topo >= 0) {
            int fim = pilha[topo--];
            int inicio = pilha[topo--];

            int p = Particao.lomuto(v, inicio, fim);

            // empilha o lado esquerdo se tiver mais de 1 elemento
            if (p - 1 > inicio) {
                pilha[++topo] = inicio;
                pilha[++topo] = p - 1;
            }
            // empilha o lado direito
            if (p + 1 < fim) {
                pilha[++topo] = p + 1;
                pilha[++topo] = fim;
            }
        }
    }
}
