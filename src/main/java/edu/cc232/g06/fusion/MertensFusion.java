package edu.cc232.g06.fusion;


public class MertensFusion {
    private static final double SIGMA = 0.2;
    private static final double TWO_SIGMA_SQ = 2.0 * SIGMA * SIGMA;
    private static final double EPS = 1e-12;

    public static final class FusionOutput {
        public final PpmImage fusedImage;
        public final PpmImage meanImage;
        public final double[] quality;
        public final int width;
        public final int height;
        public final double minQuality;
        public final double maxQuality;
        public final long saturatedFused;
        public final long saturatedMean;

        public FusionOutput(
                PpmImage fusedImage,
                PpmImage meanImage,
                double[] quality,
                int width,
                int height,
                double minQuality,
                double maxQuality,
                long saturatedFused,
                long saturatedMean) {
            this.fusedImage = fusedImage;
            this.meanImage = meanImage;
            this.quality = quality;
            this.width = width;
            this.height = height;
            this.minQuality = minQuality;
            this.maxQuality = maxQuality;
            this.saturatedFused = saturatedFused;
            this.saturatedMean = saturatedMean;
        }
    }

    static double[] toGrayscale(PpmImage img) {
        int w = img.width;
        int h = img.height;
        double[] gray = new double[w * h];
        PpmImage.ImagePlane rPlane = img.getPlane(PpmImage.Plane.RED);
        PpmImage.ImagePlane gPlane = img.getPlane(PpmImage.Plane.GREEN);
        PpmImage.ImagePlane bPlane = img.getPlane(PpmImage.Plane.BLUE);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double r = rPlane.getPixel(y, x) / 255.0;
                double g = gPlane.getPixel(y, x) / 255.0;
                double b = bPlane.getPixel(y, x) / 255.0;
                gray[y * w + x] = 0.299 * r + 0.587 * g + 0.114 * b;
            }
        }
        return gray;
    }

    static double[] computeWeights(PpmImage img, double[] gray) {
        int w = img.width;
        int h = img.height;
        double[] weights = new double[w * h];
        PpmImage.ImagePlane rPlane = img.getPlane(PpmImage.Plane.RED);
        PpmImage.ImagePlane gPlane = img.getPlane(PpmImage.Plane.GREEN);
        PpmImage.ImagePlane bPlane = img.getPlane(PpmImage.Plane.BLUE);
        for (int y = 0; y < h; y++) {
            int yUp = Math.max(0, y - 1);
            int yDown = Math.min(h - 1, y + 1);
            for (int x = 0; x < w; x++) {
                int xLeft = Math.max(0, x - 1);
                int xRight = Math.min(w - 1, x + 1);
                int idx = y * w + x;

                double lap = gray[y * w + xLeft] + gray[y * w + xRight]
                        + gray[yUp * w + x] + gray[yDown * w + x]
                        - 4.0 * gray[idx];
                double contrast = Math.abs(lap);

                double r = rPlane.getPixel(y, x) / 255.0;
                double g = gPlane.getPixel(y, x) / 255.0;
                double b = bPlane.getPixel(y, x) / 255.0;

                double mu = (r + g + b) / 3.0;
                double dr = r - mu;
                double dg = g - mu;
                double db = b - mu;
                double saturation = Math.sqrt((dr * dr + dg * dg + db * db) / 3.0);

                double er = Math.exp(-((r - 0.5) * (r - 0.5)) / TWO_SIGMA_SQ);
                double eg = Math.exp(-((g - 0.5) * (g - 0.5)) / TWO_SIGMA_SQ);
                double eb = Math.exp(-((b - 0.5) * (b - 0.5)) / TWO_SIGMA_SQ);
                double exposure = er * eg * eb;

                weights[idx] = contrast * saturation * exposure;
            }
        }
        return weights;
    }

    public static FusionOutput fuse(ExposureStack stack) {
        if (stack == null || stack.size() != 3) {
            throw new IllegalArgumentException("Se requieren exactamente 3 exposiciones");
        }
        PpmImage[] frames = { stack.get(0), stack.get(1), stack.get(2) };
        int w = frames[0].width;
        int h = frames[0].height;
        int n = w * h;

        double[][] weight = new double[3][];
        for (int k = 0; k < 3; k++) {
            double[] gray = toGrayscale(frames[k]);
            weight[k] = computeWeights(frames[k], gray);
        }

        PpmImage fused = new PpmImage(w, h);
        PpmImage mean = new PpmImage(w, h);
        double[] quality = new double[n];
        double minQ = Double.POSITIVE_INFINITY;
        double maxQ = Double.NEGATIVE_INFINITY;
        long satFused = 0;
        long satMean = 0;

        PpmImage.ImagePlane fr = fused.getPlane(PpmImage.Plane.RED);
        PpmImage.ImagePlane fg = fused.getPlane(PpmImage.Plane.GREEN);
        PpmImage.ImagePlane fb = fused.getPlane(PpmImage.Plane.BLUE);
        PpmImage.ImagePlane mr = mean.getPlane(PpmImage.Plane.RED);
        PpmImage.ImagePlane mg = mean.getPlane(PpmImage.Plane.GREEN);
        PpmImage.ImagePlane mb = mean.getPlane(PpmImage.Plane.BLUE);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int idx = y * w + x;
                double w0 = weight[0][idx];
                double w1 = weight[1][idx];
                double w2 = weight[2][idx];
                double sum = w0 + w1 + w2;

                double[] wn = sum <= EPS
                        ? new double[] { 1.0 / 3.0, 1.0 / 3.0, 1.0 / 3.0 }
                        : new double[] { w0 / sum, w1 / sum, w2 / sum };

                double q = sum / 3.0;
                quality[idx] = q;
                if (q < minQ) {
                    minQ = q;
                }
                if (q > maxQ) {
                    maxQ = q;
                }

                double outR = 0.0, outG = 0.0, outB = 0.0;
                double avgR = 0.0, avgG = 0.0, avgB = 0.0;
                for (int k = 0; k < 3; k++) {
                    double rk = frames[k].getPlane(PpmImage.Plane.RED).getPixel(y, x) / 255.0;
                    double gk = frames[k].getPlane(PpmImage.Plane.GREEN).getPixel(y, x) / 255.0;
                    double bk = frames[k].getPlane(PpmImage.Plane.BLUE).getPixel(y, x) / 255.0;
                    outR += wn[k] * rk;
                    outG += wn[k] * gk;
                    outB += wn[k] * bk;
                    avgR += rk;
                    avgG += gk;
                    avgB += bk;
                }

                short qr = quantize(outR);
                short qg = quantize(outG);
                short qb = quantize(outB);
                fr.setPixel(y, x, qr);
                fg.setPixel(y, x, qg);
                fb.setPixel(y, x, qb);
                if (isSaturated(qr, qg, qb)) {
                    satFused++;
                }

                short ar = quantize(avgR / 3.0);
                short ag = quantize(avgG / 3.0);
                short ab = quantize(avgB / 3.0);
                mr.setPixel(y, x, ar);
                mg.setPixel(y, x, ag);
                mb.setPixel(y, x, ab);
                if (isSaturated(ar, ag, ab)) {
                    satMean++;
                }
            }
        }
        return new FusionOutput(fused, mean, quality, w, h, minQ, maxQ, satFused, satMean);
    }

    private static short quantize(double v) {
        long rounded = Math.round(v * 255.0);
        if (rounded < 0) {
            return 0;
        }
        if (rounded > 255) {
            return 255;
        }
        return (short) rounded;
    }

    private static boolean isSaturated(short r, short g, short b) {
        return r == 0 || g == 0 || b == 0 || r == 255 || g == 255 || b == 255;
    }
}
