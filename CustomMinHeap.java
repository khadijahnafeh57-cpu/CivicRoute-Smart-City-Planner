package city;

public class CustomMinHeap {
    public static class HeapNode {
        public int vertex;
        public double cost;

        public HeapNode(int vertex, double cost) {
            this.vertex = vertex;
            this.cost = cost;
        }
    }

    private HeapNode[] heap;
    private int size;

    public CustomMinHeap(int capacity) {
        heap = new HeapNode[capacity];
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void insert(int vertex, double cost) {
        if (size == heap.length) {
            HeapNode[] bigger = new HeapNode[heap.length * 2];
            System.arraycopy(heap, 0, bigger, 0, heap.length);
            heap = bigger;
        }
        heap[size] = new HeapNode(vertex, cost);
        int curr = size++;
        while (curr > 0) {
            int parent = (curr - 1) / 2;
            if (heap[curr].cost < heap[parent].cost) {
                HeapNode temp = heap[curr];
                heap[curr] = heap[parent];
                heap[parent] = temp;
                curr = parent;
            } else {
                break;
            }
        }
    }

    public HeapNode extractMin() {
        if (size == 0) return null;
        HeapNode min = heap[0];
        heap[0] = heap[--size];
        int curr = 0;
        while (true) {
            int left = 2 * curr + 1;
            int right = 2 * curr + 2;
            int smallest = curr;

            if (left < size && heap[left].cost < heap[smallest].cost) smallest = left;
            if (right < size && heap[right].cost < heap[smallest].cost) smallest = right;

            if (smallest != curr) {
                HeapNode temp = heap[curr];
                heap[curr] = heap[smallest];
                heap[smallest] = temp;
                curr = smallest;
            } else {
                break;
            }
        }
        return min;
    }
}
