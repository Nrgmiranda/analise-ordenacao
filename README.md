# Análise experimental: Quick Sort recursivo, Quick Sort iterativo e Merge Sort

Trabalho 2 de Análise de Algoritmos (FURB, 2026/2).

## Estrutura

```
src/main/java/ordenacao/
  Particao.java            particao de Lomuto (usada pelos dois Quick Sort)
  QuickSortRecursivo.java
  QuickSortIterativo.java  sem recursao, com pilha propria
  MergeSort.java
  Experimento.java         roda os testes e grava os tempos em CSV
src/test/java/ordenacao/   testes JUnit dos tres algoritmos
dados/                     tempos medidos (CSV)
analise/analise.py         calculo do n, intervalos de confianca, ANOVA, Tukey e graficos
```

## Como rodar

Compilar e testar:

```
mvn test
```

Rodar um experimento (tamanho, repeticoes, semente, arquivo de saida):

```
java -Xms1g -Xmx1g -cp target/classes ordenacao.Experimento 100000 30 2026 dados/final_n100000.csv
```

Analise estatistica (precisa de pandas, scipy, statsmodels e matplotlib):

```
python analise/analise.py
```

## Dados

| arquivo | conteudo |
|---|---|
| `piloto_n100000.csv` | amostra piloto, 30 execucoes de cada algoritmo |
| `final_n100000.csv` | experimento final, 30 execucoes de cada algoritmo |
| `crescimento_n*.csv` | 20 execucoes para outros tamanhos de entrada |
| `resumo_final.csv` | media, desvio e intervalo de confianca do experimento final |

Colunas: `algoritmo,tamanho,repeticao,tempo_ms`.
