package ordenacao;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Roda os experimentos e grava os tempos em CSV.
 *
 * Uso:
 *   java ordenacao.Experimento <tamanho> <repeticoes> <semente> <arquivo.csv>
 *
 * Todos os algoritmos recebem a MESMA entrada (gerada com a semente). Em cada
 * repeticao e feita uma copia do vetor original, porque os algoritmos ordenam
 * no proprio vetor. A ordem dos algoritmos e alternada a cada repeticao para
 * nenhum ser sempre o primeiro (ou o ultimo) a rodar.
 */
public class Experimento {

    static final String[] NOMES = {"QuickSortRecursivo", "QuickSortIterativo", "MergeSort"};

    @SuppressWarnings("unchecked")
    static final Consumer<int[]>[] ALGORITMOS = new Consumer[] {
        (Consumer<int[]>) QuickSortRecursivo::ordenar,
        (Consumer<int[]>) QuickSortIterativo::ordenar,
        (Consumer<int[]>) MergeSort::ordenar
    };

    public static void main(String[] args) throws IOException {
        int n = Integer.parseInt(args[0]);
        int repeticoes = Integer.parseInt(args[1]);
        long semente = Long.parseLong(args[2]);
        String saida = args[3];

        int[] entrada = gerarEntrada(n, semente);

        // aquecimento da JVM: o JIT compila os metodos nas primeiras execucoes,
        // entao essas rodadas nao entram no resultado
        for (int w = 0; w < 15; w++) {
            for (Consumer<int[]> alg : ALGORITMOS) {
                alg.accept(Arrays.copyOf(entrada, n));
            }
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(saida))) {
            out.println("algoritmo,tamanho,repeticao,tempo_ms");
            for (int r = 1; r <= repeticoes; r++) {
                for (int k = 0; k < ALGORITMOS.length; k++) {
                    int idx = (k + r) % ALGORITMOS.length;
                    int[] copia = Arrays.copyOf(entrada, n);

                    long t0 = System.nanoTime();
                    ALGORITMOS[idx].accept(copia);
                    long t1 = System.nanoTime();

                    if (!estaOrdenado(copia)) {
                        throw new IllegalStateException(NOMES[idx] + " nao ordenou!");
                    }
                    out.printf(Locale.US, "%s,%d,%d,%.4f%n", NOMES[idx], n, r, (t1 - t0) / 1_000_000.0);
                }
            }
        }
        System.out.println("Gravado: " + saida);
    }

    static int[] gerarEntrada(int n, long semente) {
        Random rnd = new Random(semente);
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            v[i] = rnd.nextInt(); // inteiros aleatorios em todo o intervalo do int
        }
        return v;
    }

    static boolean estaOrdenado(int[] v) {
        for (int i = 1; i < v.length; i++) {
            if (v[i - 1] > v[i]) {
                return false;
            }
        }
        return true;
    }
}
