package edu.cc232.g06.fusion;

public class BalancedRegions {
    public static final class Node {
        public final String key;
        public int height;
        public Node left;
        public Node right;

        Node(String key) {
            this.key = key;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    public void indexWindows(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("La clave no puede ser null ni vacía");
        }
        root = insert(root, key);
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

    public boolean verifyBalance() {
        return checkSubtree(root) != -1;
    }

    private int checkSubtree(Node node) {
        if (node == null) {
            return 0;
        }
        int lh = checkSubtree(node.left);
        int rh = checkSubtree(node.right);
        if (lh == -1 || rh == -1) {
            return -1;
        }
        if (Math.abs(lh - rh) > 1) {
            return -1;
        }
        int expected = 1 + Math.max(lh, rh);
        return node.height == expected ? expected : -1;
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
        int bf = balanceFactor(node);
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

    private static int balanceFactor(Node node) {
        return height(node.left) - height(node.right);
    }

    public int size() {
        return size;
    }

    public int height() {
        return height(root);
    }
}
