package edu.cc232.g06.fusion;

public class RegionOrder {
    public static final class Node {
        public final String key;
        public Node left;
        public Node right;
        public Node parent;

        Node(String key, Node parent) {
            this.key = key;
            this.parent = parent;
        }
    }

    private Node root;
    private int n;

    public boolean insert(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("La clave no puede ser null ni vacía");
        }
        if (root == null) {
            root = new Node(key, null);
            n = 1;
            return true;
        }
        Node cur = root;
        while (true) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                return false;
            }
            if (cmp < 0) {
                if (cur.left == null) {
                    cur.left = new Node(key, cur);
                    n++;
                    return true;
                }
                cur = cur.left;
            } else {
                if (cur.right == null) {
                    cur.right = new Node(key, cur);
                    n++;
                    return true;
                }
                cur = cur.right;
            }
        }
    }

    public boolean findWindow(String key) {
        if (key == null) {
            return false;
        }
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

    public String[] inorder() {
        String[] out = new String[n];
        int[] idx = { 0 };
        fillInorder(root, out, idx);
        return out;
    }

    private void fillInorder(Node node, String[] out, int[] idx) {
        if (node == null) {
            return;
        }
        fillInorder(node.left, out, idx);
        out[idx[0]++] = node.key;
        fillInorder(node.right, out, idx);
    }

    public int size() {
        return n;
    }

    public Node root() {
        return root;
    }
}
