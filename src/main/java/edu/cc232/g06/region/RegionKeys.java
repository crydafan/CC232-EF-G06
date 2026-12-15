package edu.cc232.g06.region;

public class RegionKeys {
    private static final class Entry {
        final String key;
        Entry next;

        Entry(String key, Entry next) {
            this.key = key;
            this.next = next;
        }
    }

    private final Entry[] buckets;
    private int size;
    private long collisions;

    public RegionKeys(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacidad inválida: " + capacity);
        }
        this.buckets = new Entry[capacity];
    }

    public boolean registerWindow(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("La clave no puede ser null ni vacía");
        }
        if (contains(key)) {
            return false;
        }
        int idx = indexFor(key);
        if (buckets[idx] != null) {
            collisions++;
        }
        buckets[idx] = new Entry(key, buckets[idx]);
        size++;
        return true;
    }

    public boolean contains(String key) {
        if (key == null) {
            return false;
        }
        Entry cur = buckets[indexFor(key)];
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
        int idx = indexFor(key);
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

    public long collisions() {
        return collisions;
    }

    private int indexFor(String key) {
        return (key.hashCode() & 0x7fffffff) % buckets.length;
    }
}
