package edu.cc232.g06;

import edu.cc232.g06.cli.SyntheticDataGenerator;
import edu.cc232.g06.fusion.BalancedRegions;
import edu.cc232.g06.fusion.ExposureStack;
import edu.cc232.g06.fusion.MertensFusion;
import edu.cc232.g06.fusion.PpmImage;
import edu.cc232.g06.fusion.RegionQueue;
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
import edu.cc232.g06.region.RegionOrder;
import edu.cc232.g06.region.RegionStrip;
import edu.cc232.g06.region.RegionValidator;
import edu.cc232.g06.region.TileGraph;

public class IntegrationTests {
    public static void main(String[] args) {
        String only = null;
        if (args.length == 2 && "--case".equals(args[0])) {
            only = args[1];
        }
        runCase(only, "S01", IntegrationTests::testS01);
        runCase(only, "S02", IntegrationTests::testS02);
        runCase(only, "S03", IntegrationTests::testS03);
        runCase(only, "S04", IntegrationTests::testS04);
        runCase(only, "S05", IntegrationTests::testS05);
        runCase(only, "S06", IntegrationTests::testS06);
        runCase(only, "S07", IntegrationTests::testS07);
        runCase(only, "S08", IntegrationTests::testS08);
        runCase(only, "S09", IntegrationTests::testS09);
        runCase(only, "S10", IntegrationTests::testS10);
        runCase(only, "S11", IntegrationTests::testS11);
        runCase(only, "S12", IntegrationTests::testS12);
        runCase(only, "S13", IntegrationTests::testS13);
        if (only == null) {
            testAmqAdversarial();
            testMertensIdentity();
        }
        System.out.println("INTEGRATION_TESTS_OK" + (only == null ? "" : " " + only));
    }

    private static void runCase(String only, String name, Runnable r) {
        if (only == null || only.equals(name)) {
            r.run();
        }
    }

    private static void testS01() {
        ExposureStack s = new ExposureStack();
        for (int i = 0; i < 5; i++) {
            s.appendFrame(new PpmImage(2, 2));
        }
        check(s.size() == 5 && s.capacity() == 8 && s.resizeCount() == 3, "S01");
    }

    private static void testS02() {
        RegionStrip.DoublyList dll = new RegionStrip.DoublyList();
        dll.append("a");
        dll.append("b");
        dll.append("c");
        check(dll.removeMark("b") && dll.checkReciprocity() && dll.size() == 2, "S02");
    }

    private static void testS03() {
        RegionQueue.CircularQueue q = new RegionQueue.CircularQueue(2);
        q.enqueue(1);
        q.enqueue(2);
        q.enqueue(3);
        check(q.dequeue() == 1 && q.dequeue() == 2 && q.dequeue() == 3, "S03");
    }

    private static void testS04() {
        edu.cc232.g06.fusion.RegionOrder bst = new edu.cc232.g06.fusion.RegionOrder();
        bst.insert("b");
        bst.insert("a");
        bst.insert("c");
        check(bst.findWindow("a") && !bst.findWindow("z"), "S04");
    }

    private static void testS05() {
        RegionOrder bst = new RegionOrder();
        bst.insert("m");
        bst.insert("d");
        bst.insert("t");
        bst.insert("p");
        check(bst.dropWindow("m") && !bst.findWindow("m") && bst.findWindow("p"), "S05");
    }

    private static void testS06() {
        BalancedRegions avl = new BalancedRegions();
        for (String k : new String[] { "r1", "r2", "r3", "r4", "r5" }) {
            avl.indexWindows(k);
            check(avl.verifyBalance(), "S06 " + k);
        }
    }

    private static void testS07() {
        QualityAgenda a = new QualityAgenda();
        a.add(new QueryResult("r2", 0.1, 0, 0, "OK"));
        a.add(new QueryResult("r1", 0.1, 0, 0, "OK"));
        check(a.nextTile().regionId().equals("r1"), "S07");
    }

    private static void testS08() {
        RegionKeys keys = new RegionKeys(2);
        check(keys.registerWindow("a") && keys.registerWindow("b") && keys.registerWindow("c"), "S08");
        check(!keys.registerWindow("b") && keys.collisions() > 0, "S08 dup/col");
    }

    private static void testS09() {
        edu.cc232.g06.query.RegionKeys keys = new edu.cc232.g06.query.RegionKeys(2, 0.75);
        for (int i = 0; i < 10; i++) {
            keys.registerWindow("w" + i);
        }
        check(keys.capacity() > 4 && keys.contains("w0") && keys.contains("w9"), "S09");
    }

    private static void testS10() {
        QualityStats st = new QualityStats(10, 8);
        st.updateBins(0.05);
        st.updateBins(0.09);
        check(st.totalSamples() == 2 && st.countForBin(0) == 2, "S10");
    }

    private static void testS11() {
        TileGraph g = new TileGraph(4);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        int[] d = g.levelsFromTile(0);
        check(d[0] == 0 && d[1] == 1 && d[2] == 2 && d[3] == -1, "S11");
    }

    private static void testS12() {
        TileGraph g = new TileGraph(4);
        g.addEdge(0, 1);
        g.addEdge(2, 3);
        boolean[] low = { true, true, true, false };
        int[] rec = g.labelLowQuality(low);
        int[] itr = g.labelLowQualityIterative(low);
        for (int i = 0; i < 4; i++) {
            check(rec[i] == itr[i], "S12");
        }
    }

    private static void testS13() {
        FusionRun run = new FusionRun();
        check(run.publishQuality(new QueryResult[] { new QueryResult("a", 0.2, 0, 0, "OK") }) == 1, "S13 ok");
        check(run.publishQuality(new QueryResult[] { QueryResult.rejected("b", "REJECTED_FORMAT") }) == 1, "S13 atomic");
    }

    private static void testAmqAdversarial() {
        QualityMap map = SyntheticDataGenerator.generateQualityMap(32, "adversarial", 2026L);
        ScanMinQuery scan = new ScanMinQuery(map);
        BlockMinIndex block = new BlockMinIndex(map);
        for (Region r : SyntheticDataGenerator.generateGridRegions(32, 6)) {
            QueryResult rs = scan.query(r, new OperationCounters());
            QueryResult rb = block.query(r, new OperationCounters());
            check(Double.compare(rs.minimum(), rb.minimum()) == 0 && rs.x() == rb.x() && rs.y() == rb.y(),
                    "AMQ adversarial " + r.id());
        }
        check(!RegionValidator.areAdjacentByEdge(new Region("a", 0, 0, 4, 4), new Region("b", 4, 4, 8, 8)),
                "corner-only");
    }

    private static void testMertensIdentity() {
        ExposureStack stack = new ExposureStack();
        for (int k = 0; k < 3; k++) {
            PpmImage img = new PpmImage(4, 4);
            for (int y = 0; y < 4; y++) {
                for (int x = 0; x < 4; x++) {
                    short v = (short) (20 + x * 40 + y * 10);
                    img.getPlane(PpmImage.Plane.RED).setPixel(y, x, v);
                    img.getPlane(PpmImage.Plane.GREEN).setPixel(y, x, v);
                    img.getPlane(PpmImage.Plane.BLUE).setPixel(y, x, v);
                }
            }
            stack.appendFrame(img);
        }
        MertensFusion.FusionOutput fo = MertensFusion.fuse(stack);
        check(fo.fusedImage.getPlane(PpmImage.Plane.RED).getPixel(2, 2)
                == stack.get(0).getPlane(PpmImage.Plane.RED).getPixel(2, 2), "Mertens identity");
    }

    private static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Fallo: " + msg);
        }
    }
}
