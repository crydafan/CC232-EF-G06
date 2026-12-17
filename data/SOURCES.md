# Fuentes de datos

## Carga externa

- Archivo original: `data/raw/HDR_example_3_sources.jpg` ($832 \times 936$)
  - Autor: Stevenbjerke (Wikimedia Commons)
  - Licencia: CC BY-SA 3.0
  - SHA-256: `b3b6a827756a5de5f8281c1d262cc582650c4a5ee2f1b316814a358c3631892c`

## Recortes PPM P3 ($128 \times 128$, `maxval = 255`)

- `data/external/exp0.ppm` (`crop=128:128:39:60`)
  - SHA-256: `634a3251407b0f2812ec3f9edd89867f4d84bc0b14a79c75f79e8d94bc7f054f`
- `data/external/exp1.ppm` (`crop=128:128:40:372`)
  - SHA-256: `14a39d352d748ba1e41c726f528c339973c84069b11c0ad0e07f6d1459a83d76`
- `data/external/exp2.ppm` (`crop=128:128:40:684`)
  - SHA-256: `f46e47cc7e9b8c275588a72f7f53fbad06a933f7a59b080b949db7399860c3b9`

## Regiones de prueba

- `data/external/regions.csv`: 6 regiones válidas (incluye vecindad por borde y pareja solo esquina `R0`/`R2`) y 3 filas inválidas para comprobar rechazo atómico (`REJECTED_OUT_OF_BOUNDS`, `REJECTED_EMPTY_INTERVAL`, `REJECTED_DUPLICATE_ID`).
