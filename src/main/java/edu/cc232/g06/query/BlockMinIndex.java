package edu.cc232.g06.query;

import edu.cc232.g06.model.OperationCounters;
import edu.cc232.g06.model.QualityMap;
import edu.cc232.g06.model.QueryResult;
import edu.cc232.g06.model.Region;

public class BlockMinIndex {
    private final QualityMap map;
    private final int blockSize;
    private final int blocksX;
    private final int blocksY;
    private final double[] blockMin;
    private final int[] blockX;
    private final int[] blockY;

    public BlockMinIndex(QualityMap map) {
        this(map, defaultBlockSize(map.width(), map.height()), null);
    }

    public BlockMinIndex(QualityMap map, int blockSize, OperationCounters counters) {
        if (map == null) {
            throw new IllegalArgumentException("QualityMap no puede ser null");
        }
        if (blockSize < 1) {
            throw new IllegalArgumentException("Tamaño de bloque inválido: " + blockSize);
        }
        this.map = map;
        this.blockSize = blockSize;
        this.blocksX = (map.width() + blockSize - 1) / blockSize;
        this.blocksY = (map.height() + blockSize - 1) / blockSize;
        int totalBlocks = blocksX * blocksY;
        this.blockMin = new double[totalBlocks];
        this.blockX = new int[totalBlocks];
        this.blockY = new int[totalBlocks];
        if (counters != null) {
            counters.estimatedBytes = estimatedBytes();
        }
        build(counters);
    }

    public static int defaultBlockSize(int width, int height) {
        int s = (int) Math.floor(Math.sqrt(Math.min(width, height)));
        return Math.max(2, s);
    }

    private void build(OperationCounters counters) {
        int w = map.width();
        int h = map.height();
        for (int by = 0; by < blocksY; by++) {
            int y0 = by * blockSize;
            int y1 = Math.min(h, y0 + blockSize);
            for (int bx = 0; bx < blocksX; bx++) {
                int x0 = bx * blockSize;
                int x1 = Math.min(w, x0 + blockSize);
                int bestX = x0;
                int bestY = y0;
                double bestQ = map.get(x0, y0);
                if (counters != null) {
                    counters.buildReads++;
                }
                for (int y = y0; y < y1; y++) {
                    for (int x = x0; x < x1; x++) {
                        if (x == x0 && y == y0) {
                            continue;
                        }
                        double q = map.get(x, y);
                        if (counters != null) {
                            counters.buildReads++;
                        }
                        if (ScanMinQuery.isBetter(q, x, y, bestQ, bestX, bestY)) {
                            bestQ = q;
                            bestX = x;
                            bestY = y;
                        }
                    }
                }
                int bIdx = by * blocksX + bx;
                blockMin[bIdx] = bestQ;
                blockX[bIdx] = bestX;
                blockY[bIdx] = bestY;
            }
        }
    }

    public int blockSize() {
        return blockSize;
    }

    public long estimatedBytes() {
        return (long) blocksX * blocksY * 16L;
    }

    public QueryResult query(Region region, OperationCounters counters) {
        int rx0 = region.x0();
        int ry0 = region.y0();
        int rx1 = region.x1();
        int ry1 = region.y1();

        int bxStart = rx0 / blockSize;
        int bxEnd = (rx1 - 1) / blockSize;
        int byStart = ry0 / blockSize;
        int byEnd = (ry1 - 1) / blockSize;

        boolean hasBest = false;
        double bestQ = 0.0;
        int bestX = -1;
        int bestY = -1;

        for (int by = byStart; by <= byEnd; by++) {
            int blockY0 = by * blockSize;
            int blockY1 = Math.min(map.height(), blockY0 + blockSize);
            boolean fullY = blockY0 >= ry0 && blockY1 <= ry1;

            for (int bx = bxStart; bx <= bxEnd; bx++) {
                int blockX0 = bx * blockSize;
                int blockX1 = Math.min(map.width(), blockX0 + blockSize);
                boolean fullX = blockX0 >= rx0 && blockX1 <= rx1;

                if (fullX && fullY) {
                    int bIdx = by * blocksX + bx;
                    double q = blockMin[bIdx];
                    int x = blockX[bIdx];
                    int y = blockY[bIdx];
                    if (counters != null) {
                        counters.queryBlockReads++;
                    }
                    if (!hasBest) {
                        bestQ = q;
                        bestX = x;
                        bestY = y;
                        hasBest = true;
                    } else {
                        if (counters != null) {
                            counters.comparisons++;
                        }
                        if (ScanMinQuery.isBetter(q, x, y, bestQ, bestX, bestY)) {
                            bestQ = q;
                            bestX = x;
                            bestY = y;
                        }
                    }
                } else {
                    int sy0 = Math.max(ry0, blockY0);
                    int sy1 = Math.min(ry1, blockY1);
                    int sx0 = Math.max(rx0, blockX0);
                    int sx1 = Math.min(rx1, blockX1);
                    for (int y = sy0; y < sy1; y++) {
                        for (int x = sx0; x < sx1; x++) {
                            double q = map.get(x, y);
                            if (counters != null) {
                                counters.queryQualityReads++;
                            }
                            if (!hasBest) {
                                bestQ = q;
                                bestX = x;
                                bestY = y;
                                hasBest = true;
                            } else {
                                if (counters != null) {
                                    counters.comparisons++;
                                }
                                if (ScanMinQuery.isBetter(q, x, y, bestQ, bestX, bestY)) {
                                    bestQ = q;
                                    bestX = x;
                                    bestY = y;
                                }
                            }
                        }
                    }
                }
            }
        }
        return new QueryResult(region.id(), bestQ, bestX, bestY, "OK");
    }
}
