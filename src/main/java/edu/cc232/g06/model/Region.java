package edu.cc232.g06.model;

public final class Region {
    private final String id;
    private final int x0;
    private final int y0;
    private final int x1;
    private final int y1;

    public Region(String id, int x0, int y0, int x1, int y1) {
        this.id = id;
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
    }

    public String id() {
        return id;
    }

    public int x0() {
        return x0;
    }

    public int y0() {
        return y0;
    }

    public int x1() {
        return x1;
    }

    public int y1() {
        return y1;
    }

    public long area() {
        return (long) (x1 - x0) * (y1 - y0);
    }
}
