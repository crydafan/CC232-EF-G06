# Fusión de exposición y consultas por región

Este es el repositorio integrador del tema Exposure Fusion and Regional Queries ("Fusión de exposición y consultas por región") que se asignó al grupo 6, formado por:

- Leonardo Gabriel Estacio Huaricapcha, rol A, repositorio privado: [CC232-EF-G06-Rol-A](https://github.com/crydafan/CC232-EF-G06-Rol-A)
- Emanuelle Ethan Vitor Quispe, rol B, repositorio privado: [CC232-EF-G06-Rol-B](https://github.com/M-EthaN/CC232-EF-G06-Rol-B)
- Yaimar Alexis Cabello Quevedo, rol C, repositorio privado: [CC232-EF-G06-Rol-C](https://github.com/Alesi4008/CC232-EF-G06-Rol-C)

Y entre los tres se decidió el estandar a seguir en cada uno de los repositorios privados.

## Estándares

## Formato de archivo

Los datos de entrada son 3 imágenes PPM P3 (RGB) previamente alineadas, ya sea al momento de tomar las fotos con un trípode o usando software para el alineado de imágenes, de mismo tamaño (`width` y `height`) y de máximo valor (`maxval`) de 255. Para hacer las consultas de región, el archivo de entrada es un CSV con las columnas `id`, `x0`, `y0`, `x1`, `y1` usando intervalos semi-abiertos:

$$
R = [x_0, x_1) \times [y_0, y_1)
$$

Los datos de salida son: el resultado del algoritmo de fusión de exposición `fused.ppm`, imagen del mismo tamaño que las imágenes de entrada; un archivo CSV de calidad (`quality.csv`) por píxel con las columnas `id`, `minimum`, `x`, `y`, `state`; un archivo CSV de las regiones adjacentes `adjacency.csv`; y finalmente un archivo CSV con el reporte de la salida del algoritmo `report.csv`.

## Fusión plana de Mertens y el mapa de calidad

Para el algoritmo de fusión de exposicion, se va a normalizar el valor de los píxeles por plano (rojo, verde y azul) a $[0, 1]$. El mapa de pesos: contraste, el valor promedio del píxel en una vecindad de $3 \times 3$ calculada de la imagen a escala de grises o siendo más formales, el laplaciano calculado de la imagen a escala de grises;  saturación: la desviación estandar RGB por pixel; y una métrica de buena exposición para saber qué tan cerca cada plano del píxel se encuentra valor de la mediana $0.5$ usando una distribución normal.

Al momento de guardar la imagen después de haber fusionado las exposiciones de las imágenes de entrada, se aplicará el proceso de cuantización ("quantization") donde aplicaremos una función $[0, 1] \xrightarrow{f} \{0, \dots, 255\}$ para poder guardar la imagen procesada en un formato PPM P3 y se pasará el mapa de calidad al rol C.

Para los bordes del laplaciano se replicará el píxel del borde ("clamp-to-edge"). Si en algún píxel la suma de pesos de las tres imágenes es nula ($W_1 + W_2 + W_3 = 0$), se usará peso uniforme $1/3$ para cada imagen.

## Reglas de desempate y manejo de errores

- Desempate del mínimo: si dos píxeles dentro de un rectángulo tienen exactamente el mismo valor mínimo de calidad, se elegirá el de menor coordenada $y$ y, en caso de empate, menor coordenada $x$`.
- Registros inválidos en `regions.csv`: si una fila tiene formato incorrecto, coordenadas fuera de rango o intervalo vacío ($x_0 \ge x_1$ o $y_0 \ge y_1$), se registrará en `quality.csv` con su `state` y motivo de rechazo sin modificar el estado ni los índices, y la ejecución continuará con las demás filas.
- Archivos ilegibles o corruptos: si faltan archivos o el encabezado PPM no cumple (P3, dimensiones iguales, `maxval` de 255), el programa terminará con un código de salida distinto de cero.

## Investigación de CS166, datos y pruebas

- **Extensión seleccionada:** *Area Minimum Queries* (CS166, p. 3), comparando el escaneo completo de cada rectángulo ("baseline") frente al preprocesamiento de mínimos por bloques sobre el mismo mapa de calidad fijo. Alternativas revisadas: *R-Trees* y *Priority Search Trees* (p. 18).
- **Pregunta e hipótesis:** se busca verificar si el preprocesamiento por bloques reduce el total de operaciones al aumentar el número de consultas; la hipótesis es que compensa en muchas ventanas grandes, pero puede no amortizarse en pocas consultas pequeñas.
- **Cargas de prueba:** tres tamaños sintéticos ($32\times 32$, $64\times 64$, $128\times 128$) bajo tres regímenes (normal, estructurado y adversarial con saturación en bordes y mínimo único en bloque parcial), además de la carga externa de Wikimedia Commons (`HDR_example_3_sources.jpg`, CC BY-SA 3.0, recortando tres paneles de $128\times 128$ desde $(39,60)$ en $y=0$, $(40,60)$ en $y=312$ y $(40,60)$ en $y=624$ a formato PPM P3).

## Ejecución esperada

```bash
bash run.sh --input data/demo --output results/demo
bash test.sh --case S01 # S01 a S13
bash test.sh
bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/principal.csv
```
