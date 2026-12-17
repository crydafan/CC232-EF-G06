# Informe Técnico

Integrantes: Leonardo Gabriel Estacio Huaricapcha, Emanuelle Ethan Vitor Quispe y Yaimar Alexis Cabello Quevedo

## 1. Arquitectura integrada

El repositorio CC232-EF-G06 une los tres módulos bajo `edu.cc232.g06`:

- `model`: DTOs inmutables.
- `fusion`: lectura/escritura PPM P3 con validación de `maxval == 255` y comentarios `#`, `ExposureStack`, `MertensFusion`, `RegionQueue`, `RegionOrder` (BST) y `BalancedRegions` (AVL).
- `region`: `RegionValidator` (intervalos semiabiertos $[x_0, x_1) \times [y_0, y_1)$ y adyacencia solo por borde), `RegionStrip` (SLL/DLL), `RegionOrder` (bajas BST), `RegionKeys` (hash encadenado) y `TileGraph` (BFS/DFS).
- `query`: `QualityAgenda` (min-heap por $(\text{minimum}, \text{id})$), `RegionKeys` (crecimiento $2^d$ y rehash), `QualityStats` (mapa encadenado, conjunto hash y conjunto AVL), `ScanMinQuery`, `BlockMinIndex` y `FusionRun` (publicación atómica).
- `cli`: `Main` (`run` y `benchmark`) y `SyntheticDataGenerator`.

## 2. Fusión plana de Mertens y mapa de calidad

Para tres exposiciones $I_0, I_1, I_2$ normalizadas a $[0, 1]$ se calcula en cada píxel:

- Escala de grises: $G_k(x, y) = 0.299R_k + 0.587G_k + 0.114B_k$.
- Contraste $C_k$: valor absoluto del Laplaciano $3 \times 3$ sobre $G_k$ con replicación de borde.
- Saturación $S_k$: desviación estándar poblacional de $(R_k, G_k, B_k)$.
- Exposición $E_k$: producto gaussiano centrado en $0.5$ con $\sigma = 0.2$.
- Peso $W_k = C_k \cdot S_k \cdot E_k$; si $\sum W_k \le 10^{-12}$, cada exposición recibe peso $1/3$.
- Mapa de calidad: $Q(x, y) = (W_0 + W_1 + W_2) / 3$.

La prueba $testMertensIdentity$ comprueba que fusionar tres exposiciones idénticas preserva la imagen original.

## 3. Resultados experimentales

Datos tomados de `results/raw/amq_benchmark.csv` ($49$ consultas en grilla por tamaño, $B = \max(2, \lfloor \sqrt{\min(W, H)} \rfloor)$):

| Tamaño | $B$ | Variante | `build_reads` | `query_quality_reads` | `query_block_reads` | `comparisons` | `estimated_bytes` |
| --- | --- | --- | --- | --- | --- | --- | --- |
| $32 \times 32$ | $5$ | `scan` | $0$ | $1024$ | $0$ | $975$ | $0$ |
| $32 \times 32$ | $5$ | `block` | $1024$ | $0$ | $49$ | $0$ | $784$ |
| $64 \times 64$ | $8$ | `scan` | $0$ | $4096$ | $0$ | $4047$ | $0$ |
| $64 \times 64$ | $8$ | `block` | $4096$ | $3520$ | $9$ | $3480$ | $1024$ |
| $128 \times 128$ | $11$ | `scan` | $0$ | $16384$ | $0$ | $16335$ | $0$ |
| $128 \times 128$ | $11$ | `block` | $16384$ | $12028$ | $36$ | $12015$ | $2304$ |

Los conteos exactos no variaron entre los regímenes `normal`, `structured` y `adversarial` porque la posición de las consultas es fija por tamaño. En $32 \times 32$ la grilla coincide con los bloques y no se leen píxeles directos durante las consultas. En $128 \times 128$ los bordes parciales obligan a recorrer la intersección, aun así las lecturas de $Q$ bajan de $16384$ a $12028$ ($-26.6\%$) usando $2304$ bytes. En las $18$ corridas se verificó equivalencia exacta $(\text{minimum}, x, y)$ entre `scan` y `block`.

## 4. Corrida sobre carga externa

Con `data/external/exp{0,1,2}.ppm` y `data/external/regions.csv`:

- Resultado: `RUN_OK valid=6 rejected=3 components=1 blockSize=11`.
- Las $3$ filas inválidas (`BAD_OOB`, `BAD_EMPTY` y `R0` duplicado) fueron registradas como `REJECTED:*` sin alterar el estado de las $6$ regiones válidas.
- En `results/external/adjacency.csv`, `R0` ($[0,32) \times [0,32)$) y `R2` ($[32,64) \times [32,64)$) no aparecen como vecinas porque solo comparten esquina.
- Píxeles saturados: $1$ en la imagen fusionada y $0$ en el promedio; rango global de $Q$: $[0.000000, 0.018683]$.

## 5. Reproducción

```bash
bash test.sh
bash benchmark.sh results/raw
bash run.sh --exp0 data/external/exp0.ppm --exp1 data/external/exp1.ppm --exp2 data/external/exp2.ppm --regions data/external/regions.csv --out results/external
```
