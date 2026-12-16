package edu.cc232.g06.query;

public class QualityStats {
    private static final class BinEntry {
        final int bin;
        int count;
        BinEntry next;

        BinEntry(int bin, int count, BinEntry next) {
            this.bin = bin;
            this.count = count;
            this.next = next;
        }
    }

    private final BinEntry[] buckets;
    private int distinctBins;
    private int totalSamples;
    private final int binCount;

    public QualityStats(int binCount, int tableCapacity) {
        if (binCount < 1 || tableCapacity < 1) {
            throw new IllegalArgumentException("Parámetros inválidos para QualityStats");
        }
        this.binCount = binCount;
        this.buckets = new BinEntry[tableCapacity];
    }

    public void updateBins(double qualityValue) {
        double clamped = Math.max(0.0, Math.min(1.0, qualityValue));
        int bin = (int) Math.min(binCount - 1, Math.floor(clamped * binCount));
        int idx = (bin & 0x7fffffff) % buckets.length;
        BinEntry cur = buckets[idx];
        while (cur != null) {
            if (cur.bin == bin) {
                cur.count++;
                totalSamples++;
                return;
            }
            cur = cur.next;
        }
        buckets[idx] = new BinEntry(bin, 1, buckets[idx]);
        distinctBins++;
        totalSamples++;
    }

    public int countForBin(int bin) {
        int idx = (bin & 0x7fffffff) % buckets.length;
        BinEntry cur = buckets[idx];
        while (cur != null) {
            if (cur.bin == bin) {
                return cur.count;
            }
            cur = cur.next;
        }
        return 0;
    }

    public int distinctBins() {
        return distinctBins;
    }

    public int totalSamples() {
        return totalSamples;
    }

    public static final class HashKeySet {
        private static final class Node {
            final String key;
            Node next;

            Node(String key, Node next) {
                this.key = key;
                this.next = next;
            }
        }

        private final Node[] buckets;
        private int size;

        public HashKeySet(int capacity) {
            if (capacity < 1) {
                throw new IllegalArgumentException("Capacidad inválida: " + capacity);
            }
            this.buckets = new Node[capacity];
        }

        public boolean add(String key) {
            if (contains(key)) {
                return false;
            }
            int idx = (key.hashCode() & 0x7fffffff) % buckets.length;
            buckets[idx] = new Node(key, buckets[idx]);
            size++;
            return true;
        }

        public boolean contains(String key) {
            int idx = (key.hashCode() & 0x7fffffff) % buckets.length;
            Node cur = buckets[idx];
            while (cur != null) {
                if (key.equals(cur.key)) {
                    return true;
                }
                cur = cur.next;
            }
            return false;
        }

        public int size() {
            return size;
        }
    }

    public static final class AvlKeySet {
        private static final class Node {
            final String key;
            int height = 1;
            Node left;
            Node right;

            Node(String key) {
                this.key = key;
            }
        }

        private Node root;
        private int size;

        public boolean add(String key) {
            int before = size;
            root = insert(root, key);
            return size > before;
        }

        public boolean contains(String key) {
            Node cur = root;
            while (cur != null) {
                int cmp = key.compareTo(cur.key);
                if (cmp == 0) {
                    return true;
                }
                cur = cmp < 0 ? cur.left : cur.right;
            }
            return false;
        }

        public int size() {
            return size;
        }

        private Node insert(Node node, String key) {
            if (node == null) {
                size++;
                return new Node(key);
            }
            int cmp = key.compareTo(node.key);
            if (cmp < 0) {
                node.left = insert(node.left, key);
            } else if (cmp > 0) {
                node.right = insert(node.right, key);
            } else {
                return node;
            }
            updateHeight(node);
            int bf = height(node.left) - height(node.right);
            if (bf > 1 && key.compareTo(node.left.key) < 0) {
                return rotateRight(node);
            }
            if (bf < -1 && key.compareTo(node.right.key) > 0) {
                return rotateLeft(node);
            }
            if (bf > 1 && key.compareTo(node.left.key) > 0) {
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
            if (bf < -1 && key.compareTo(node.right.key) < 0) {
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
            return node;
        }

        private Node rotateRight(Node y) {
            Node x = y.left;
            Node t2 = x.right;
            x.right = y;
            y.left = t2;
            updateHeight(y);
            updateHeight(x);
            return x;
        }

        private Node rotateLeft(Node x) {
            Node y = x.right;
            Node t2 = y.left;
            y.left = x;
            x.right = t2;
            updateHeight(x);
            updateHeight(y);
            return y;
        }

        private static int height(Node node) {
            return node == null ? 0 : node.height;
        }

        private static void updateHeight(Node node) {
            node.height = 1 + Math.max(height(node.left), height(node.right));
        }
    }
}
