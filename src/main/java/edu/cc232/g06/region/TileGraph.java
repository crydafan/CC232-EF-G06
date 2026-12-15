package edu.cc232.g06.region;

public class TileGraph {
    private static final class AdjNode {
        final int to;
        AdjNode next;

        AdjNode(int to, AdjNode next) {
            this.to = to;
            this.next = next;
        }
    }

    private final int vertexCount;
    private final AdjNode[] adjList;
    private final boolean[][] adjMatrix;

    public TileGraph(int vertexCount) {
        if (vertexCount < 0) {
            throw new IllegalArgumentException("Cantidad de vértices inválida: " + vertexCount);
        }
        this.vertexCount = vertexCount;
        this.adjList = new AdjNode[vertexCount];
        this.adjMatrix = new boolean[vertexCount][vertexCount];
    }

    public void addEdge(int u, int v) {
        checkVertex(u);
        checkVertex(v);
        if (u == v || adjMatrix[u][v]) {
            return;
        }
        adjMatrix[u][v] = true;
        adjMatrix[v][u] = true;
        adjList[u] = new AdjNode(v, adjList[u]);
        adjList[v] = new AdjNode(u, adjList[v]);
    }

    public boolean hasEdge(int u, int v) {
        checkVertex(u);
        checkVertex(v);
        return adjMatrix[u][v];
    }

    public int vertexCount() {
        return vertexCount;
    }

    public int[] levelsFromTile(int start) {
        checkVertex(start);
        int[] dist = new int[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            dist[i] = -1;
        }
        int[] queue = new int[vertexCount];
        int head = 0;
        int tail = 0;

        dist[start] = 0;
        queue[tail++] = start;

        while (head < tail) {
            int u = queue[head++];
            AdjNode cur = adjList[u];
            while (cur != null) {
                int v = cur.to;
                if (dist[v] == -1) {
                    dist[v] = dist[u] + 1;
                    queue[tail++] = v;
                }
                cur = cur.next;
            }
        }
        return dist;
    }

    public int[] labelLowQuality(boolean[] isLow) {
        if (isLow == null || isLow.length != vertexCount) {
            throw new IllegalArgumentException("Arreglo de máscara incompatible");
        }
        int[] color = new int[vertexCount];
        int[] component = new int[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            component[i] = -1;
        }
        int nextId = 0;
        for (int i = 0; i < vertexCount; i++) {
            if (isLow[i] && color[i] == 0) {
                dfsRecursive(i, nextId++, isLow, color, component);
            }
        }
        return component;
    }

    private void dfsRecursive(int u, int compId, boolean[] isLow, int[] color, int[] component) {
        color[u] = 1;
        component[u] = compId;
        AdjNode cur = adjList[u];
        while (cur != null) {
            int v = cur.to;
            if (isLow[v] && color[v] == 0) {
                dfsRecursive(v, compId, isLow, color, component);
            }
            cur = cur.next;
        }
        color[u] = 2;
    }

    public int[] labelLowQualityIterative(boolean[] isLow) {
        if (isLow == null || isLow.length != vertexCount) {
            throw new IllegalArgumentException("Arreglo de máscara incompatible");
        }
        int[] color = new int[vertexCount];
        int[] component = new int[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            component[i] = -1;
        }
        int[] stack = new int[vertexCount];
        int nextId = 0;
        for (int start = 0; start < vertexCount; start++) {
            if (!isLow[start] || color[start] != 0) {
                continue;
            }
            int top = 0;
            stack[top++] = start;
            color[start] = 1;
            component[start] = nextId;
            while (top > 0) {
                int u = stack[top - 1];
                boolean pushed = false;
                AdjNode cur = adjList[u];
                while (cur != null) {
                    int v = cur.to;
                    if (isLow[v] && color[v] == 0) {
                        color[v] = 1;
                        component[v] = nextId;
                        stack[top++] = v;
                        pushed = true;
                        break;
                    }
                    cur = cur.next;
                }
                if (!pushed) {
                    color[u] = 2;
                    top--;
                }
            }
            nextId++;
        }
        return component;
    }

    private void checkVertex(int u) {
        if (u < 0 || u >= vertexCount) {
            throw new IndexOutOfBoundsException("Vértice fuera de rango: " + u);
        }
    }
}
