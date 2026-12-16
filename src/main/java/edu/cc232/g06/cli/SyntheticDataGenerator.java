package edu.cc232.g06.cli;

import edu.cc232.g06.fusion.ExposureStack;
import edu.cc232.g06.fusion.PpmImage;
import edu.cc232.g06.model.QualityMap;
import edu.cc232.g06.model.Region;

import java.util.Random;

public class SyntheticDataGenerator {

    public static QualityMap generateQualityMap(int size, String regime, long seed) {
        Random rng = new Random(seed);
        double[] values = new double[size * size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                double v;
                if ("normal".equals(regime)) {
                    double base = 0.25 + 0.5 * ((double) (x + y) / (2.0 * size));
                    v = base + (rng.nextDouble() - 0.5) * 0.15;
                } else if ("structured".equals(regime)) {
                    boolean flatBand = (y / Math.max(1, size / 4)) % 2 == 0;
                    v = flatBand ? 0.35 : 0.15 + 0.7 * ((double) x / size);
                } else if ("adversarial".equals(regime)) {
                    v = 0.65 + (rng.nextDouble() * 0.25);
                    if (x == 0 || y == 0 || x == size - 1 || y == size - 1) {
                        v = 0.9;
                    }
                } else {
                    throw new IllegalArgumentException("Régimen desconocido: " + regime);
                }
                values[y * size + x] = Math.max(0.001, Math.min(1.0, v));
            }
        }
        if ("adversarial".equals(regime)) {
            values[(size - 1) * size + (size - 1)] = 0.0001;
        }
        return new QualityMap(size, size, values);
    }

    public static ExposureStack generateExposureStack(int size, long seed) {
        Random rng = new Random(seed);
        ExposureStack stack = new ExposureStack();
        double[] factors = { 0.55, 1.0, 1.45 };
        for (int k = 0; k < 3; k++) {
            PpmImage img = new PpmImage(size, size);
            PpmImage.ImagePlane rP = img.getPlane(PpmImage.Plane.RED);
            PpmImage.ImagePlane gP = img.getPlane(PpmImage.Plane.GREEN);
            PpmImage.ImagePlane bP = img.getPlane(PpmImage.Plane.BLUE);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    double baseR = 40.0 + 180.0 * ((double) x / size) + rng.nextInt(15);
                    double baseG = 35.0 + 170.0 * ((double) y / size) + rng.nextInt(15);
                    double baseB = 50.0 + 150.0 * ((double) (x + y) / (2.0 * size)) + rng.nextInt(15);
                    rP.setPixel(y, x, clampByte(baseR * factors[k]));
                    gP.setPixel(y, x, clampByte(baseG * factors[k]));
                    bP.setPixel(y, x, clampByte(baseB * factors[k]));
                }
            }
            stack.appendFrame(img);
        }
        return stack;
    }

    public static Region[] generateGridRegions(int size, int gridDiv) {
        int step = Math.max(2, size / gridDiv);
        int count = 0;
        for (int y = 0; y < size; y += step) {
            for (int x = 0; x < size; x += step) {
                count++;
            }
        }
        Region[] regions = new Region[count];
        int idx = 0;
        for (int y = 0; y < size; y += step) {
            int y1 = Math.min(size, y + step);
            for (int x = 0; x < size; x += step) {
                int x1 = Math.min(size, x + step);
                regions[idx] = new Region("R" + idx, x, y, x1, y1);
                idx++;
            }
        }
        return regions;
    }

    private static short clampByte(double v) {
        long r = Math.round(v);
        if (r < 0) {
            return 0;
        }
        if (r > 255) {
            return 255;
        }
        return (short) r;
    }
}
