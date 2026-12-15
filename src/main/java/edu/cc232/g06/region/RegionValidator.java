package edu.cc232.g06.region;

import edu.cc232.g06.model.QueryResult;
import edu.cc232.g06.model.Region;
public class RegionValidator {

    public static QueryResult validateFields(String[] fields, int width, int height) {
        if (fields == null || fields.length != 5) {
            return QueryResult.rejected(fields != null && fields.length > 0 ? fields[0] : "", "REJECTED_FORMAT");
        }
        String id = fields[0];
        if (id == null || id.isEmpty() || id.indexOf(',') >= 0 || id.indexOf(' ') >= 0) {
            return QueryResult.rejected(id == null ? "" : id, "REJECTED_FORMAT");
        }
        int x0, y0, x1, y1;
        try {
            x0 = Integer.parseInt(fields[1]);
            y0 = Integer.parseInt(fields[2]);
            x1 = Integer.parseInt(fields[3]);
            y1 = Integer.parseInt(fields[4]);
        } catch (NumberFormatException e) {
            return QueryResult.rejected(id, "REJECTED_FORMAT");
        }
        return validateBounds(id, x0, y0, x1, y1, width, height);
    }

    public static QueryResult validateBounds(String id, int x0, int y0, int x1, int y1, int width, int height) {
        if (x0 >= x1 || y0 >= y1) {
            return QueryResult.rejected(id, "REJECTED_EMPTY_INTERVAL");
        }
        if (x0 < 0 || y0 < 0 || x1 > width || y1 > height) {
            return QueryResult.rejected(id, "REJECTED_OUT_OF_BOUNDS");
        }
        return null;
    }
public static boolean areAdjacentByEdge(Region a, Region b) {
        if (a == null || b == null || a.id().equals(b.id())) {
            return false;
        }
        boolean verticalTouch = (a.x1() == b.x0() || b.x1() == a.x0())
                && Math.max(a.y0(), b.y0()) < Math.min(a.y1(), b.y1());
        boolean horizontalTouch = (a.y1() == b.y0() || b.y1() == a.y0())
                && Math.max(a.x0(), b.x0()) < Math.min(a.x1(), b.x1());
        return verticalTouch || horizontalTouch;
    }
}
