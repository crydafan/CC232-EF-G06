package edu.cc232.g06.model;

public class OperationCounters {
    public long buildReads;
    public long queryQualityReads;
    public long queryBlockReads;
    public long comparisons;
    public long estimatedBytes;

    public void resetQueryCounters() {
        queryQualityReads = 0;
        queryBlockReads = 0;
        comparisons = 0;
    }
}
