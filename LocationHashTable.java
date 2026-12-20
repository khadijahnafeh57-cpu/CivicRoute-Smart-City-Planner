package city;

public class LocationHashTable {
    public static class Entry {
        public String name;
        public int index;
        public char type; // 'H' or 'N'
        public boolean active;
        public Entry next;

        public Entry(String name, int index, char type) {
            this.name = name;
            this.index = index;
            this.type = type;
            this.active = true;
            this.next = null;
        }
    }

    private Entry[] buckets;
    private int capacity;
    private int size;
    private int collisions;

    public LocationHashTable(int capacity) {
        this.capacity = capacity;
        this.buckets = new Entry[capacity];
        this.size = 0;
        this.collisions = 0;
    }

    // Custom polynomial rolling hash function
    public int hash(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = (h * 31 + key.charAt(i)) % capacity;
        }
        return Math.abs(h);
    }

    public void insert(String name, int index, char type) {
        int bucketIdx = hash(name);
        Entry head = buckets[bucketIdx];

        if (head != null) {
            collisions++;
            Entry curr = head;
            while (curr != null) {
                if (curr.name.equalsIgnoreCase(name)) {
                    curr.index = index;
                    curr.type = type;
                    curr.active = true;
                    return;
                }
                curr = curr.next;
            }
        }

        Entry newNode = new Entry(name, index, type);
        newNode.next = buckets[bucketIdx];
        buckets[bucketIdx] = newNode;
        size++;
    }

    public Entry search(String name) {
        int bucketIdx = hash(name);
        Entry curr = buckets[bucketIdx];
        while (curr != null) {
            if (curr.active && curr.name.equalsIgnoreCase(name)) {
                return curr;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean delete(String name) {
        int bucketIdx = hash(name);
        Entry curr = buckets[bucketIdx];
        Entry prev = null;
        while (curr != null) {
            if (curr.name.equalsIgnoreCase(name)) {
                if (prev == null) buckets[bucketIdx] = curr.next;
                else prev.next = curr.next;
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public void displayTable() {
        System.out.println("\n--- CUSTOM HASH TABLE (SEPARATE CHAINING) ---");
        for (int i = 0; i < capacity; i++) {
            System.out.printf("Bucket [%2d]: ", i);
            Entry curr = buckets[i];
            if (curr == null) {
                System.out.println("EMPTY");
            } else {
                while (curr != null) {
                    System.out.print("[" + curr.name + " | Idx:" + curr.index + " | Type:" + curr.type + "]");
                    if (curr.next != null) System.out.print(" -> ");
                    curr = curr.next;
                }
                System.out.println();
            }
        }
        double loadFactor = (double) size / capacity;
        System.out.printf("Total Entries: %d | Table Size: %d | Collisions: %d | Load Factor: %.2f\n",
                size, capacity, collisions, loadFactor);
    }
}
