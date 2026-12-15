package edu.cc232.g06.fusion;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class PpmIO {
    public static final int EXPECTED_MAX_VALUE = 255;
public static PpmImage readImage(String path) throws IOException {
        try (PpmParser parser = new PpmParser(path)) {
            int width = parser.nextInt();
            int height = parser.nextInt();
            int maxValue = parser.nextInt();
            if (width <= 0 || height <= 0) {
                throw new IOException("Dimensiones inválidas en " + path + ": " + width + "x" + height);
            }
            if (maxValue != EXPECTED_MAX_VALUE) {
                throw new IOException("maxval inválido en " + path + ": se esperaba 255 y se leyó " + maxValue);
            }
            PpmImage image = new PpmImage(width, height);
            int total = width * height;
            for (int i = 0; i < total; i++) {
                image.redPlane.data[i] = readChannel(parser, path, maxValue);
                image.greenPlane.data[i] = readChannel(parser, path, maxValue);
                image.bluePlane.data[i] = readChannel(parser, path, maxValue);
            }
            return image;
        }
    }

    private static short readChannel(PpmParser parser, String path, int maxValue) throws IOException {
        int value = parser.nextInt();
        if (value < 0 || value > maxValue) {
            throw new IOException("Valor de canal fuera de rango en " + path + ": " + value);
        }
        return (short) value;
    }
public static void writeImage(String path, PpmImage image) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, StandardCharsets.US_ASCII))) {
            writer.write("P3\n");
            writer.write(image.width + " " + image.height + "\n");
            writer.write(EXPECTED_MAX_VALUE + "\n");
            for (int y = 0; y < image.height; y++) {
                StringBuilder line = new StringBuilder(image.width * 12);
                for (int x = 0; x < image.width; x++) {
                    if (x > 0) {
                        line.append(' ');
                    }
                    int r = image.redPlane.getPixel(y, x);
                    int g = image.greenPlane.getPixel(y, x);
                    int b = image.bluePlane.getPixel(y, x);
                    line.append(r).append(' ').append(g).append(' ').append(b);
                }
                writer.write(line.toString());
                writer.newLine();
            }
        }
    }
}
