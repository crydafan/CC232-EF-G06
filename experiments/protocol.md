# Protocolo experimental

## Ejecución reproducible (JDK 17, `-Xmx512m`)

```bash
bash test.sh
bash benchmark.sh results/raw
bash run.sh \
  --exp0 data/external/exp0.ppm \
  --exp1 data/external/exp1.ppm \
  --exp2 data/external/exp2.ppm \
  --regions data/external/regions.csv \
  --out results/external
```

## Diseño

- **Tamaños sintéticos:** $32 \times 32$, $64 \times 64$, $128 \times 128$.
- **Regímenes:** `normal`, `structured`, `adversarial` (mínimo único en esquina inferior derecha dentro de bloque parcial de borde).
- **Variantes AMQ:** `scan` (escaneo directo) vs `block` (`BlockMinIndex` con $B = \max(2, \lfloor \sqrt{\min(W, H)} \rfloor)$).
- **Salidas crudas:**
  - `results/raw/amq_benchmark.csv`: 18 corridas deterministas ($3$ tamaños $\times$ $3$ regímenes $\times$ $2$ variantes).
  - `results/raw/fusion_comparison.csv`: conteo de píxeles saturados en fusión plana de Mertens vs promedio simple y rango global de $Q$.
  - `results/external/{fused.ppm,quality.csv,adjacency.csv,report.csv}`: corrida sobre la carga externa $128 \times 128$.

## Observaciones de los datos reales

- En $32 \times 32$ ($B = 5$), la grilla coincide con los bloques y `block` evita por completo lecturas directas de píxeles ($0$ lecturas de $Q$, $49$ de bloque frente a $1024$ en `scan`).
- En $128 \times 128$ ($B = 11$), los bordes desalineados obligan a escanear intersecciones parciales, pero aun así `block` reduce las lecturas de $Q$ de $16384$ a $12028$ (más $36$ lecturas de bloque) usando $2304$ bytes de índice.
- En todas las corridas se verificó equivalencia exacta $(\text{minimum}, x, y)$ entre `scan` y `block`.
