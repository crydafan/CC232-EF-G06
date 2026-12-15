package edu.cc232.g06.model;

public final class QualityMap {
    private final int width;
    private final int height;
    private final double[] values;
    private final double minGlobal;
    private final double maxGlobal;

    public QualityMap(int width, int height, double[] values) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Dimensiones inválidas: " + width + "x" + height);
        }
        if (values == null || values.length != width * height) {
            throw new IllegalArgumentException("Tamaño de arreglo incompatible con " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.values = values.clone();
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (double v : this.values) {
            if (v < min) {
                min = v;
            }
            if (v > max) {
                max = v;
            }
        }
        this.minGlobal = min;
        this.maxGlobal = max;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public double get(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IndexOutOfBoundsException("Coordenada fuera de rango: (" + x + ", " + y + ")");
        }
        return values[y * width + x];
    }

    public double minGlobal() {
        return minGlobal;
    }

    public double maxGlobal() {
        return maxGlobal;
    }
}
