package edu.cc232.g06.model;

public final class QueryResult {
    private final String regionId;
    private final double minimum;
    private final int x;
    private final int y;
    private final String state;

    public QueryResult(String regionId, double minimum, int x, int y, String state) {
        this.regionId = regionId;
        this.minimum = minimum;
        this.x = x;
        this.y = y;
        this.state = state;
    }

    public static QueryResult rejected(String regionId, String reason) {
        return new QueryResult(regionId, Double.NaN, -1, -1, "REJECTED:" + reason);
    }

    public String regionId() {
        return regionId;
    }

    public double minimum() {
        return minimum;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public String state() {
        return state;
    }
}
