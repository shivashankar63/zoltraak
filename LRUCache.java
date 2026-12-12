import java.util.*;

/**
 * LLD QUESTION 7: LRU CACHE
 * Java 17+. Compile: javac LRUCache.java | Run: java LRUCache
 * HashMap + doubly linked list provide O(1) average lookup, update and eviction.
 */
public class LRUCache<K, V> {
    private static final class Node<K, V> {
        final K key;
        V value;
        Node<K, V> previous;
        Node<K, V> next;
        Node(K key, V value) { this.key = key; this.value = value; }
    }

    private final int capacity;
    private final Map<K, Node<K, V>> index = new HashMap<>();
    // Sentinels simplify insertion/removal: head.next is LRU; tail.previous is MRU.
    private final Node<K, V> head = new Node<>(null, null);
    private final Node<K, V> tail = new Node<>(null, null);

    public LRUCache(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = capacity;
        head.next = tail;
        tail.previous = head;
    }

    /** Returns null when the key is not present. A hit becomes most recently used. */
    public synchronized V get(K key) {
        Node<K, V> node = index.get(key);
        if (node == null) return null;
        moveToMostRecentlyUsed(node);
        return node.value;
    }

    /** Inserts or updates a key. If capacity is exceeded, the LRU key is removed. */
    public synchronized void put(K key, V value) {
        Objects.requireNonNull(key, "Null keys are not supported");
        Node<K, V> existing = index.get(key);
        if (existing != null) {
            existing.value = value;
            moveToMostRecentlyUsed(existing);
            return;
        }

        Node<K, V> node = new Node<>(key, value);
        index.put(key, node);
        insertBeforeTail(node);

        if (index.size() > capacity) {
            Node<K, V> leastRecentlyUsed = head.next;
            unlink(leastRecentlyUsed);
            index.remove(leastRecentlyUsed.key);
        }
    }

    public synchronized boolean containsKey(K key) { return index.containsKey(key); }
    public synchronized int size() { return index.size(); }

    /** Snapshot ordered from least recently used to most recently used. */
    public synchronized List<K> keysLeastToMostRecent() {
        List<K> result = new ArrayList<>();
        for (Node<K, V> node = head.next; node != tail; node = node.next)
            result.add(node.key);
        return result;
    }

    private void moveToMostRecentlyUsed(Node<K, V> node) {
        unlink(node);
        insertBeforeTail(node);
    }

    private void insertBeforeTail(Node<K, V> node) {
        Node<K, V> previous = tail.previous;
        previous.next = node;
        node.previous = previous;
        node.next = tail;
        tail.previous = node;
    }

    private void unlink(Node<K, V> node) {
        node.previous.next = node.next;
        node.next.previous = node.previous;
        node.previous = null;
        node.next = null;
    }

    public static void main(String[] args) {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("A", 10);
        cache.put("B", 20);
        cache.put("C", 30);
        System.out.println("Initial order (LRU -> MRU): " + cache.keysLeastToMostRecent());

        System.out.println("Read A: " + cache.get("A"));
        System.out.println("After reading A: " + cache.keysLeastToMostRecent());

        cache.put("D", 40); // B is now least recently used and is evicted.
        System.out.println("After inserting D: " + cache.keysLeastToMostRecent());
        System.out.println("Does cache contain B? " + cache.containsKey("B"));
    }
}
