package edu.cc232.g06.fusion;

public class RegionQueue {

    public static final class TileStack {
        private static final class Node {
            final int value;
            Node next;

            Node(int value, Node next) {
                this.value = value;
                this.next = next;
            }
        }

        private Node top;
        private int size;

        public void push(int value) {
            top = new Node(value, top);
            size++;
        }

        public int pop() {
            if (top == null) {
                throw new IllegalStateException("Pila vacía");
            }
            int v = top.value;
            top = top.next;
            size--;
            return v;
        }

        public int peek() {
            if (top == null) {
                throw new IllegalStateException("Pila vacía");
            }
            return top.value;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public int size() {
            return size;
        }
    }

    public static final class CircularQueue {
        private int[] data;
        private int head;
        private int tail;
        private int size;

        public CircularQueue() {
            this(4);
        }

        public CircularQueue(int initialCapacity) {
            if (initialCapacity < 1) {
                throw new IllegalArgumentException("Capacidad inicial inválida: " + initialCapacity);
            }
            this.data = new int[initialCapacity];
        }

        public void enqueue(int value) {
            if (size == data.length) {
                grow();
            }
            data[tail] = value;
            tail = (tail + 1) % data.length;
            size++;
        }

        public int dequeue() {
            if (size == 0) {
                throw new IllegalStateException("Cola vacía");
            }
            int v = data[head];
            head = (head + 1) % data.length;
            size--;
            return v;
        }

        public int peek() {
            if (size == 0) {
                throw new IllegalStateException("Cola vacía");
            }
            return data[head];
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public int size() {
            return size;
        }

        private void grow() {
            int[] next = new int[data.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = data[(head + i) % data.length];
            }
            data = next;
            head = 0;
            tail = size;
        }
    }

    public static final class TileDeque {
        private int[] data;
        private int head;
        private int size;

        public TileDeque() {
            this(4);
        }

        public TileDeque(int initialCapacity) {
            if (initialCapacity < 1) {
                throw new IllegalArgumentException("Capacidad inicial inválida: " + initialCapacity);
            }
            this.data = new int[initialCapacity];
        }

        public void pushFront(int value) {
            if (size == data.length) {
                grow();
            }
            head = (head - 1 + data.length) % data.length;
            data[head] = value;
            size++;
        }

        public void pushBack(int value) {
            if (size == data.length) {
                grow();
            }
            data[(head + size) % data.length] = value;
            size++;
        }

        public int popFront() {
            if (size == 0) {
                throw new IllegalStateException("Deque vacío");
            }
            int v = data[head];
            head = (head + 1) % data.length;
            size--;
            return v;
        }

        public int popBack() {
            if (size == 0) {
                throw new IllegalStateException("Deque vacío");
            }
            size--;
            return data[(head + size) % data.length];
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public int size() {
            return size;
        }

        private void grow() {
            int[] next = new int[data.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = data[(head + i) % data.length];
            }
            data = next;
            head = 0;
        }
    }
}
