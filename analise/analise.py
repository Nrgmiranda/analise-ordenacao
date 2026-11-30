"""
Analise estatistica dos tempos gravados pelo Experimento.java.

Rodar a partir da pasta do projeto:
    python analise/analise.py

Gera os graficos em analise/figuras e imprime as tabelas usadas no relatorio.
"""
import glob
import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd
from scipy import stats
from statsmodels.stats.multicomp import pairwise_tukeyhsd

PASTA = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FIG = os.path.join(PASTA, "analise", "figuras")
os.makedirs(FIG, exist_ok=True)

ORDEM = ["QuickSortRecursivo", "QuickSortIterativo", "MergeSort"]
ROTULO = {"QuickSortRecursivo": "Quick Sort\nrecursivo", "QuickSortIterativo": "Quick Sort\niterativo",
          "MergeSort": "Merge Sort"}
COR = {"QuickSortRecursivo": "#4C72B0", "QuickSortIterativo": "#55A868", "MergeSort": "#C44E52"}

Z = 1.96      # 95% de confianca
ERRO = 0.05   # erro relativo de 5%


def n_necessario(x):
    """n = (z * s / (e * media))^2, arredondado para cima."""
    return int(np.ceil((Z * x.std(ddof=1) / (ERRO * x.mean())) ** 2))


def intervalo(x, conf=0.95):
    n = len(x)
    m = x.mean()
    h = stats.t.ppf((1 + conf) / 2, n - 1) * x.std(ddof=1) / np.sqrt(n)
    return m, m - h, m + h


# ---------------- 1) amostra piloto ----------------
piloto = pd.read_csv(os.path.join(PASTA, "dados", "piloto_n100000.csv"))
print("=== Amostra piloto (30 execucoes, n = 100.000) ===")
for a in ORDEM:
    x = piloto[piloto.algoritmo == a].tempo_ms
    print(f"{a:20s} media={x.mean():7.3f} ms  desvio={x.std(ddof=1):6.3f}  "
          f"CV={x.std(ddof=1)/x.mean()*100:5.2f}%  n_necessario={n_necessario(x)}")

# ---------------- 2) experimento final ----------------
final = pd.read_csv(os.path.join(PASTA, "dados", "final_n100000.csv"))
print("\n=== Experimento final (n = 100.000) ===")
linhas = []
for a in ORDEM:
    x = final[final.algoritmo == a].tempo_ms
    m, li, ls = intervalo(x)
    linhas.append((a, len(x), m, x.std(ddof=1), x.min(), x.max(), li, ls, (ls - m) / m * 100))
    print(f"{a:20s} execucoes={len(x)} media={m:7.3f} desvio={x.std(ddof=1):6.3f} "
          f"IC95%=[{li:.3f}; {ls:.3f}] erro_relativo={(ls-m)/m*100:.2f}%")
tabela = pd.DataFrame(linhas, columns=["algoritmo", "execucoes", "media", "desvio", "min", "max",
                                       "ic_inf", "ic_sup", "erro_rel_pct"])
tabela.to_csv(os.path.join(PASTA, "dados", "resumo_final.csv"), index=False, float_format="%.4f")

# ---------------- 3) ANOVA + Tukey ----------------
grupos = [final[final.algoritmo == a].tempo_ms for a in ORDEM]
f, p = stats.f_oneway(*grupos)
print(f"\n=== ANOVA (um fator) ===\nF = {f:.2f}   p = {p:.3e}")
tukey = pairwise_tukeyhsd(final.tempo_ms, final.algoritmo, alpha=0.05)
print("\n=== Teste de Tukey ===")
print(tukey.summary())

# ---------------- 4) graficos ----------------
plt.rcParams.update({"font.size": 11, "axes.spines.top": False, "axes.spines.right": False})

# 4a) media com IC
fig, ax = plt.subplots(figsize=(6.4, 4))
for i, (a, _, m, _, _, _, li, ls, _) in enumerate(linhas):
    ax.bar(i, m, color=COR[a], alpha=0.85, width=0.55)
    ax.errorbar(i, m, yerr=[[m - li], [ls - m]], color="black", capsize=8, lw=1.5)
    ax.text(i, ls + 0.3, f"{m:.2f} ms".replace(".", ","), ha="center")
ax.set_xticks(range(3), [ROTULO[a] for a in ORDEM])
ax.set_ylabel("Tempo médio (ms)")
ax.set_title("Tempo médio com intervalo de confiança de 95% (n = 100.000)")
ax.set_ylim(0, max(t[7] for t in linhas) * 1.18)
fig.tight_layout()
fig.savefig(os.path.join(FIG, "ic95.png"), dpi=200)

# 4b) boxplot
fig, ax = plt.subplots(figsize=(6.4, 4))
bp = ax.boxplot(grupos, patch_artist=True, widths=0.5)
for patch, a in zip(bp["boxes"], ORDEM):
    patch.set_facecolor(COR[a]); patch.set_alpha(0.6)
ax.set_xticks([1, 2, 3], [ROTULO[a] for a in ORDEM])
ax.set_ylabel("Tempo (ms)")
ax.set_title("Distribuição dos tempos (30 execuções cada)")
fig.tight_layout()
fig.savefig(os.path.join(FIG, "boxplot.png"), dpi=200)

# 4c) crescimento com o tamanho da entrada
arquivos = sorted(glob.glob(os.path.join(PASTA, "dados", "crescimento_n*.csv")))
cresc = pd.concat([pd.read_csv(f) for f in arquivos] + [final])
med = cresc.groupby(["algoritmo", "tamanho"]).tempo_ms.mean().reset_index()
print("\n=== Media por tamanho de entrada (ms) ===")
print(med.pivot(index="tamanho", columns="algoritmo", values="tempo_ms")[ORDEM].round(3))
fig, ax = plt.subplots(figsize=(6.4, 4))
for a in ORDEM:
    s = med[med.algoritmo == a]
    ax.plot(s.tamanho, s.tempo_ms, marker="o", color=COR[a], label=ROTULO[a].replace("\n", " "))
ax.set_xlabel("Quantidade de elementos")
ax.set_ylabel("Tempo médio (ms)")
ax.set_title("Tempo conforme o tamanho da entrada")
ax.ticklabel_format(style="plain", axis="x")
ax.legend(frameon=False)
fig.tight_layout()
fig.savefig(os.path.join(FIG, "crescimento.png"), dpi=200)

print("\nFiguras salvas em", FIG)
