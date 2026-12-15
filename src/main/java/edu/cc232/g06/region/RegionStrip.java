package edu.cc232.g06.region;

public class RegionStrip {

    public static final class SinglyList {
        private static final class Node {
            final String id;
            Node next;

            Node(String id) {
                this.id = id;
            }
        }

        private Node head;
        private Node tail;
        private int size;

        public void append(String id) {
            Node node = new Node(id);
            if (head == null) {
                head = node;
                tail = node;
            } else {
                tail.next = node;
                tail = node;
            }
            size++;
        }

        public boolean removeMark(String id) {
            if (id == null || head == null) {
                return false;
            }
            if (id.equals(head.id)) {
                head = head.next;
                if (head == null) {
                    tail = null;
                }
                size--;
                return true;
            }
            Node prev = head;
            Node cur = head.next;
            while (cur != null) {
                if (id.equals(cur.id)) {
                    prev.next = cur.next;
                    if (cur == tail) {
                        tail = prev;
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

        public String[] toArray() {
            String[] out = new String[size];
            Node cur = head;
            int i = 0;
            while (cur != null) {
                out[i++] = cur.id;
                cur = cur.next;
            }
            return out;
        }
    }

    public static final class DoublyList {
        private static final class Node {
            final String id;
            Node prev;
            Node next;

            Node(String id) {
                this.id = id;
            }
        }

        private final Node dummy;
        private int size;

        public DoublyList() {
            this.dummy = new Node(null);
            this.dummy.prev = this.dummy;
            this.dummy.next = this.dummy;
            this.size = 0;
        }

        public void append(String id) {
            Node node = new Node(id);
            Node last = dummy.prev;
            last.next = node;
            node.prev = last;
            node.next = dummy;
            dummy.prev = node;
            size++;
        }

        public boolean removeMark(String id) {
            if (id == null) {
                return false;
            }
            Node cur = dummy.next;
            while (cur != dummy) {
                if (id.equals(cur.id)) {
                    cur.prev.next = cur.next;
                    cur.next.prev = cur.prev;
                    cur.prev = null;
                    cur.next = null;
                    size--;
                    return true;
                }
                cur = cur.next;
            }
            return false;
        }

        public boolean checkReciprocity() {
            int count = 0;
            Node cur = dummy.next;
            if (cur.prev != dummy) {
                return false;
            }
            while (cur != dummy) {
                if (cur.next.prev != cur || cur.prev.next != cur) {
                    return false;
                }
                count++;
                cur = cur.next;
            }
            return count == size;
        }

        public int size() {
            return size;
        }

        public String[] toArray() {
            String[] out = new String[size];
            Node cur = dummy.next;
            int i = 0;
            while (cur != dummy) {
                out[i++] = cur.id;
                cur = cur.next;
            }
            return out;
        }
    }
}
