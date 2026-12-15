package edu.cc232.g06.fusion;
public class ExposureStack {
    private PpmImage[] frames;
    private int size;
    private int capacity;
    private int resizeCount;

    public ExposureStack() {
        this.capacity = 1;
        this.frames = new PpmImage[this.capacity];
        this.size = 0;
        this.resizeCount = 0;
    }
public void appendFrame(PpmImage frame) {
        if (frame == null) {
            throw new IllegalArgumentException("La exposición no puede ser null");
        }
        if (size > 0) {
            PpmImage first = frames[0];
            if (frame.width != first.width || frame.height != first.height) {
                throw new IllegalArgumentException(
                        "Dimensiones incompatibles: esperado " + first.width + "x" + first.height
                                + " y recibido " + frame.width + "x" + frame.height);
            }
        }
        if (size == capacity) {
            grow();
        }
        frames[size] = frame;
        size++;
    }

    private void grow() {
        int newCapacity = capacity * 2;
        PpmImage[] next = new PpmImage[newCapacity];
        for (int i = 0; i < size; i++) {
            next[i] = frames[i];
        }
        frames = next;
        capacity = newCapacity;
        resizeCount++;
    }

    public PpmImage get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + index);
        }
        return frames[index];
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return capacity;
    }

    public int resizeCount() {
        return resizeCount;
    }
}
