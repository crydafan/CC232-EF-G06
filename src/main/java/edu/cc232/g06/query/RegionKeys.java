package edu.cc232.g06.query;

public class RegionKeys {
    private static final class Entry {
        final String key;
        Entry next;

        Entry(String key, Entry next) {
            this.key = key;
            this.next = next;
        }
    }

    private Entry[] buckets;
    private int size;
    private int dimension;
    private int resizeCount;
    private final double maxLoadFactor;

    public RegionKeys() {
        this(3, 0.75);
    }

    public RegionKeys(int initialDimension) {
        this(initialDimension, 0.75);
    }

    public RegionKeys(int initialDimension, double maxLoadFactor) {
        if (initialDimension < 1) {
            throw new IllegalArgumentException("Dimensión inicial inválida: " + initialDimension);
        }
        if (maxLoadFactor <= 0.0) {
            throw new IllegalArgumentException("Factor de carga inválido: " + maxLoadFactor);
        }
        this.dimension = initialDimension;
        this.buckets = new Entry[1 << dimension];
        this.size = 0;
        this.resizeCount = 0;
        this.maxLoadFactor = maxLoadFactor;
    }

    public boolean registerWindow(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("La clave no puede ser null ni vacía");
        }
        if (contains(key)) {
            return false;
        }
        if (shouldGrow(size + 1)) {
            growWindowIndex();
        }
        int idx = indexFor(key, buckets.length);
        buckets[idx] = new Entry(key, buckets[idx]);
        size++;
        return true;
    }

    public boolean contains(String key) {
        if (key == null) {
            return false;
        }
        Entry cur = buckets[indexFor(key, buckets.length)];
        while (cur != null) {
            if (key.equals(cur.key)) {
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    public boolean remove(String key) {
        if (key == null) {
            return false;
        }
        int idx = indexFor(key, buckets.length);
        Entry prev = null;
        Entry cur = buckets[idx];
        while (cur != null) {
            if (key.equals(cur.key)) {
                if (prev == null) {
                    buckets[idx] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return buckets.length;
    }

    public int resizeCount() {
        return resizeCount;
    }

    public double loadFactor() {
        return (double) size / buckets.length;
    }

    public boolean shouldGrow(int projectedSize) {
        return ((double) projectedSize / buckets.length) > maxLoadFactor;
    }

    public void growWindowIndex() {
        int newDimension = dimension + 1;
        int newCapacity = 1 << newDimension;
        Entry[] nextBuckets = new Entry[newCapacity];
        for (Entry head : buckets) {
            Entry cur = head;
            while (cur != null) {
                Entry next = cur.next;
                int idx = indexFor(cur.key, newCapacity);
                cur.next = nextBuckets[idx];
                nextBuckets[idx] = cur;
                cur = next;
            }
        }
        buckets = nextBuckets;
        dimension = newDimension;
        resizeCount++;
    }

    private static int indexFor(String key, int capacity) {
        int h = key.hashCode();
        h ^= (h >>> 16);
        return h & (capacity - 1);
    }
}
