package edu.cc232.g06.region;

public class RegionOrder {
    static final class Node {
        String key;
        Node left;
        Node right;
        Node parent;

        Node(String key, Node parent) {
            this.key = key;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    public boolean insert(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("La clave no puede ser null ni vacía");
        }
        if (root == null) {
            root = new Node(key, null);
            size = 1;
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
                    size++;
                    return true;
                }
                cur = cur.left;
            } else {
                if (cur.right == null) {
                    cur.right = new Node(key, cur);
                    size++;
                    return true;
                }
                cur = cur.right;
            }
        }
    }

    public boolean findWindow(String key) {
        return findNode(key) != null;
    }

    Node findNode(String key) {
        if (key == null) {
            return null;
        }
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                return cur;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean dropWindow(String key) {
        Node target = findNode(key);
        if (target == null) {
            return false;
        }
        if (target.left != null && target.right != null) {
            Node succ = minNode(target.right);
            target.key = succ.key;
            removeWithAtMostOneChild(succ);
        } else {
            removeWithAtMostOneChild(target);
        }
        size--;
        return true;
    }

    private Node minNode(Node node) {
        Node cur = node;
        while (cur.left != null) {
            cur = cur.left;
        }
        return cur;
    }

    private void removeWithAtMostOneChild(Node node) {
        Node child = node.left != null ? node.left : node.right;
        if (child != null) {
            child.parent = node.parent;
        }
        if (node.parent == null) {
            root = child;
        } else if (node == node.parent.left) {
            node.parent.left = child;
        } else {
            node.parent.right = child;
        }
        node.parent = null;
        node.left = null;
        node.right = null;
    }
}
