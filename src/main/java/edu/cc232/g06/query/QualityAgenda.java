package edu.cc232.g06.query;

import edu.cc232.g06.model.QueryResult;
public class QualityAgenda {
    private QueryResult[] heap;
    private int size;

    public QualityAgenda() {
        this.heap = new QueryResult[8];
        this.size = 0;
    }

    public QualityAgenda(QueryResult[] initialItems) {
        if (initialItems == null || initialItems.length == 0) {
            this.heap = new QueryResult[8];
            this.size = 0;
            return;
        }
        this.heap = new QueryResult[initialItems.length];
        this.size = 0;
        for (QueryResult item : initialItems) {
            if (item != null && "OK".equals(item.state())) {
                heap[size++] = item;
            }
        }
        heapify();
    }

    public void add(QueryResult item) {
        if (item == null) {
            throw new IllegalArgumentException("El elemento no puede ser null");
        }
        if (size == heap.length) {
            grow();
        }
        heap[size] = item;
        siftUp(size);
        size++;
    }

    public QueryResult nextTile() {
        if (size == 0) {
            return null;
        }
        QueryResult min = heap[0];
        size--;
        heap[0] = heap[size];
        heap[size] = null;
        if (size > 0) {
            siftDown(0);
        }
        return min;
    }

    public QueryResult peek() {
        return size == 0 ? null : heap[0];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void heapify() {
        for (int i = (size / 2) - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    private void siftUp(int idx) {
        int cur = idx;
        while (cur > 0) {
            int parent = (cur - 1) / 2;
            if (compare(heap[cur], heap[parent]) < 0) {
                swap(cur, parent);
                cur = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int idx) {
        int cur = idx;
        while (true) {
            int left = 2 * cur + 1;
            int right = left + 1;
            int smallest = cur;
            if (left < size && compare(heap[left], heap[smallest]) < 0) {
                smallest = left;
            }
            if (right < size && compare(heap[right], heap[smallest]) < 0) {
                smallest = right;
            }
            if (smallest == cur) {
                break;
            }
            swap(cur, smallest);
            cur = smallest;
        }
    }

    private static int compare(QueryResult a, QueryResult b) {
        int cmp = Double.compare(a.minimum(), b.minimum());
        if (cmp != 0) {
            return cmp;
        }
        return a.regionId().compareTo(b.regionId());
    }

    private void swap(int i, int j) {
        QueryResult tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    private void grow() {
        QueryResult[] next = new QueryResult[heap.length * 2];
        for (int i = 0; i < size; i++) {
            next[i] = heap[i];
        }
        heap = next;
    }
}
