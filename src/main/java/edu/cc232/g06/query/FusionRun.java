package edu.cc232.g06.query;

import edu.cc232.g06.model.QueryResult;

public class FusionRun {
    private QueryResult[] committed;
    private int committedCount;

    public FusionRun() {
        this.committed = new QueryResult[0];
        this.committedCount = 0;
    }

    public int publishQuality(QueryResult[] incoming) {
        if (incoming == null) {
            return committedCount;
        }
        int valid = 0;
        for (QueryResult r : incoming) {
            if (isValidResult(r)) {
                valid++;
            }
        }
        if (valid == 0) {
            return committedCount;
        }
        QueryResult[] next = new QueryResult[valid];
        int i = 0;
        for (QueryResult r : incoming) {
            if (isValidResult(r)) {
                next[i++] = r;
            }
        }
        committed = next;
        committedCount = valid;
        return committedCount;
    }

    public QueryResult[] snapshot() {
        return committed.clone();
    }

    public int committedCount() {
        return committedCount;
    }

    private static boolean isValidResult(QueryResult r) {
        return r != null
                && r.regionId() != null
                && !r.regionId().isEmpty()
                && "OK".equals(r.state())
                && Double.isFinite(r.minimum())
                && r.x() >= 0
                && r.y() >= 0;
    }
}
