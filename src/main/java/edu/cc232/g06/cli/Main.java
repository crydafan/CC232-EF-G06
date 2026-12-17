package edu.cc232.g06.cli;

import edu.cc232.g06.fusion.ExposureStack;
import edu.cc232.g06.fusion.MertensFusion;
import edu.cc232.g06.fusion.PpmIO;
import edu.cc232.g06.fusion.PpmImage;
import edu.cc232.g06.model.OperationCounters;
import edu.cc232.g06.model.QualityMap;
import edu.cc232.g06.model.QueryResult;
import edu.cc232.g06.model.Region;
import edu.cc232.g06.query.BlockMinIndex;
import edu.cc232.g06.query.FusionRun;
import edu.cc232.g06.query.QualityAgenda;
import edu.cc232.g06.query.QualityStats;
import edu.cc232.g06.query.ScanMinQuery;
import edu.cc232.g06.region.RegionKeys;
import edu.cc232.g06.region.RegionValidator;
import edu.cc232.g06.region.TileGraph;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class Main {
    private static final String EXPECTED_CSV_HEADER = "id,x0,y0,x1,y1";

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Uso: Main run --exp0 F --exp1 F --exp2 F --regions F --out DIR [--threshold V]");
            System.err.println("     Main benchmark --out DIR");
            System.exit(1);
        }
        try {
            if ("run".equals(args[0])) {
                runPipeline(args);
            } else if ("benchmark".equals(args[0])) {
                runBenchmark(args);
            } else {
                System.err.println("Subcomando inválido: " + args[0]);
                System.exit(1);
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Error de argumentos: " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error de I/O: " + e.getMessage());
            System.exit(2);
        }
    }

    private static void runPipeline(String[] args) throws IOException {
        String exp0 = argValue(args, "--exp0", null);
        String exp1 = argValue(args, "--exp1", null);
        String exp2 = argValue(args, "--exp2", null);
        String regionsPath = argValue(args, "--regions", null);
        String outDir = argValue(args, "--out", "results/run");
        double threshold = Double.parseDouble(argValue(args, "--threshold", "0.05"));

        if (exp0 == null || exp1 == null || exp2 == null || regionsPath == null) {
            throw new IllegalArgumentException("Faltan --exp0, --exp1, --exp2 o --regions");
        }

        PpmImage i0 = PpmIO.readImage(exp0);
        PpmImage i1 = PpmIO.readImage(exp1);
        PpmImage i2 = PpmIO.readImage(exp2);
        if (i0.width != i1.width || i0.height != i1.height
                || i0.width != i2.width || i0.height != i2.height) {
            System.err.println("Dimensiones incompatibles entre exposiciones");
            System.exit(3);
        }

        ExposureStack stack = new ExposureStack();
        stack.appendFrame(i0);
        stack.appendFrame(i1);
        stack.appendFrame(i2);
        MertensFusion.FusionOutput fusion = MertensFusion.fuse(stack);
        QualityMap qMap = new QualityMap(fusion.width, fusion.height, fusion.quality);

        File out = new File(outDir);
        if (!out.exists() && !out.mkdirs()) {
            throw new IOException("No se pudo crear directorio de salida: " + outDir);
        }

        String[] rawLines = readRegionLines(regionsPath);
        RegionKeys seenIds = new RegionKeys(Math.max(4, rawLines.length * 2));
        Region[] validRegions = new Region[rawLines.length];
        QueryResult[] orderedResults = new QueryResult[rawLines.length];
        int validCount = 0;
        int rejectedCount = 0;

        ScanMinQuery scan = new ScanMinQuery(qMap);
        BlockMinIndex block = new BlockMinIndex(qMap);
        QualityAgenda agenda = new QualityAgenda();
        QualityStats stats = new QualityStats(20, 32);

        for (int i = 0; i < rawLines.length; i++) {
            String[] fields = rawLines[i].split(",", -1);
            QueryResult err = RegionValidator.validateFields(fields, qMap.width(), qMap.height());
            if (err != null) {
                orderedResults[i] = err;
                rejectedCount++;
                continue;
            }
            String id = fields[0];
            if (!seenIds.registerWindow(id)) {
                orderedResults[i] = QueryResult.rejected(id, "REJECTED_DUPLICATE_ID");
                rejectedCount++;
                continue;
            }
            Region r = new Region(id,
                    Integer.parseInt(fields[1]),
                    Integer.parseInt(fields[2]),
                    Integer.parseInt(fields[3]),
                    Integer.parseInt(fields[4]));
            validRegions[validCount++] = r;
            QueryResult rs = scan.query(r, null);
            QueryResult rb = block.query(r, null);
            if (Double.compare(rs.minimum(), rb.minimum()) != 0 || rs.x() != rb.x() || rs.y() != rb.y()) {
                throw new IllegalStateException("Discrepancia entre ScanMinQuery y BlockMinIndex en " + id);
            }
            orderedResults[i] = rb;
            agenda.add(rb);
            stats.updateBins(rb.minimum());
        }

        FusionRun run = new FusionRun();
        run.publishQuality(orderedResults);

        TileGraph graph = new TileGraph(validCount);
        for (int i = 0; i < validCount; i++) {
            for (int j = i + 1; j < validCount; j++) {
                if (RegionValidator.areAdjacentByEdge(validRegions[i], validRegions[j])) {
                    graph.addEdge(i, j);
                }
            }
        }
        boolean[] isLow = new boolean[validCount];
        for (int i = 0; i < validCount; i++) {
            double minVal = findResultForId(orderedResults, validRegions[i].id()).minimum();
            isLow[i] = minVal < threshold;
        }
        int[] compIds = graph.labelLowQualityIterative(isLow);
        int maxComp = -1;
        for (int c : compIds) {
            if (c > maxComp) {
                maxComp = c;
            }
        }
        int componentsCount = maxComp + 1;

        PpmIO.writeImage(new File(out, "fused.ppm").getPath(), fusion.fusedImage);
        writeQualityCsv(new File(out, "quality.csv"), orderedResults);
        writeAdjacencyCsv(new File(out, "adjacency.csv"), validRegions, validCount, graph, compIds);
        writeReportCsv(new File(out, "report.csv"), fusion, validCount, rejectedCount, componentsCount, qMap);
        System.out.printf(Locale.ROOT, "RUN_OK valid=%d rejected=%d components=%d blockSize=%d%n",
                validCount, rejectedCount, componentsCount, block.blockSize());
    }

    private static void runBenchmark(String[] args) throws IOException {
        String outDir = argValue(args, "--out", "results/raw");
        File out = new File(outDir);
        if (!out.exists() && !out.mkdirs()) {
            throw new IOException("No se pudo crear directorio de salida: " + outDir);
        }

        int[] sizes = { 32, 64, 128 };
        String[] regimes = { "normal", "structured", "adversarial" };

        File benchCsv = new File(out, "amq_benchmark.csv");
        try (BufferedWriter w = new BufferedWriter(new FileWriter(benchCsv, StandardCharsets.UTF_8))) {
            w.write("size,regime,variant,block_size,queries,build_reads,query_quality_reads,query_block_reads,comparisons,estimated_bytes,elapsed_ns\n");
            long seed = 20261206L;
            for (int size : sizes) {
                for (String regime : regimes) {
                    QualityMap map = SyntheticDataGenerator.generateQualityMap(size, regime, seed++);
                    Region[] queries = SyntheticDataGenerator.generateGridRegions(size, 6);
                    int blockSize = BlockMinIndex.defaultBlockSize(size, size);

                    ScanMinQuery scan = new ScanMinQuery(map);
                    OperationCounters sc = new OperationCounters();
                    long t0 = System.nanoTime();
                    QueryResult[] scanRes = new QueryResult[queries.length];
                    for (int i = 0; i < queries.length; i++) {
                        scanRes[i] = scan.query(queries[i], sc);
                    }
                    long scanNs = System.nanoTime() - t0;
                    w.write(String.format(Locale.ROOT, "%d,%s,scan,%d,%d,%d,%d,%d,%d,%d,%d%n",
                            size, regime, blockSize, queries.length, sc.buildReads,
                            sc.queryQualityReads, sc.queryBlockReads, sc.comparisons, sc.estimatedBytes, scanNs));

                    OperationCounters bc = new OperationCounters();
                    long t1 = System.nanoTime();
                    BlockMinIndex block = new BlockMinIndex(map, blockSize, bc);
                    for (int i = 0; i < queries.length; i++) {
                        QueryResult br = block.query(queries[i], bc);
                        if (Double.compare(scanRes[i].minimum(), br.minimum()) != 0
                                || scanRes[i].x() != br.x() || scanRes[i].y() != br.y()) {
                            throw new IllegalStateException("Discrepancia AMQ en " + size + " " + regime);
                        }
                    }
                    long blockNs = System.nanoTime() - t1;
                    w.write(String.format(Locale.ROOT, "%d,%s,block,%d,%d,%d,%d,%d,%d,%d,%d%n",
                            size, regime, blockSize, queries.length, bc.buildReads,
                            bc.queryQualityReads, bc.queryBlockReads, bc.comparisons, bc.estimatedBytes, blockNs));
                }
            }
        }

        File fusionCsv = new File(out, "fusion_comparison.csv");
        try (BufferedWriter w = new BufferedWriter(new FileWriter(fusionCsv, StandardCharsets.UTF_8))) {
            w.write("size,saturated_fused,saturated_mean,min_quality,max_quality,elapsed_ns\n");
            for (int size : sizes) {
                ExposureStack stack = SyntheticDataGenerator.generateExposureStack(size, 9000L + size);
                long t0 = System.nanoTime();
                MertensFusion.FusionOutput fo = MertensFusion.fuse(stack);
                long elapsed = System.nanoTime() - t0;
                w.write(String.format(Locale.ROOT, "%d,%d,%d,%.6f,%.6f,%d%n",
                        size, fo.saturatedFused, fo.saturatedMean, fo.minQuality, fo.maxQuality, elapsed));
            }
        }
        System.out.println("BENCHMARK_OK");
    }

    private static String[] readRegionLines(String path) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path, StandardCharsets.UTF_8))) {
            String header = br.readLine();
            if (header == null || !EXPECTED_CSV_HEADER.equals(header.trim())) {
                System.err.println("Cabecera CSV inválida: se esperaba " + EXPECTED_CSV_HEADER);
                System.exit(4);
            }
            String[] buf = new String[64];
            int n = 0;
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (n == buf.length) {
                    String[] bigger = new String[buf.length * 2];
                    for (int i = 0; i < n; i++) {
                        bigger[i] = buf[i];
                    }
                    buf = bigger;
                }
                buf[n++] = line.trim();
            }
            String[] out = new String[n];
            for (int i = 0; i < n; i++) {
                out[i] = buf[i];
            }
            return out;
        }
    }

    private static QueryResult findResultForId(QueryResult[] results, String id) {
        for (QueryResult r : results) {
            if (r != null && "OK".equals(r.state()) && id.equals(r.regionId())) {
                return r;
            }
        }
        return null;
    }

    private static void writeQualityCsv(File file, QueryResult[] results) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            w.write("id,minimum,x,y,state\n");
            for (QueryResult r : results) {
                if ("OK".equals(r.state())) {
                    w.write(String.format(Locale.ROOT, "%s,%.6f,%d,%d,%s%n",
                            r.regionId(), r.minimum(), r.x(), r.y(), r.state()));
                } else {
                    w.write(String.format(Locale.ROOT, "%s,NaN,-1,-1,%s%n",
                            r.regionId(), r.state()));
                }
            }
        }
    }

    private static void writeAdjacencyCsv(File file, Region[] regions, int n, TileGraph graph, int[] compIds) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            w.write("id,neighbors,component_id\n");
            for (int i = 0; i < n; i++) {
                String[] nb = new String[n];
                int nbCount = 0;
                for (int j = 0; j < n; j++) {
                    if (i != j && graph.hasEdge(i, j)) {
                        nb[nbCount++] = regions[j].id();
                    }
                }
                sortStrings(nb, nbCount);
                StringBuilder sb = new StringBuilder();
                if (nbCount == 0) {
                    sb.append("NONE");
                } else {
                    for (int k = 0; k < nbCount; k++) {
                        if (k > 0) {
                            sb.append(';');
                        }
                        sb.append(nb[k]);
                    }
                }
                w.write(regions[i].id() + "," + sb + "," + compIds[i] + "\n");
            }
        }
    }

    private static void sortStrings(String[] arr, int n) {
        for (int i = 1; i < n; i++) {
            String key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j].compareTo(key) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    private static void writeReportCsv(
            File file,
            MertensFusion.FusionOutput fusion,
            int validCount,
            int rejectedCount,
            int componentsCount,
            QualityMap qMap) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            w.write("metric,value,unit,notes\n");
            w.write("mae_fused_vs_ref,N/A,level,sin referencia sintetica en modo run\n");
            w.write("mae_mean_vs_ref,N/A,level,sin referencia sintetica en modo run\n");
            w.write(String.format(Locale.ROOT, "saturated_pixels_fused,%d,pixels,canales 0 o 255%n", fusion.saturatedFused));
            w.write(String.format(Locale.ROOT, "saturated_pixels_mean,%d,pixels,canales 0 o 255%n", fusion.saturatedMean));
            w.write(String.format(Locale.ROOT, "valid_regions,%d,count,regiones validas%n", validCount));
            w.write(String.format(Locale.ROOT, "rejected_regions,%d,count,regiones rechazadas%n", rejectedCount));
            w.write(String.format(Locale.ROOT, "components_count,%d,count,componentes baja calidad%n", componentsCount));
            w.write(String.format(Locale.ROOT, "quality_min_global,%.6f,score,minimo Q global%n", qMap.minGlobal()));
            w.write(String.format(Locale.ROOT, "quality_max_global,%.6f,score,maximo Q global%n", qMap.maxGlobal()));
        }
    }

    private static String argValue(String[] args, String flag, String def) {
        for (int i = 0; i < args.length - 1; i++) {
            if (flag.equals(args[i])) {
                return args[i + 1];
            }
        }
        return def;
    }
}
